package com.dingxin.streak.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.HabitColor
import com.dingxin.streak.data.model.HabitUiItem
import com.dingxin.streak.data.model.VisualDayState
import com.dingxin.streak.ui.DingXinUiState
import com.dingxin.streak.ui.components.formatEpochDayWithWeekday
import com.dingxin.streak.ui.components.habitIconVector
import com.dingxin.streak.ui.theme.BreakCrimson
import com.dingxin.streak.ui.theme.GraceSlate
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.HairlineCool
import com.dingxin.streak.ui.theme.InkMuted
import com.dingxin.streak.ui.theme.InkObsidian
import com.dingxin.streak.ui.theme.InkSecondary
import com.dingxin.streak.ui.theme.SlatePrimary
import com.dingxin.streak.ui.theme.accentColor
import com.dingxin.streak.ui.theme.softColor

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
                    if (uiState.habits.isNotEmpty()) {
                        val count = uiState.todayRecordedCount
                        val total = uiState.habits.size
                        Text(
                            text = if (count == total) "今日已全部记录 · $total 项" else "今日已记录 $count / $total",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
                if (uiState.habits.isNotEmpty()) Surface(
                    shape = CircleShape,
                    color = CardSurface,
                    border = BorderStroke(0.75.dp, HairlineCool),
                    modifier = Modifier.size(44.dp)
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

        if (uiState.habits.isNotEmpty()) item {
            val progress = animateFloatAsState(
                uiState.todayRecordedCount.toFloat() / uiState.habits.size, tween(160), label = "today"
            )
            Spacer(Modifier.fillMaxWidth().height(4.dp).drawBehind {
                val radius = CornerRadius(size.height / 2)
                drawRoundRect(HairlineCool, cornerRadius = radius)
                drawRoundRect(SlatePrimary, size = Size(size.width * progress.value, size.height), cornerRadius = radius)
            })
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

    val haptic = LocalHapticFeedback.current
    val isTodayHeld = stats.todayStatus == DayStatus.HELD
    val isTodayRelapse = stats.todayStatus == DayStatus.RELAPSE
    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryPressed by primaryInteraction.collectIsPressedAsState()
    val primaryScale by animateFloatAsState(
        targetValue = if (primaryPressed) 0.97f else 1f,
        animationSpec = tween(100),
        label = "primaryScale"
    )
    val primaryContainer by animateColorAsState(
        targetValue = if (isTodayHeld) soft else accent,
        animationSpec = tween(160),
        label = "primaryBg"
    )
    val primaryContent by animateColorAsState(
        targetValue = if (isTodayHeld) accent else CardSurface,
        animationSpec = tween(160),
        label = "primaryFg"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, HairlineCool),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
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
                    val status = when (stats.todayVisualState) {
                        VisualDayState.CONFIRMED_HELD -> if (habit.subtitle.isBlank()) "今日已守住" else "今日已守住 · ${habit.subtitle}"
                        VisualDayState.GRACE_RELAPSE -> "已用本周容错"
                        VisualDayState.HARD_RELAPSE -> "今日破戒 · 连续中断"
                        else -> habit.subtitle.ifBlank { "今日待确认" }
                    }
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (stats.todayVisualState) {
                            VisualDayState.GRACE_RELAPSE -> GraceSlate
                            VisualDayState.HARD_RELAPSE -> BreakCrimson
                            VisualDayState.CONFIRMED_HELD -> accent
                            else -> InkSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${stats.currentStreakDays}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = when (stats.todayVisualState) {
                            VisualDayState.HARD_RELAPSE -> BreakCrimson
                            VisualDayState.GRACE_RELAPSE -> GraceSlate
                            else -> InkObsidian
                        }
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "天",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = InkMuted,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "编辑",
                        tint = InkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleTodayHeld()
                    },
                    interactionSource = primaryInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryContainer,
                        contentColor = primaryContent
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = primaryScale
                            scaleY = primaryScale
                        }
                        .semantics {
                            stateDescription = when {
                                isTodayHeld -> "已守住，点按可撤销"
                                isTodayRelapse -> "已记录破戒"
                                else -> "待确认"
                            }
                        }
                        .height(48.dp)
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
                        Text(text = if (isTodayRelapse) "改为守住" else "今日守住", style = MaterialTheme.typography.labelLarge)
                    }
                }

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (isTodayRelapse) onUndoTodayRelapse() else onOpenRelapse()
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isTodayRelapse) "撤销破戒" else "记录破戒", color = InkSecondary)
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
