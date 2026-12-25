package com.dingxin.streak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.dingxin.streak.ui.theme.InkObsidian
import com.dingxin.streak.ui.theme.InkSecondary

private val QUICK_TRIGGERS = listOf("熬夜", "压力", "无聊", "情绪", "饿了")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RelapseSheet(
    habitName: String,
    epochDay: Long,
    willBreakStreak: Boolean,
    initialNote: String = "",
    onDismiss: () -> Unit,
    onConfirm: (note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember { mutableStateOf(initialNote) }

    val toneFg = if (willBreakStreak) BreakCrimson else GraceSlate
    val toneBg = if (willBreakStreak) BreakCrimsonSoft else GraceSlateSoft
    val hintText = if (willBreakStreak) {
        "本周容错已用完，本次记录将中断当前连续。"
    } else {
        "本次将消耗本周 1 次容错机会，连续天数保留。"
    }
    val confirmText = if (willBreakStreak) "确认破戒" else "使用本周容错"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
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
                    val selected = note.contains(tag)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) toneBg else FillCool,
                        border = BorderStroke(
                            0.75.dp,
                            if (selected) toneFg.copy(alpha = 0.4f) else HairlineCool
                        ),
                        modifier = Modifier.clickable {
                            note = when {
                                note.isBlank() -> tag
                                note.contains(tag) -> note
                                else -> "$note、$tag"
                            }
                        }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) toneFg else InkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onConfirm(note.trim()) },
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
