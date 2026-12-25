package com.dingxin.streak.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.dingxin.streak.data.local.DingXinDbHelper
import com.dingxin.streak.data.model.DayRecord
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.HabitUiItem
import com.dingxin.streak.domain.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.YearMonth

data class DingXinUiState(
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val habits: List<HabitUiItem> = emptyList(),
    val recordsByHabit: Map<Long, Map<Long, DayRecord>> = emptyMap(),
    val selectedRecordHabitId: Long? = null,
    val selectedMonth: YearMonth = YearMonth.now(),
    val snackbarMessage: String? = null
) {
    val todayConfirmedCount: Int
        get() = habits.count { it.stats.todayStatus == DayStatus.HELD }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DingXinDbHelper(application)

    private val _uiState = MutableStateFlow(DingXinUiState())
    val uiState: StateFlow<DingXinUiState> = _uiState.asStateFlow()

    init {
        reload()
    }

    fun refreshDateIfNeeded() {
        val nowDay = LocalDate.now().toEpochDay()
        if (nowDay != _uiState.value.todayEpochDay) {
            reload(todayEpochDay = nowDay)
        }
    }

    private fun reload(
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        preferredRecordHabitId: Long? = _uiState.value.selectedRecordHabitId,
        snackbarMessage: String? = _uiState.value.snackbarMessage
    ) {
        val rawHabits = db.getAllHabits()
        val allRecords = db.getAllDayRecords()

        val recordsByHabit = allRecords.groupBy { it.habitId }
            .mapValues { (_, list) -> list.associateBy { it.epochDay } }

        val uiItems = rawHabits.map { habit ->
            val hRecords = recordsByHabit[habit.id].orEmpty()
            val stats = StreakCalculator.calculateStats(
                habit = habit,
                recordsByDay = hRecords,
                todayEpochDay = todayEpochDay
            )
            HabitUiItem(habit = habit, stats = stats)
        }

        val resolvedSelectedId = when {
            preferredRecordHabitId != null && uiItems.any { it.habit.id == preferredRecordHabitId } ->
                preferredRecordHabitId
            else -> uiItems.firstOrNull()?.habit?.id
        }

        _uiState.value = _uiState.value.copy(
            todayEpochDay = todayEpochDay,
            habits = uiItems,
            recordsByHabit = recordsByHabit,
            selectedRecordHabitId = resolvedSelectedId,
            snackbarMessage = snackbarMessage
        )
    }

    fun willRelapseBreakStreak(habitId: Long, epochDay: Long): Boolean {
        val habitItem = _uiState.value.habits.firstOrNull { it.habit.id == habitId } ?: return false
        val records = _uiState.value.recordsByHabit[habitId].orEmpty()
        return StreakCalculator.willBreakStreakIfRelapseOn(
            habit = habitItem.habit,
            recordsByDay = records,
            targetEpochDay = epochDay,
            todayEpochDay = _uiState.value.todayEpochDay
        )
    }

    fun toggleTodayHeld(habitId: Long) {
        val today = LocalDate.now().toEpochDay()
        val current = _uiState.value.recordsByHabit[habitId]?.get(today)
        if (current?.status == DayStatus.HELD) {
            db.deleteDayRecord(habitId, today)
            reload(todayEpochDay = today, snackbarMessage = "已取消今日确认")
        } else {
            db.upsertDayRecord(habitId, today, DayStatus.HELD, "")
            reload(todayEpochDay = today, snackbarMessage = "今日已守住")
        }
    }

    fun recordRelapse(habitId: Long, epochDay: Long, note: String) {
        val breaks = willRelapseBreakStreak(habitId, epochDay)
        db.upsertDayRecord(habitId, epochDay, DayStatus.RELAPSE, note)
        val msg = if (breaks) "本周额度已用完，连续已重置" else "已使用本周容错，连续保留"
        reload(snackbarMessage = msg)
    }

    fun setDayStatus(habitId: Long, epochDay: Long, status: DayStatus, note: String = "") {
        db.upsertDayRecord(habitId, epochDay, status, note)
        val msg = if (status == DayStatus.HELD) "已标记守住" else "已记录破戒"
        reload(snackbarMessage = msg)
    }

    fun clearDayRecord(habitId: Long, epochDay: Long) {
        db.deleteDayRecord(habitId, epochDay)
        reload(snackbarMessage = "已恢复自动计算")
    }

    fun saveHabit(
        editingId: Long?,
        name: String,
        subtitle: String,
        iconKey: String,
        colorKey: String,
        startEpochDay: Long
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        val clampedStart = startEpochDay.coerceAtMost(LocalDate.now().toEpochDay())
        if (editingId == null) {
            val newId = db.insertHabit(
                name = trimmedName,
                subtitle = subtitle.trim(),
                iconKey = iconKey,
                colorKey = colorKey,
                startEpochDay = clampedStart
            )
            reload(
                preferredRecordHabitId = newId,
                snackbarMessage = "已添加「$trimmedName」"
            )
        } else {
            db.updateHabit(
                id = editingId,
                name = trimmedName,
                subtitle = subtitle.trim(),
                iconKey = iconKey,
                colorKey = colorKey,
                startEpochDay = clampedStart
            )
            reload(
                preferredRecordHabitId = editingId,
                snackbarMessage = "已保存修改"
            )
        }
    }

    fun deleteHabit(habitId: Long) {
        db.deleteHabit(habitId)
        val nextId = if (_uiState.value.selectedRecordHabitId == habitId) null
        else _uiState.value.selectedRecordHabitId
        reload(preferredRecordHabitId = nextId, snackbarMessage = "已删除")
    }

    fun selectRecordHabit(habitId: Long) {
        _uiState.value = _uiState.value.copy(selectedRecordHabitId = habitId)
    }

    fun shiftCalendarMonth(deltaMonths: Long) {
        _uiState.value = _uiState.value.copy(
            selectedMonth = _uiState.value.selectedMonth.plusMonths(deltaMonths)
        )
    }

    fun clearSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }
}
