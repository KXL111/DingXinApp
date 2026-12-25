package com.dingxin.streak

import com.dingxin.streak.data.model.DayRecord
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.VisualDayState
import com.dingxin.streak.domain.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class StreakCalculatorTest {

    private fun sampleHabit(startEpochDay: Long) = Habit(
        id = 1L,
        name = "晚间戒零食外卖",
        subtitle = "20:00 后禁食",
        iconKey = "moon",
        colorKey = "glacier",
        startEpochDay = startEpochDay,
        createdAtMillis = 0L,
        sortOrder = 0
    )

    private fun record(epochDay: Long, status: DayStatus, note: String = "") = DayRecord(
        habitId = 1L,
        epochDay = epochDay,
        status = status,
        note = note,
        updatedAtMillis = 0L
    )

    @Test
    fun newHabitToday_zeroBeforeConfirmAndOneAfterConfirm() {
        val today = LocalDate.of(2026, 12, 25).toEpochDay() // Friday
        val habit = sampleHabit(today)

        val before = StreakCalculator.calculateStats(habit, emptyMap(), today)
        assertEquals(0, before.currentStreakDays)
        assertEquals(0, before.bestStreakDays)
        assertEquals(1, before.weeklyGraceRemaining)
        assertEquals(VisualDayState.TODAY_PENDING, before.todayVisualState)

        val after = StreakCalculator.calculateStats(
            habit,
            mapOf(today to record(today, DayStatus.HELD)),
            today
        )
        assertEquals(1, after.currentStreakDays)
        assertEquals(1, after.bestStreakDays)
        assertEquals(1, after.totalCleanDays)
        assertEquals(VisualDayState.CONFIRMED_HELD, after.todayVisualState)
    }

    @Test
    fun automaticAccumulationAcrossUnconfirmedPastDays() {
        val today = LocalDate.of(2026, 12, 25).toEpochDay()
        val habit = sampleHabit(today - 4L)

        val before = StreakCalculator.calculateStats(habit, emptyMap(), today)
        assertEquals(4, before.currentStreakDays)
        assertEquals(4, before.totalCleanDays)

        val after = StreakCalculator.calculateStats(
            habit,
            mapOf(today to record(today, DayStatus.HELD)),
            today
        )
        assertEquals(5, after.currentStreakDays)
        assertEquals(5, after.bestStreakDays)
    }

    @Test
    fun firstRelapseInWeek_isGraceAndPreservesStreakWithoutAddingDay() {
        // 2026-12-21 is Monday, 2026-12-23 is Wednesday, 2026-12-25 is Friday
        val start = LocalDate.of(2026, 12, 18).toEpochDay()
        val wed = LocalDate.of(2026, 12, 23).toEpochDay()
        val fri = LocalDate.of(2026, 12, 25).toEpochDay()
        val habit = sampleHabit(start)

        val stats = StreakCalculator.calculateStats(
            habit,
            mapOf(wed to record(wed, DayStatus.RELAPSE, "熬夜")),
            fri
        )
        // Dec 18,19,20,21,22 = 5 days; Dec 23 grace (keeps 5); Dec 24 auto (6); Dec 25 pending (6)
        assertEquals(6, stats.currentStreakDays)
        assertEquals(6, stats.bestStreakDays)
        assertEquals(6, stats.totalCleanDays)
        assertEquals(1, stats.totalRelapses)
        assertEquals(1, stats.weeklyRelapsesUsed)
        assertEquals(0, stats.weeklyGraceRemaining)
        assertEquals(VisualDayState.GRACE_RELAPSE, stats.classifiedStates[wed])
    }

    @Test
    fun secondRelapseInSameWeek_breaksStreakAndPreservesBest() {
        val start = LocalDate.of(2026, 12, 18).toEpochDay()
        val tue = LocalDate.of(2026, 12, 22).toEpochDay()
        val fri = LocalDate.of(2026, 12, 25).toEpochDay()
        val habit = sampleHabit(start)

        val stats = StreakCalculator.calculateStats(
            habit,
            mapOf(
                tue to record(tue, DayStatus.RELAPSE),
                fri to record(fri, DayStatus.RELAPSE)
            ),
            fri
        )
        // Dec 18,19,20,21 (4) + Dec 22 grace (4) + Dec 23,24 (6) + Dec 25 hard relapse (0)
        assertEquals(0, stats.currentStreakDays)
        assertEquals(6, stats.bestStreakDays)
        assertEquals(6, stats.totalCleanDays)
        assertEquals(2, stats.totalRelapses)
        assertEquals(2, stats.weeklyRelapsesUsed)
        assertEquals(0, stats.weeklyGraceRemaining)
        assertEquals(VisualDayState.GRACE_RELAPSE, stats.classifiedStates[tue])
        assertEquals(VisualDayState.HARD_RELAPSE, stats.classifiedStates[fri])
    }

    @Test
    fun crossWeekRelapses_sundayAndMondayAreBothGrace() {
        val start = LocalDate.of(2026, 12, 17).toEpochDay()
        val sun = LocalDate.of(2026, 12, 20).toEpochDay() // Sunday (week 1)
        val mon = LocalDate.of(2026, 12, 21).toEpochDay() // Monday (week 2)
        val wed = LocalDate.of(2026, 12, 23).toEpochDay()
        val habit = sampleHabit(start)

        val stats = StreakCalculator.calculateStats(
            habit,
            mapOf(
                sun to record(sun, DayStatus.RELAPSE),
                mon to record(mon, DayStatus.RELAPSE)
            ),
            wed
        )
        // Dec 17,18,19 (3) + Dec 20 grace (3) + Dec 21 grace (3) + Dec 22 auto (4) + Dec 23 pending (4)
        assertEquals(4, stats.currentStreakDays)
        assertEquals(4, stats.bestStreakDays)
        assertEquals(VisualDayState.GRACE_RELAPSE, stats.classifiedStates[sun])
        assertEquals(VisualDayState.GRACE_RELAPSE, stats.classifiedStates[mon])
    }

    @Test
    fun undoingFirstRelapse_promotesSecondToGraceAndRestoresStreak() {
        val start = LocalDate.of(2026, 12, 18).toEpochDay()
        val fri = LocalDate.of(2026, 12, 25).toEpochDay()
        val habit = sampleHabit(start)

        // Only Friday remains after undoing Tuesday
        val stats = StreakCalculator.calculateStats(
            habit,
            mapOf(fri to record(fri, DayStatus.RELAPSE)),
            fri
        )
        // Dec 18..24 = 7 clean days, Dec 25 grace preserves 7
        assertEquals(7, stats.currentStreakDays)
        assertEquals(7, stats.bestStreakDays)
        assertEquals(VisualDayState.GRACE_RELAPSE, stats.classifiedStates[fri])
    }

    @Test
    fun willBreakStreakIfRelapseOn_reflectsWeeklyQuota() {
        val start = LocalDate.of(2026, 12, 18).toEpochDay()
        val tue = LocalDate.of(2026, 12, 22).toEpochDay()
        val fri = LocalDate.of(2026, 12, 25).toEpochDay()
        val monNextWeek = LocalDate.of(2026, 12, 28).toEpochDay()
        val habit = sampleHabit(start)

        val records = mapOf(tue to record(tue, DayStatus.RELAPSE))

        // Same day doesn't count against itself
        assertFalse(StreakCalculator.willBreakStreakIfRelapseOn(habit, records, tue, fri))
        // Different day in same week -> breaks streak
        assertTrue(StreakCalculator.willBreakStreakIfRelapseOn(habit, records, fri, fri))
        // Next week -> fresh grace quota
        assertFalse(StreakCalculator.willBreakStreakIfRelapseOn(habit, records, monNextWeek, monNextWeek))
    }

    @Test
    fun buildMonthGrid_classifiesGraceAndHardRelapses() {
        val month = YearMonth.of(2026, 12)
        val start = LocalDate.of(2026, 12, 14).toEpochDay() // Monday
        val heldDay = LocalDate.of(2026, 12, 15).toEpochDay()
        val graceDay = LocalDate.of(2026, 12, 16).toEpochDay()
        val hardDay = LocalDate.of(2026, 12, 18).toEpochDay()
        val today = LocalDate.of(2026, 12, 20).toEpochDay()
        val habit = sampleHabit(start)

        val grid = StreakCalculator.buildMonthGrid(
            habit = habit,
            recordsByDay = mapOf(
                heldDay to record(heldDay, DayStatus.HELD),
                graceDay to record(graceDay, DayStatus.RELAPSE, "熬夜"),
                hardDay to record(hardDay, DayStatus.RELAPSE, "无聊")
            ),
            yearMonth = month,
            todayEpochDay = today
        )

        assertEquals(1, grid.leadingBlanks)
        assertEquals(VisualDayState.BEFORE_START, grid.cells[12].state)
        assertEquals(VisualDayState.AUTO_HELD, grid.cells[13].state)
        assertEquals(VisualDayState.CONFIRMED_HELD, grid.cells[14].state)
        assertEquals(VisualDayState.GRACE_RELAPSE, grid.cells[15].state)
        assertEquals(VisualDayState.HARD_RELAPSE, grid.cells[17].state)
        assertEquals(VisualDayState.TODAY_PENDING, grid.cells[19].state)
        assertEquals(VisualDayState.FUTURE, grid.cells[20].state)
    }
}
