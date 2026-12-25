package com.dingxin.streak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

private val QUICK_TRIGGERS = listOf("熬夜", "压力", "无聊", "情绪", "饿了")

private fun toggleTriggerTag(current: String, tag: String): String {
    val parts = current.split('、').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
    if (tag in parts) parts.removeAll { it == tag } else parts.add(tag)
    return parts.joinToString("、")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RelapseSheet(
    habitName: String,
    epochDay: Long,
    willBreakStreak: Boolean,
    initialNote: String = "",
    onDismiss: () -> Unit,
    onConfirm: (note: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var note by remember { mutableStateOf(initialNote) }

    val toneFg = if (willBreakStreak) BreakCrimson else GraceSlate
    val toneBg = if (willBreakStreak) BreakCrimsonSoft else GraceSlateSoft
    val hintText = if (willBreakStreak) {
        "本周容错已用完，本次记录将中断当前连续。"
    } else {
        "本次将消耗本周 1 次容错机会，连续天数保留。"
    }
    val confirmText = if (willBreakStreak) "确认破戒" else "使用本周容错"

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "记录破戒 · $habitName",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = InkObsidian
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatEpochDayFull(epochDay),
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = toneBg,
                border = BorderStroke(0.75.dp, toneFg.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = toneFg,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_TRIGGERS.forEach { tag ->
                    val selected = note.split('、').any { it.trim() == tag }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) toneBg else FillCool,
                        border = BorderStroke(
                            0.75.dp,
                            if (selected) toneFg.copy(alpha = 0.4f) else HairlineCool
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                note = toggleTriggerTag(note, tag)
                            }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) toneFg else InkSecondary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "可选：备注原因",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                trailingIcon = if (note.isNotEmpty()) {
                    {
                        IconButton(onClick = { note = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "清空备注",
                                tint = InkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SlatePrimary,
                    unfocusedBorderColor = HairlineCool,
                    focusedLabelColor = SlatePrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfirm(note.trim())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = toneFg,
                    contentColor = CardSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = confirmText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
