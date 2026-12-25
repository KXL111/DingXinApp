package com.dingxin.streak.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.HabitColor
import com.dingxin.streak.data.model.HabitIcon
import com.dingxin.streak.ui.theme.BreakCrimson
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.FillCool
import com.dingxin.streak.ui.theme.HairlineCool
import com.dingxin.streak.ui.theme.InkMuted
import com.dingxin.streak.ui.theme.InkObsidian
import com.dingxin.streak.ui.theme.InkSecondary
import com.dingxin.streak.ui.theme.SlatePrimary
import com.dingxin.streak.ui.theme.accentColor
import com.dingxin.streak.ui.theme.softColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    editingHabit: Habit?,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (name: String, subtitle: String, iconKey: String, colorKey: String, startEpochDay: Long) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(editingHabit?.name.orEmpty()) }
    var subtitle by remember { mutableStateOf(editingHabit?.subtitle.orEmpty()) }
    var iconKey by remember { mutableStateOf(editingHabit?.iconKey ?: HabitIcon.SHIELD.key) }
    var colorKey by remember {
        mutableStateOf(
            HabitColor.fromKey(editingHabit?.colorKey ?: HabitColor.GLACIER.key).key
        )
    }
    var startEpochDay by remember {
        mutableLongStateOf(editingHabit?.startEpochDay ?: todayEpochDay)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SlatePrimary,
        unfocusedBorderColor = HairlineCool,
        focusedLabelColor = SlatePrimary
    )

    val selectedHabitColor = HabitColor.fromKey(colorKey)

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (editingHabit == null) "新建坚持项" else "编辑坚持项",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = InkObsidian
                )
                if (editingHabit != null && onDelete != null) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除",
                            tint = BreakCrimson
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("名称") },
                placeholder = { Text("如：早睡、戒糖") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("说明（可选）") },
                placeholder = { Text("如：23:00 前放下手机") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "开始日期",
                style = MaterialTheme.typography.titleSmall,
                color = InkObsidian
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "今天" to todayEpochDay,
                    "3天前" to todayEpochDay - 3L,
                    "7天前" to todayEpochDay - 7L
                ).forEach { (label, day) ->
                    val selected = startEpochDay == day
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) selectedHabitColor.softColor() else FillCool,
                        border = BorderStroke(
                            0.75.dp,
                            if (selected) selectedHabitColor.accentColor().copy(alpha = 0.45f) else HairlineCool
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                startEpochDay = day
                            }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) selectedHabitColor.accentColor() else InkSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FillCool,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { startEpochDay -= 1L }) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "前一天",
                            tint = InkObsidian
                        )
                    }
                    Text(
                        text = formatEpochDayFull(startEpochDay),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = InkObsidian
                    )
                    IconButton(
                        onClick = {
                            if (startEpochDay < todayEpochDay) startEpochDay += 1L
                        },
                        enabled = startEpochDay < todayEpochDay
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "后一天",
                            tint = if (startEpochDay < todayEpochDay) InkObsidian else InkMuted.copy(alpha = 0.45f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            var showStyle by remember { mutableStateOf(false) }
            val styleArrowRot by animateFloatAsState(if (showStyle) 180f else 0f, tween(160), label = "styleArrow")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showStyle = !showStyle }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showStyle) "收起外观" else "图标和颜色",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSecondary
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(18.dp).rotate(styleArrowRot)
                )
            }
            AnimatedVisibility(
                visible = showStyle,
                enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
            ) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = "色调",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkObsidian
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        HabitColor.entries.forEach { hc ->
                            val selected = hc.key == colorKey
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(hc.accentColor())
                                    .then(
                                        if (selected) Modifier.border(3.dp, hc.softColor(), CircleShape)
                                        else Modifier
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        colorKey = hc.key
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = hc.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "图标",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkObsidian
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HabitIcon.entries.forEach { hi ->
                            val selected = hi.key == iconKey
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) selectedHabitColor.softColor() else FillCool,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (selected) selectedHabitColor.accentColor().copy(alpha = 0.45f) else HairlineCool
                                ),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        iconKey = hi.key
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = habitIconVector(hi.key),
                                        contentDescription = hi.label,
                                        tint = if (selected) selectedHabitColor.accentColor() else InkSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onSave(name.trim(), subtitle.trim(), iconKey, colorKey, startEpochDay)
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlatePrimary,
                    contentColor = CardSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (editingHabit == null) "添加" else "保存修改",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showDeleteConfirm && editingHabit != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CardSurface,
            title = { Text("删除「${editingHabit.name}」？") },
            text = { Text("该项目的全部历史记录也会一并移除，此操作无法撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("确认删除", color = BreakCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消", color = InkSecondary)
                }
            }
        )
    }
}
