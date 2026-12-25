package com.dingxin.streak.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.dingxin.streak.data.model.HabitIcon
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun habitIconVector(iconKey: String): ImageVector = when (HabitIcon.fromKey(iconKey)) {
    HabitIcon.MOON -> Icons.Rounded.NightlightRound
    HabitIcon.LEAF -> Icons.Rounded.Eco
    HabitIcon.SHIELD -> Icons.Rounded.Shield
    HabitIcon.WATER -> Icons.Rounded.WaterDrop
    HabitIcon.FLAME -> Icons.Rounded.LocalFireDepartment
    HabitIcon.BOOK -> Icons.Rounded.AutoStories
    HabitIcon.BEDTIME -> Icons.Rounded.Bedtime
    HabitIcon.SPA -> Icons.Rounded.SelfImprovement
}

fun weekdayShort(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "一"
    DayOfWeek.TUESDAY -> "二"
    DayOfWeek.WEDNESDAY -> "三"
    DayOfWeek.THURSDAY -> "四"
    DayOfWeek.FRIDAY -> "五"
    DayOfWeek.SATURDAY -> "六"
    DayOfWeek.SUNDAY -> "日"
}

private val fullDateFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日")
private val monthDayFormatter = DateTimeFormatter.ofPattern("M月d日")
private val dotDateFormatter = DateTimeFormatter.ofPattern("M.d")

fun formatEpochDayFull(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(fullDateFormatter)

fun formatEpochDayShort(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(monthDayFormatter)

fun formatEpochDayDotDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(dotDateFormatter)

fun formatEpochDayWithWeekday(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return "${date.format(dotDateFormatter)} · 周${weekdayShort(date.dayOfWeek)}"
}
