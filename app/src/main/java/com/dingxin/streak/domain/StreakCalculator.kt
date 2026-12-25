package com.dingxin.streak.domain

import com.dingxin.streak.data.model.CalendarDayCell
import com.dingxin.streak.data.model.DayRecord
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.HabitStats
import com.dingxin.streak.data.model.MonthGridData
import com.dingxin.streak.data.model.VisualDayState
import com.dingxin.streak.data.model.WeekDayDot
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object StreakCalculator {

    const val WEEKLY_GRACE_LIMIT = 1

    fun weekStartEpochDay(epochDay: Long): Long =
        LocalDate.ofEpochDay(epochDay).with(DayOfWeek.MONDAY).toEpochDay()

    private fun classifyRelapses(
        startEpochDay: Long,
        todayEpochDay: Long,
        recordsByDay: Map<Long, DayRecord>
    ): Pair<Set<Long>, Set<Long>> {
        val validRelapses = recordsByDay.values
            .filter { it.status == DayStatus.RELAPSE && it.epochDay in startEpochDay..todayEpochDay }
            .map { it.epochDay }
            .sorted()

        val graceDays = HashSet<Long>()
        val hardDays = HashSet<Long>()

        val groupedByWeek = validRelapses.groupBy { weekStartEpochDay(it) }
        for (daysInWeek in groupedByWeek.values) {
            daysInWeek.forEachIndexed { index, day ->
                if (index < WEEKLY_GRACE_LIMIT) {
                    graceDays.add(day)
                } else {
                    hardDays.add(day)
                }
            }
        }
        return graceDays to hardDays
    }

    fun calculateStats(
        habit: Habit,
        recordsByDay: Map<Long, DayRecord>,
        todayEpochDay: Long
    ): HabitStats {
        val start = habit.startEpochDay
        val (graceRelapseDays, hardRelapseDays) = classifyRelapses(start, todayEpochDay, recordsByDay)
        val heldDays = recordsByDay.values
            .filter { it.status == DayStatus.HELD && it.epochDay in start..todayEpochDay }
            .map { it.epochDay }
            .toSet()

        val classified = HashMap<Long, VisualDayState>()
        var currentRun = 0
        var bestStreak = 0
        var totalCleanDays = 0

        if (start <= todayEpochDay) {
            var d = start
            while (d <= todayEpochDay) {
                when (d) {
                    in hardRelapseDays -> {
                        classified[d] = VisualDayState.HARD_RELAPSE
                        currentRun = 0
                    }
                    in graceRelapseDays -> {
                        classified[d] = VisualDayState.GRACE_RELAPSE
                        // Grace relapse preserves the running streak without adding +1 clean day.
                    }
                    in heldDays -> {
                        classified[d] = VisualDayState.CONFIRMED_HELD
                        currentRun += 1
                        totalCleanDays += 1
                        if (currentRun > bestStreak) bestStreak = currentRun
                    }
                    todayEpochDay -> {
                        classified[d] = VisualDayState.TODAY_PENDING
                        // Pending today neither breaks nor adds yet.
                    }
                    else -> {
                        classified[d] = VisualDayState.AUTO_HELD
                        currentRun += 1
                        totalCleanDays += 1
                        if (currentRun > bestStreak) bestStreak = currentRun
                    }
                }
                d += 1L
            }
        }

        val currentWeekStart = weekStartEpochDay(todayEpochDay)
        val currentWeekEnd = currentWeekStart + 6L
        val weeklyRelapsesUsed = (graceRelapseDays + hardRelapseDays)
            .count { it in currentWeekStart..currentWeekEnd }
        val weeklyGraceRemaining = (WEEKLY_GRACE_LIMIT - weeklyRelapsesUsed).coerceAtLeast(0)

        val currentWeekDays = (currentWeekStart..currentWeekEnd).map { day ->
            WeekDayDot(
                epochDay = day,
                state = visualState(day, start, todayEpochDay, graceRelapseDays, hardRelapseDays, heldDays),
                isToday = day == todayEpochDay
            )
        }

        val todayStatus = when {
            todayEpochDay in graceRelapseDays || todayEpochDay in hardRelapseDays -> DayStatus.RELAPSE
            todayEpochDay in heldDays -> DayStatus.HELD
            else -> null
        }
        val todayVisualState = visualState(
            todayEpochDay,
            start,
            todayEpochDay,
            graceRelapseDays,
            hardRelapseDays,
            heldDays
        )

        return HabitStats(
            currentStreakDays = currentRun,
            bestStreakDays = bestStreak,
            totalCleanDays = totalCleanDays,
            totalRelapses = graceRelapseDays.size + hardRelapseDays.size,
            weeklyRelapsesUsed = weeklyRelapsesUsed,
            weeklyGraceRemaining = weeklyGraceRemaining,
            todayStatus = todayStatus,
            todayVisualState = todayVisualState,
            currentWeekDays = currentWeekDays,
            classifiedStates = classified
        )
    }

    fun visualState(
        epochDay: Long,
        startEpochDay: Long,
        todayEpochDay: Long,
        graceRelapseDays: Set<Long>,
        hardRelapseDays: Set<Long>,
        heldDays: Set<Long>
    ): VisualDayState = when {
        epochDay < startEpochDay -> VisualDayState.BEFORE_START
        epochDay > todayEpochDay -> VisualDayState.FUTURE
        epochDay in hardRelapseDays -> VisualDayState.HARD_RELAPSE
        epochDay in graceRelapseDays -> VisualDayState.GRACE_RELAPSE
        epochDay in heldDays -> VisualDayState.CONFIRMED_HELD
        epochDay == todayEpochDay -> VisualDayState.TODAY_PENDING
        else -> VisualDayState.AUTO_HELD
    }

    fun willBreakStreakIfRelapseOn(
        habit: Habit,
        recordsByDay: Map<Long, DayRecord>,
        targetEpochDay: Long,
        todayEpochDay: Long
    ): Boolean {
        val targetWeekStart = weekStartEpochDay(targetEpochDay)
        val targetWeekEnd = targetWeekStart + 6L
        val otherRelapsesInWeek = recordsByDay.values.count { record ->
            record.status == DayStatus.RELAPSE &&
                record.epochDay in habit.startEpochDay..todayEpochDay &&
                record.epochDay in targetWeekStart..targetWeekEnd &&
                record.epochDay != targetEpochDay
        }
        return otherRelapsesInWeek >= WEEKLY_GRACE_LIMIT
    }

    fun buildMonthGrid(
        habit: Habit,
        recordsByDay: Map<Long, DayRecord>,
        yearMonth: YearMonth,
        todayEpochDay: Long
    ): MonthGridData {
        val start = habit.startEpochDay
        val (graceRelapseDays, hardRelapseDays) = classifyRelapses(start, todayEpochDay, recordsByDay)
        val heldDays = recordsByDay.values
            .filter { it.status == DayStatus.HELD && it.epochDay in start..todayEpochDay }
            .map { it.epochDay }
            .toSet()

        val firstDay = yearMonth.atDay(1)
        val leadingBlanks = firstDay.dayOfWeek.value - 1
        val length = yearMonth.lengthOfMonth()

        val cells = (1..length).map { day ->
            val date = yearMonth.atDay(day)
            val epochDay = date.toEpochDay()
            val record = recordsByDay[epochDay]
            CalendarDayCell(
                epochDay = epochDay,
                dayOfMonth = day,
                state = visualState(
                    epochDay,
                    start,
                    todayEpochDay,
                    graceRelapseDays,
                    hardRelapseDays,
                    heldDays
                ),
                note = record?.note.orEmpty(),
                isToday = epochDay == todayEpochDay,
                isEditable = epochDay in start..todayEpochDay
            )
        }

        return MonthGridData(leadingBlanks = leadingBlanks, cells = cells)
    }
}
