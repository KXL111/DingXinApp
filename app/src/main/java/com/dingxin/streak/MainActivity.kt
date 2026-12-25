package com.dingxin.streak

import android.os.Bundle
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.ui.MainViewModel
import com.dingxin.streak.ui.calendar.CalendarScreen
import com.dingxin.streak.ui.components.AppTab
import com.dingxin.streak.ui.components.PanelHost
import com.dingxin.streak.ui.components.FloatingBottomBar
import com.dingxin.streak.ui.components.HabitEditorSheet
import com.dingxin.streak.ui.components.RelapseSheet
import com.dingxin.streak.ui.home.HomeScreen
import com.dingxin.streak.ui.theme.BgFrost
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.DingXinTheme
import com.dingxin.streak.ui.theme.InkObsidian
import com.dingxin.streak.ui.theme.SlatePrimary

private data class RelapseTarget(
    val habit: Habit,
    val epochDay: Long,
    val initialNote: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
        )
        setContent {
            DingXinTheme {
                PanelHost(
                    gripColor = SlatePrimary.copy(alpha = 0.36f),
                    scrim = InkObsidian.copy(alpha = 0.22f)
                ) { DingXinAppRoot() }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DingXinAppRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val pagerState = rememberPagerState { AppTab.entries.size }
    val tapOffset = remember { Animatable(0f) }
    var relapseTarget by remember { mutableStateOf<RelapseTarget?>(null) }
    var showHabitEditor by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDateIfNeeded()
    }

    LaunchedEffect(uiState.todayEpochDay) {
        while (LocalDate.now().toEpochDay() == uiState.todayEpochDay) {
            val now = ZonedDateTime.now()
            val tomorrow = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            delay(Duration.between(now, tomorrow).toMillis().coerceAtLeast(1000L))
        }
        viewModel.refreshDateIfNeeded()
    }

    LaunchedEffect(uiState.snackbar?.id) {
        val notice = uiState.snackbar ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        try {
            snackbarHostState.showSnackbar(
                message = notice.message,
                duration = SnackbarDuration.Short
            )
        } finally {
            viewModel.clearSnackbar(notice.id)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgFrost)
    ) {
        if (!uiState.isLoading) HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondBoundsPageCount = AppTab.entries.lastIndex,
            flingBehavior = PagerDefaults.flingBehavior(pagerState, snapAnimationSpec = tween(130))
        ) { page ->
            val pageModifier = Modifier.graphicsLayer {
                // 点按只移动目标页一小段，手势滑动仍由 Pager 控制。
                translationX = if (!pagerState.isScrollInProgress && page == pagerState.currentPage) {
                    -tapOffset.value.coerceIn(-1f, 1f) * 14.dp.toPx()
                } else 0f
                compositingStrategy = if (pagerState.isScrollInProgress) {
                    CompositingStrategy.Offscreen
                } else CompositingStrategy.Auto
            }
            when (AppTab.entries[page]) {
                AppTab.CHECK_IN -> HomeScreen(
                    modifier = pageModifier,
                    uiState = uiState,
                    onAddHabit = {
                        editingHabit = null
                        showHabitEditor = true
                    },
                    onEditHabit = { habit ->
                        editingHabit = habit
                        showHabitEditor = true
                    },
                    onToggleTodayHeld = { habitId ->
                        viewModel.toggleTodayHeld(habitId)
                    },
                    onOpenRelapse = { habit ->
                        relapseTarget = RelapseTarget(habit, uiState.todayEpochDay)
                    },
                    onUndoTodayRelapse = { habitId ->
                        viewModel.clearDayRecord(habitId, uiState.todayEpochDay)
                    }
                )
                AppTab.RECORD -> CalendarScreen(
                    modifier = pageModifier,
                    uiState = uiState,
                    onSelectHabit = viewModel::selectRecordHabit,
                    onShiftMonth = viewModel::shiftCalendarMonth,
                    onResetMonth = viewModel::resetCalendarToCurrentMonth,
                    onSetDayStatus = viewModel::setDayStatus,
                    onOpenRelapseForDay = { habit, epochDay, existingNote ->
                        relapseTarget = RelapseTarget(habit, epochDay, existingNote)
                    },
                    onClearDayRecord = viewModel::clearDayRecord
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(10.dp),
                containerColor = InkObsidian,
                contentColor = CardSurface
            )
        }

        PageNavigation(pagerState, tapOffset, Modifier.align(Alignment.BottomCenter))
    }

    val currentRelapse = relapseTarget
    if (currentRelapse != null) {
        val breaksStreak = viewModel.willRelapseBreakStreak(
            currentRelapse.habit.id,
            currentRelapse.epochDay
        )
        RelapseSheet(
            habitName = currentRelapse.habit.name,
            epochDay = currentRelapse.epochDay,
            willBreakStreak = breaksStreak,
            initialNote = currentRelapse.initialNote,
            onDismiss = { relapseTarget = null },
            onConfirm = { note ->
                viewModel.recordRelapse(currentRelapse.habit.id, currentRelapse.epochDay, note)
                relapseTarget = null
            }
        )
    }

    if (showHabitEditor) {
        HabitEditorSheet(
            editingHabit = editingHabit,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = {
                showHabitEditor = false
                editingHabit = null
            },
            onSave = { name, subtitle, iconKey, colorKey, startEpochDay ->
                viewModel.saveHabit(
                    editingId = editingHabit?.id,
                    name = name,
                    subtitle = subtitle,
                    iconKey = iconKey,
                    colorKey = colorKey,
                    startEpochDay = startEpochDay
                )
                showHabitEditor = false
                editingHabit = null
            },
            onDelete = editingHabit?.let { habitToDelete ->
                {
                    viewModel.deleteHabit(habitToDelete.id)
                    showHabitEditor = false
                    editingHabit = null
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageNavigation(
    pagerState: PagerState,
    tapOffset: Animatable<Float, AnimationVector1D>,
    modifier: Modifier
) {
    val scope = rememberCoroutineScope()
    fun position(): Float = pagerState.currentPage + pagerState.currentPageOffsetFraction +
        if (pagerState.isScrollInProgress) 0f else tapOffset.value
    FloatingBottomBar(
        selectedTab = AppTab.entries[pagerState.currentPage],
        continuousPosition = { position() },
        onSelect = { tab ->
            scope.launch {
                if (tab.ordinal == pagerState.currentPage && !pagerState.isScrollInProgress) return@launch
                val from = position()
                pagerState.scrollToPage(tab.ordinal)
                // 连点从指示条当前位置接续。
                tapOffset.snapTo(from - tab.ordinal)
                tapOffset.animateTo(0f, tween(125, easing = LinearOutSlowInEasing))
            }
        },
        modifier = modifier
    )
}
