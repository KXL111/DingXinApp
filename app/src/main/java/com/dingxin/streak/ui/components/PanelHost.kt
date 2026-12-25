package com.dingxin.streak.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dingxin.streak.ui.theme.HairlineCool

// 面板与页面共用 Activity 窗口。表单状态仍归调用方，外层只负责遮罩和手势。
private class Panel(
    val dismiss: () -> Unit,
    val body: @Composable ColumnScope.() -> Unit
) {
    var closing by mutableStateOf(false)
}

private val LocalPanel = staticCompositionLocalOf<MutableState<Panel?>> { error("Missing PanelHost") }

@Composable
internal fun FocusSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val slot = LocalPanel.current
    val latestDismiss by rememberUpdatedState(onDismiss)
    val latestContent by rememberUpdatedState(content)
    DisposableEffect(slot) {
        val panel = Panel({ latestDismiss() }) { latestContent() }
        slot.value = panel
        onDispose { if (slot.value === panel) slot.value = null }
    }
}

@Composable
internal fun PanelHost(
    gripColor: Color,
    scrim: Color,
    content: @Composable () -> Unit
) {
    val slot = remember { mutableStateOf<Panel?>(null) }
    CompositionLocalProvider(LocalPanel provides slot) {
        Box(Modifier.fillMaxSize()) {
            val panel = slot.value
            Box(if (panel == null) Modifier else Modifier.clearAndSetSemantics { }) {
                content()
            }
            if (panel != null) key(panel) {
                PanelOverlay(panel, gripColor, scrim)
            }
        }
    }
}

@Composable
private fun BoxScope.PanelOverlay(panel: Panel, gripColor: Color, scrim: Color) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val progress = remember { Animatable(0f) }
    val drag = remember(density, panel) {
        PanelDrag(with(density) { 72.dp.toPx() }, with(density) { 900.dp.toPx() }, scope) {
            panel.closing = true
        }
    }
    val closing = panel.closing
    fun close() { panel.closing = true }
    BackHandler { close() }
    LaunchedEffect(closing) {
        if (closing) {
            progress.animateTo(0f, tween(125))
            panel.dismiss()
        } else {
            progress.animateTo(1f, tween(185, easing = LinearOutSlowInEasing))
        }
    }
    Box(
        Modifier.fillMaxSize()
            .drawBehind { drawRect(scrim, alpha = progress.value) }
            .clickable(remember { MutableInteractionSource() }, indication = null,
                onClickLabel = "关闭面板", onClick = ::close)
    )
    Surface(
        modifier = Modifier.align(Alignment.BottomCenter)
            .statusBarsPadding().imePadding().widthIn(max = 640.dp).fillMaxWidth()
            .graphicsLayer {
                val offset = drag.offset.coerceAtMost(size.height)
                translationY = offset + (size.height - offset) * (1f - progress.value)
            }
            .semantics {
                paneTitle = "底部面板"
                dismiss { close(); true }
            }
            .nestedScroll(drag)
            .draggable(
                state = rememberDraggableState { delta -> drag.move(delta) },
                orientation = Orientation.Vertical,
                enabled = !closing,
                onDragStopped = { velocity -> drag.finish(velocity) }
            ),
        color = Color.White,
        border = BorderStroke(0.75.dp, HairlineCool),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(Modifier.navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(80.dp, 44.dp).clickable(onClickLabel = "收起面板") {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    close()
                },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(44.dp, 4.dp).graphicsLayer {
                    scaleX = 0.65f + 0.35f * progress.value
                }.background(gripColor, RoundedCornerShape(2.dp)))
            }
            Column(content = panel.body)
        }
    }
}

// 子列表先滚动，只有它到达顶部后，剩余的向下位移才用于收起面板。
private class PanelDrag(
    private val threshold: Float,
    private val minVelocity: Float,
    private val scope: CoroutineScope,
    private val dismiss: () -> Unit
) : NestedScrollConnection {
    var offset by mutableFloatStateOf(0f)
        private set
    private var rebound: Job? = null

    fun move(delta: Float): Float {
        rebound?.cancel()
        rebound = null
        val before = offset
        offset = (offset + delta).coerceAtLeast(0f)
        return offset - before
    }

    fun finish(velocity: Float) {
        if (offset <= 0f || rebound?.isActive == true) return
        if (offset >= threshold || velocity >= minVelocity) {
            dismiss()
        } else {
            rebound = scope.launch {
                animate(offset, 0f, animationSpec = tween(130)) { value, _ -> offset = value }
            }
        }
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.Drag && offset > 0f && available.y < 0f)
            Offset(0f, move(available.y)) else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.Drag && available.y > 0f)
            Offset(0f, move(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (offset <= 0f) return Velocity.Zero
        finish(available.y)
        return Velocity(0f, available.y)
    }
}

