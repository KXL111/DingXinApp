package com.dingxin.streak.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.HairlineCool
import com.dingxin.streak.ui.theme.InkSecondary
import com.dingxin.streak.ui.theme.SlatePrimary
import com.dingxin.streak.ui.theme.SlateSoft

enum class AppTab(val label: String, val icon: ImageVector) {
    CHECK_IN("打卡", Icons.Rounded.TaskAlt),
    RECORD("记录", Icons.Rounded.CalendarMonth)
}

@Composable
fun FloatingBottomBar(
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    continuousPosition: () -> Float,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val gap = 4.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = CardSurface.copy(alpha = 0.96f),
            shadowElevation = 4.dp,
            border = BorderStroke(0.75.dp, HairlineCool)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                    .drawBehind {
                        val width = (size.width - gap.toPx()) / 2f
                        val position = continuousPosition().coerceIn(0f, 1f)
                        val fraction = if (layoutDirection == LayoutDirection.Rtl) 1f - position else position
                        drawRoundRect(
                            color = SlateSoft,
                            topLeft = Offset((width + gap.toPx()) * fraction, 0f),
                            size = Size(width, size.height),
                            cornerRadius = CornerRadius(size.height / 2f)
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    val proximity = (1f - abs(continuousPosition() - tab.ordinal)).coerceIn(0f, 1f)
                    val fg = lerp(InkSecondary, SlatePrimary, proximity)
                    Surface(
                        color = Color.Transparent,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(42.dp)
                            .clip(CircleShape)
                            .semantics { selected = active }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!active) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = fg,
                                modifier = Modifier.size(18.dp).graphicsLayer {
                                    val proximity = (1f - abs(continuousPosition() - tab.ordinal)).coerceIn(0f, 1f)
                                    scaleX = 0.95f + proximity * 0.12f
                                    scaleY = scaleX
                                    translationY = -1.dp.toPx() * proximity
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}
