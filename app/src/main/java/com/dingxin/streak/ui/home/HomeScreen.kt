package com.dingxin.streak.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.HabitColor
import com.dingxin.streak.data.model.HabitUiItem
import com.dingxin.streak.data.model.VisualDayState
import com.dingxin.streak.data.model.WeekDayDot
import com.dingxin.streak.domain.StreakCalculator
import com.dingxin.streak.ui.DingXinUiState
import com.dingxin.streak.ui.components.formatEpochDayWithWeekday
import com.dingxin.streak.ui.components.habitIconVector
import com.dingxin.streak.ui.components.weekdayShort
import com.dingxin.streak.ui.theme.BreakCrimson
import com.dingxin.streak.ui.theme.BreakCrimsonSoft
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.FillCool
import com.dingxin.streak.ui.theme.GraceSlate
import com.dingxin.streak.ui.theme.GraceSlateSoft
import com.dingxin.streak.ui.theme.HairlineCool
import com.dingxin.streak.ui.theme.InkMuted
import com.dingxin.streak.ui.theme.InkObsidian
import com.dingxin.streak.ui.theme.InkSecondary
import com.dingxin.streak.ui.theme.SlatePrimary
import com.dingxin.streak.ui.theme.accentColor
import com.dingxin.streak.ui.theme.softColor
import java.time.LocalDate

@Composable
fun HomeScreen(
    uiState: DingXinUiState,
    onAddHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onToggleTodayHeld: (Long) -> Unit,
    onOpenRelapse: (Habit) -> Unit,
    onUndoTodayRelapse: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatEpochDayWithWeekday(uiState.todayEpochDay),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = InkObsidian
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (uiState.habits.isEmpty()) {
                            "保持纯粹，从今天开始"
                        } else {
                            "今日已守住 ${uiState.todayConfirmedCount} / ${uiState.habits.size}"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = InkSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = CardSurface,
                    border = BorderStroke(0.75.dp, HairlineCool),
                    modifier = Modifier.size(38.dp)
                ) {
                    IconButton(onClick = onAddHabit) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "新增",
                            tint = SlatePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (uiState.habits.isEmpty()) {
            item {
                EmptyCheckInCard(onAddHabit = onAddHabit)
            }
        } else {
            items(uiState.habits, key = { it.habit.id }) { item ->
                CheckInCard(
                    item = item,
                    onEdit = { onEditHabit(item.habit) },
                    onToggleTodayHeld = { onToggleTodayHeld(item.habit.id) },
                    onOpenRelapse = { onOpenRelapse(item.habit) },
                    onUndoTodayRelapse = { onUndoTodayRelapse(item.habit.id) }
                )
            }
        }
    }
}

@Composable
private fun CheckInCard(
    item: HabitUiItem,
    onEdit: () -> Unit,
    onToggleTodayHeld: () -> Unit,
    onOpenRelapse: () -> Unit,
    onUndoTodayRelapse: () -> Unit
) {
    val habit = item.habit
    val stats = item.stats
    val habitColor = HabitColor.fromKey(habit.colorKey)
    val accent = habitColor.accentColor()
    val soft = habitColor.softColor()

    val isTodayHeld = stats.todayStatus == DayStatus.HELD
    val isTodayGrace = stats.todayVisualState == VisualDayState.GRACE_RELAPSE
    val isTodayHard = stats.todayVisualState == VisualDayState.HARD_RELAPSE
    val isTodayRelapse = isTodayGrace || isTodayHard

    val quotaText = when {
        stats.weeklyRelapsesUsed == 0 -> "本周破戒 0/${StreakCalculator.WEEKLY_GRACE_LIMIT}"
        stats.weeklyRelapsesUsed == StreakCalculator.WEEKLY_GRACE_LIMIT -> "本周容错已用"
        else -> "本周破戒 ${stats.weeklyRelapsesUsed}/${StreakCalculator.WEEKLY_GRACE_LIMIT}"
    }
    val quotaBg = when {
        stats.weeklyRelapsesUsed == 0 -> FillCool
        stats.weeklyRelapsesUsed == StreakCalculator.WEEKLY_GRACE_LIMIT -> GraceSlateSoft
        else -> BreakCrimsonSoft
    }
    val quotaFg = when {
        stats.weeklyRelapsesUsed == 0 -> InkSecondary
        stats.weeklyRelapsesUsed == StreakCalculator.WEEKLY_GRACE_LIMIT -> GraceSlate
        else -> BreakCrimson
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, HairlineCool),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = soft,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = habitIconVector(habit.iconKey),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkObsidian,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (habit.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = habit.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "编辑",
                        tint = InkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Streak hero + weekly grace tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${stats.currentStreakDays}",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 40.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isTodayHard) BreakCrimson else InkObsidian
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "天",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = quotaBg,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = quotaText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = quotaFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current calendar week Mon-Sun strip
            CurrentWeekStrip(
                days = stats.currentWeekDays,
                accent = accent,
                soft = soft
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pure 2-button check-in actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleTodayHeld,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTodayHeld) soft else accent,
                        contentColor = if (isTodayHeld) accent else CardSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(42.dp)
                ) {
                    if (isTodayHeld) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(text = "已守住", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Text(text = "今日守住", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (isTodayRelapse) {
                    OutlinedButton(
                        onClick = onUndoTodayRelapse,
                        border = BorderStroke(0.75.dp, HairlineCool),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = InkSecondary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "撤销破戒", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenRelapse,
                        border = BorderStroke(0.75.dp, HairlineCool),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = InkSecondary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Text(text = "破戒", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentWeekStrip(
    days: List<WeekDayDot>,
    accent: Color,
    soft: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FillCool.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { dot ->
            val date = LocalDate.ofEpochDay(dot.epochDay)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (dot.isToday) "今" else weekdayShort(date.dayOfWeek),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (dot.isToday) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (dot.isToday) InkObsidian else InkMuted
                )
                Box(
                    modifier = Modifier.size(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (dot.state) {
                        VisualDayState.CONFIRMED_HELD -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(accent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        VisualDayState.AUTO_HELD -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(soft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(accent, CircleShape)
                                )
                            }
                        }
                        VisualDayState.GRACE_RELAPSE -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(GraceSlateSoft, CircleShape)
                                    .border(1.dp, GraceSlate.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .height(2.dp)
                                        .background(GraceSlate, CircleShape)
                                )
                            }
                        }
                        VisualDayState.HARD_RELAPSE -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(BreakCrimsonSoft, CircleShape)
                                    .border(1.dp, BreakCrimson.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(BreakCrimson, CircleShape)
                                )
                            }
                        }
                        VisualDayState.TODAY_PENDING -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .border(1.4.dp, accent.copy(alpha = 0.8f), CircleShape)
                            )
                        }
                        VisualDayState.BEFORE_START, VisualDayState.FUTURE -> {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(HairlineCool, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCheckInCard(onAddHabit: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, HairlineCool),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "暂无打卡项目",
                style = MaterialTheme.typography.titleMedium,
                color = InkObsidian
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "添加一个想守住的习惯，每周留有 1 次容错。",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAddHabit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlatePrimary,
                    contentColor = CardSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("新增项目")
            }
        }
    }
}
