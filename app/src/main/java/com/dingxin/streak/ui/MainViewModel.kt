package com.dingxin.streak.ui

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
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

data class SnackbarNotice(val id: Long, val message: String)

data class DingXinUiState(
    val isLoading: Boolean = true,
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val habits: List<HabitUiItem> = emptyList(),
    val recordsByHabit: Map<Long, Map<Long, DayRecord>> = emptyMap(),
    val selectedRecordHabitId: Long? = null,
    val selectedMonth: YearMonth = YearMonth.now(),
    val snackbar: SnackbarNotice? = null
) {
    val todayRecordedCount: Int
        get() = habits.count { it.stats.todayStatus != null }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DingXinDbHelper(application)

    private val _uiState = MutableStateFlow(DingXinUiState())
    val uiState: StateFlow<DingXinUiState> = _uiState.asStateFlow()

    // 按点击顺序执行写入与回读，连续点击也基于上一笔提交后的状态。
    private val operations = Mutex()
    private var nextNoticeId = 0L

    private fun notice(message: String?): SnackbarNotice? =
        message?.let { SnackbarNotice(++nextNoticeId, it) }

    private fun runDb(action: () -> Unit) {
        viewModelScope.launch {
            operations.withLock {
                try {
                    withContext(Dispatchers.IO) { action() }
                } catch (error: SQLiteException) {
                    _uiState.update { it.copy(isLoading = false, snackbar = notice("本地数据读写失败，请重试")) }
                }
            }
        }
    }

    init {
        runDb { reload() }
    }

    fun refreshDateIfNeeded() {
        val nowDay = LocalDate.now().toEpochDay()
        if (nowDay != _uiState.value.todayEpochDay) {
            runDb { reload(todayEpochDay = nowDay) }
        }
    }

    private fun reload(
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        preferredRecordHabitId: Long? = null,
        snackbarMessage: String? = null
    ) {
        val rawHabits = db.getAllHabits()
        val allRecords = db.getDayRecords()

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

        _uiState.update { state ->
            val selected = preferredRecordHabitId ?: state.selectedRecordHabitId
            state.copy(
                isLoading = false,
                todayEpochDay = todayEpochDay,
                habits = uiItems,
                recordsByHabit = recordsByHabit,
                selectedRecordHabitId = selected?.takeIf { id -> uiItems.any { it.habit.id == id } }
                    ?: uiItems.firstOrNull()?.habit?.id,
                snackbar = notice(snackbarMessage) ?: state.snackbar
            )
        }
    }

    private fun refreshHabit(id: Long, message: String) {
        val state = _uiState.value
        val habit = state.habits.firstOrNull { it.habit.id == id }?.habit
        val today = LocalDate.now().toEpochDay()
        if (habit == null || today != state.todayEpochDay) {
            reload(today, snackbarMessage = message)
            return
        }
        val records = db.getDayRecords(id).associateBy { it.epochDay }
        val item = HabitUiItem(habit, StreakCalculator.calculateStats(habit, records, today))
        _uiState.update { current ->
            current.copy(
                recordsByHabit = current.recordsByHabit + (id to records),
                habits = current.habits.map { if (it.habit.id == id) item else it },
                snackbar = notice(message)
            )
        }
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

    fun toggleTodayHeld(habitId: Long) = runDb {
        val today = LocalDate.now().toEpochDay()
        val current = _uiState.value.recordsByHabit[habitId]?.get(today)
        if (current?.status == DayStatus.HELD) {
            db.deleteDayRecord(habitId, today)
            refreshHabit(habitId, "已取消今日确认")
        } else {
            db.upsertDayRecord(habitId, today, DayStatus.HELD, "")
            refreshHabit(habitId, "今日已守住")
        }
    }

    fun recordRelapse(habitId: Long, epochDay: Long, note: String) = runDb {
        val breaks = willRelapseBreakStreak(habitId, epochDay)
        db.upsertDayRecord(habitId, epochDay, DayStatus.RELAPSE, note)
        val msg = if (breaks) "本周额度已用完，连续已重置" else "已使用本周容错，连续保留"
        refreshHabit(habitId, msg)
    }

    fun setDayStatus(habitId: Long, epochDay: Long, status: DayStatus, note: String = "") = runDb {
        db.upsertDayRecord(habitId, epochDay, status, note)
        val msg = if (status == DayStatus.HELD) "已标记守住" else "已记录破戒"
        refreshHabit(habitId, msg)
    }

    fun clearDayRecord(habitId: Long, epochDay: Long) = runDb {
        db.deleteDayRecord(habitId, epochDay)
        refreshHabit(habitId, "已恢复自动计算")
    }

    fun saveHabit(
        editingId: Long?,
        name: String,
        subtitle: String,
        iconKey: String,
        colorKey: String,
        startEpochDay: Long
    ) = runDb {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return@runDb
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

    fun deleteHabit(habitId: Long) = runDb {
        db.deleteHabit(habitId)
        reload(snackbarMessage = "已删除")
    }

    fun selectRecordHabit(habitId: Long) {
        _uiState.update { it.copy(selectedRecordHabitId = habitId) }
    }

    fun shiftCalendarMonth(deltaMonths: Long) {
        _uiState.update { it.copy(selectedMonth = it.selectedMonth.plusMonths(deltaMonths)) }
    }

    fun resetCalendarToCurrentMonth() {
        _uiState.update {
            it.copy(selectedMonth = YearMonth.from(LocalDate.ofEpochDay(it.todayEpochDay)))
        }
    }

    fun clearSnackbar(id: Long) {
        _uiState.update { if (it.snackbar?.id == id) it.copy(snackbar = null) else it }
    }
}
