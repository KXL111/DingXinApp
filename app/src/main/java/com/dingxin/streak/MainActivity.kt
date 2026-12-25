package com.dingxin.streak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.dingxin.streak.ui.components.FloatingBottomBar
import com.dingxin.streak.ui.components.HabitEditorSheet
import com.dingxin.streak.ui.components.RelapseSheet
import com.dingxin.streak.ui.home.HomeScreen
import com.dingxin.streak.ui.theme.BgFrost
import com.dingxin.streak.ui.theme.CardSurface
import com.dingxin.streak.ui.theme.DingXinTheme
import com.dingxin.streak.ui.theme.SlatePrimary

private data class RelapseTarget(
    val habit: Habit,
    val epochDay: Long,
    val initialNote: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DingXinTheme {
                DingXinAppRoot()
            }
        }
    }
}

@Composable
private fun DingXinAppRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(AppTab.CHECK_IN) }
    var relapseTarget by remember { mutableStateOf<RelapseTarget?>(null) }
    var showHabitEditor by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDateIfNeeded()
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = msg,
            duration = SnackbarDuration.Short
        )
        viewModel.clearSnackbar()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgFrost)
    ) {
        Crossfade(targetState = selectedTab, label = "tab_content") { tab ->
            when (tab) {
                AppTab.CHECK_IN -> HomeScreen(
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
                    uiState = uiState,
                    onSelectHabit = viewModel::selectRecordHabit,
                    onShiftMonth = viewModel::shiftCalendarMonth,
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
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(10.dp),
                containerColor = SlatePrimary,
                contentColor = CardSurface
            )
        }

        FloatingBottomBar(
            selectedTab = selectedTab,
            onSelect = { selectedTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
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
