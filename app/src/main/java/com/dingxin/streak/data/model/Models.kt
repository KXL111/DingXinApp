package com.dingxin.streak.data.model

enum class HabitColor(
    val key: String,
    val label: String,
    val accentHex: Long,
    val softHex: Long
) {
    GLACIER("glacier", "冰青", 0xFF335C67, 0xFFE7EFF1),
    SLATE("slate", "墨岩", 0xFF1E293B, 0xFFE9EEF4),
    MIST("mist", "雾蓝", 0xFF3F5675, 0xFFE9EEF6),
    PINE("pine", "寒松", 0xFF2D534B, 0xFFE6EFED),
    ASH("ash", "烟灰", 0xFF4A5568, 0xFFECEFF3);

    companion object {
        fun fromKey(key: String): HabitColor = when (key) {
            "teal" -> GLACIER
            "indigo" -> SLATE
            "emerald" -> PINE
            "amber" -> ASH
            else -> entries.firstOrNull { it.key == key } ?: GLACIER
        }
    }
}

enum class HabitIcon(val key: String, val label: String) {
    MOON("moon", "夜晚"),
    LEAF("leaf", "清心"),
    SHIELD("shield", "守住"),
    WATER("water", "喝水"),
    FLAME("flame", "自律"),
    BOOK("book", "阅读"),
    BEDTIME("bedtime", "安睡"),
    SPA("spa", "静坐");

    companion object {
        fun fromKey(key: String): HabitIcon = entries.firstOrNull { it.key == key } ?: LEAF
    }
}

enum class DayStatus {
    HELD,
    RELAPSE;

    companion object {
        fun fromDb(value: String): DayStatus = when (value) {
            RELAPSE.name -> RELAPSE
            else -> HELD
        }
    }
}

data class Habit(
    val id: Long,
    val name: String,
    val subtitle: String,
    val iconKey: String,
    val colorKey: String,
    val startEpochDay: Long,
    val createdAtMillis: Long,
    val sortOrder: Int
)

data class DayRecord(
    val habitId: Long,
    val epochDay: Long,
    val status: DayStatus,
    val note: String,
    val updatedAtMillis: Long
)

enum class VisualDayState {
    BEFORE_START,
    FUTURE,
    AUTO_HELD,
    CONFIRMED_HELD,
    TODAY_PENDING,
    GRACE_RELAPSE,
    HARD_RELAPSE
}

data class WeekDayDot(
    val epochDay: Long,
    val state: VisualDayState,
    val isToday: Boolean
)

data class HabitStats(
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val totalCleanDays: Int,
    val totalRelapses: Int,
    val weeklyRelapsesUsed: Int,
    val weeklyGraceRemaining: Int,
    val todayStatus: DayStatus?,
    val todayVisualState: VisualDayState,
    val currentWeekDays: List<WeekDayDot>,
    val classifiedStates: Map<Long, VisualDayState>
)

data class CalendarDayCell(
    val epochDay: Long,
    val dayOfMonth: Int,
    val state: VisualDayState,
    val note: String,
    val isToday: Boolean,
    val isEditable: Boolean
)

data class MonthGridData(
    val leadingBlanks: Int,
    val cells: List<CalendarDayCell>
)

data class HabitUiItem(
    val habit: Habit,
    val stats: HabitStats
)
