package com.dingxin.streak.ui.calendar

import com.dingxin.streak.ui.components.FocusSheet
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import java.time.LocalDate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dingxin.streak.data.model.CalendarDayCell
import com.dingxin.streak.data.model.DayRecord
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import com.dingxin.streak.data.model.HabitColor
import com.dingxin.streak.data.model.VisualDayState
import com.dingxin.streak.domain.StreakCalculator
import com.dingxin.streak.ui.DingXinUiState
import com.dingxin.streak.ui.components.formatEpochDayFull
import com.dingxin.streak.ui.components.formatEpochDayShort
import com.dingxin.streak.ui.components.habitIconVector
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
import java.time.YearMonth

@Composable
fun CalendarScreen(
    uiState: DingXinUiState,
    onSelectHabit: (Long) -> Unit,
    onShiftMonth: (Long) -> Unit,
    onResetMonth: () -> Unit,
    onSetDayStatus: (habitId: Long, epochDay: Long, status: DayStatus, note: String) -> Unit,
    onOpenRelapseForDay: (Habit, Long, String) -> Unit,
    onClearDayRecord: (habitId: Long, epochDay: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val selectedItem = uiState.habits.firstOrNull { it.habit.id == uiState.selectedRecordHabitId }
        ?: uiState.habits.firstOrNull()

    var showStats by remember(selectedItem?.habit?.id) { mutableStateOf(false) }
    var inspectingCell by remember { mutableStateOf<CalendarDayCell?>(null) }
    val statsArrowRot by animateFloatAsState(if (showStats) 180f else 0f, tween(160), label = "statsArrow")
    val maxMonth = remember(uiState.todayEpochDay) {
        YearMonth.from(LocalDate.ofEpochDay(uiState.todayEpochDay))
    }

    val activeHabit = selectedItem?.habit
    val activeRecords = activeHabit?.let { uiState.recordsByHabit[it.id] }.orEmpty()
    val monthGrid = remember(
        activeHabit?.id,
        activeHabit?.startEpochDay,
        activeRecords,
        uiState.selectedMonth,
        uiState.todayEpochDay
    ) {
        activeHabit?.let {
            StreakCalculator.buildMonthGrid(
                habit = it,
                recordsByDay = activeRecords,
                yearMonth = uiState.selectedMonth,
                todayEpochDay = uiState.todayEpochDay
            )
        }
    }
    val monthRecords = remember(monthGrid, activeRecords) {
        monthGrid?.cells?.asReversed()?.mapNotNull { activeRecords[it.epochDay] }.orEmpty()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (uiState.habits.size == 1) "记录 · ${selectedItem?.habit?.name.orEmpty()}" else "记录",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkObsidian
                )
                if (selectedItem != null) {
                    TextButton(onClick = { showStats = !showStats }) {
                        Text(if (showStats) "收起统计" else "统计", color = SlatePrimary)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = SlatePrimary,
                            modifier = Modifier.size(16.dp).rotate(statsArrowRot)
                        )
                    }
                }
            }
        }

        if (selectedItem == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(0.75.dp, HairlineCool),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "请先在「打卡」页添加项目。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            return@LazyColumn
        }

        val habit = selectedItem.habit
        val stats = selectedItem.stats
        val habitColor = HabitColor.fromKey(habit.colorKey)
        val accent = habitColor.accentColor()
        val soft = habitColor.softColor()

        if (uiState.habits.size > 1) item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.habits.forEach { hItem ->
                    val active = hItem.habit.id == habit.id
                    val hc = HabitColor.fromKey(hItem.habit.colorKey)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) hc.softColor() else CardSurface,
                        border = BorderStroke(
                            0.75.dp,
                            if (active) hc.accentColor().copy(alpha = 0.5f) else HairlineCool
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (!active) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectHabit(hItem.habit.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = habitIconVector(hItem.habit.iconKey),
                                contentDescription = null,
                                tint = if (active) hc.accentColor() else InkSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = hItem.habit.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) hc.accentColor() else InkSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = showStats,
                enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(0.75.dp, HairlineCool),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 15.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatColumn("当前连续", "${stats.currentStreakDays}", "天", accent)
                        StatColumn("历史最长", "${stats.bestStreakDays}", "天", InkObsidian)
                        StatColumn("累计守住", "${stats.totalCleanDays}", "天", InkObsidian)
                        StatColumn("累计破戒", "${stats.totalRelapses}", "次", if (stats.totalRelapses > 0) BreakCrimson else InkSecondary)
                    }
                }
            }
        }

        // Calendar grid
        val grid = monthGrid ?: return@LazyColumn

        item {
            MonthCalendarCard(
                yearMonth = uiState.selectedMonth,
                maxMonth = maxMonth,
                leadingBlanks = grid.leadingBlanks,
                cells = grid.cells,
                accent = accent,
                soft = soft,
                onPrevMonth = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onShiftMonth(-1)
                },
                onNextMonth = {
                    if (uiState.selectedMonth < maxMonth) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShiftMonth(1)
                    }
                },
                onResetMonth = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResetMonth()
                },
                onTapDay = { cell ->
                    if (cell.isEditable) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        inspectingCell = cell
                    }
                }
            )
        }

        // Monthly records

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(0.75.dp, HairlineCool),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "本月记录 · ${monthRecords.size} 条",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkObsidian
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (monthRecords.isEmpty()) {
                        Text(
                            text = "暂无记录，点选日历中的日期即可补记。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    } else {
                        monthRecords.forEachIndexed { idx, record ->
                            val visualState = stats.classifiedStates[record.epochDay]
                            val cell = monthGrid.cells.firstOrNull { it.epochDay == record.epochDay }
                            val editable = cell?.isEditable == true
                            MonthRecordRow(
                                record = record,
                                visualState = visualState,
                                showChevron = editable,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (editable && cell != null) {
                                            Modifier.clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                inspectingCell = cell
                                            }
                                        } else Modifier
                                    )
                                    .padding(horizontal = 6.dp),
                                accent = accent
                            )
                            if (idx < monthRecords.lastIndex) {
                                HorizontalDivider(
                                    color = HairlineCool,
                                    thickness = 0.75.dp,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeCell = inspectingCell
    if (activeCell != null && selectedItem != null) {
        DayDetailSheet(
            habit = selectedItem.habit,
            cell = activeCell,
            onDismiss = { inspectingCell = null },
            onMarkHeld = {
                onSetDayStatus(selectedItem.habit.id, activeCell.epochDay, DayStatus.HELD, "")
                inspectingCell = null
            },
            onMarkRelapse = {
                val targetHabit = selectedItem.habit
                val day = activeCell.epochDay
                val existingNote = activeCell.note
                inspectingCell = null
                onOpenRelapseForDay(targetHabit, day, existingNote)
            },
            onResetAuto = {
                onClearDayRecord(selectedItem.habit.id, activeCell.epochDay)
                inspectingCell = null
            }
        )
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    unit: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun MonthCalendarCard(
    yearMonth: YearMonth,
    maxMonth: YearMonth,
    leadingBlanks: Int,
    cells: List<CalendarDayCell>,
    accent: Color,
    soft: Color,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetMonth: () -> Unit,
    onTapDay: (CalendarDayCell) -> Unit
) {
    val weekHeaders = listOf("一", "二", "三", "四", "五", "六", "日")
    val canGoNext = yearMonth < maxMonth

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(0.75.dp, HairlineCool),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "上月",
                        tint = InkObsidian
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${yearMonth.year}年${yearMonth.monthValue}月",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = InkObsidian
                    )
                    if (yearMonth != maxMonth) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FillCool,
                            border = BorderStroke(0.75.dp, HairlineCool),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onResetMonth)
                        ) {
                            Text(
                                text = "本月",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlatePrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onNextMonth, enabled = canGoNext) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "下月",
                        tint = if (canGoNext) InkObsidian else InkMuted.copy(alpha = 0.35f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                weekHeaders.forEach { header ->
                    Text(
                        text = header,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = Triple(yearMonth, leadingBlanks, cells),
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(110)) },
                label = "calendarMonth"
            ) { (_, blanks, monthCells) ->
                val totalSlots = blanks + monthCells.size
                val rowCount = (totalSlots + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (row in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 0 until 7) {
                                val slotIndex = row * 7 + col
                                val cellIndex = slotIndex - blanks
                                if (cellIndex !in monthCells.indices) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val cell = monthCells[cellIndex]
                                    CalendarDayItem(
                                        cell = cell,
                                        accent = accent,
                                        soft = soft,
                                        onClick = { onTapDay(cell) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = HairlineCool, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = accent, label = "确认守住")
                LegendItem(color = soft, borderColor = accent.copy(alpha = 0.3f), label = "自动守住")
                LegendItem(color = GraceSlateSoft, borderColor = GraceSlate.copy(alpha = 0.65f), label = "本周容错")
                LegendItem(color = BreakCrimsonSoft, borderColor = BreakCrimson.copy(alpha = 0.75f), label = "断连破戒")
            }
        }
    }
}

@Composable
private fun CalendarDayItem(
    cell: CalendarDayCell,
    accent: Color,
    soft: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (cell.state) {
        VisualDayState.CONFIRMED_HELD -> accent
        VisualDayState.AUTO_HELD -> soft
        VisualDayState.GRACE_RELAPSE -> GraceSlateSoft
        VisualDayState.HARD_RELAPSE -> BreakCrimsonSoft
        VisualDayState.TODAY_PENDING -> FillCool
        VisualDayState.BEFORE_START, VisualDayState.FUTURE -> Color.Transparent
    }
    val textColor = when (cell.state) {
        VisualDayState.CONFIRMED_HELD -> Color.White
        VisualDayState.AUTO_HELD -> accent
        VisualDayState.GRACE_RELAPSE -> GraceSlate
        VisualDayState.HARD_RELAPSE -> BreakCrimson
        VisualDayState.TODAY_PENDING -> InkObsidian
        VisualDayState.BEFORE_START, VisualDayState.FUTURE -> InkMuted.copy(alpha = 0.76f)
    }
    val borderColor = when {
        cell.isToday && cell.state != VisualDayState.CONFIRMED_HELD -> accent
        cell.state == VisualDayState.GRACE_RELAPSE -> GraceSlate.copy(alpha = 0.5f)
        cell.state == VisualDayState.HARD_RELAPSE -> BreakCrimson.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.2.dp, borderColor, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = cell.isEditable, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${cell.dayOfMonth}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (cell.isToday || cell.state == VisualDayState.CONFIRMED_HELD) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                fontFeatureSettings = "tnum"
            ),
            color = textColor
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    borderColor: Color = Color.Transparent
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, RoundedCornerShape(2.5.dp))
                .then(
                    if (borderColor != Color.Transparent) {
                        Modifier.border(0.9.dp, borderColor, RoundedCornerShape(2.5.dp))
                    } else {
                        Modifier
                    }
                )
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun MonthRecordRow(
    record: DayRecord,
    visualState: VisualDayState?,
    accent: Color,
    showChevron: Boolean,
    modifier: Modifier
) {
    val icon = when (visualState) {
        VisualDayState.GRACE_RELAPSE -> Icons.Rounded.RemoveCircleOutline
        VisualDayState.HARD_RELAPSE -> Icons.Rounded.ErrorOutline
        else -> Icons.Rounded.CheckCircleOutline
    }
    val tint = when (visualState) {
        VisualDayState.GRACE_RELAPSE -> GraceSlate
        VisualDayState.HARD_RELAPSE -> BreakCrimson
        else -> accent
    }
    val title = when (visualState) {
        VisualDayState.GRACE_RELAPSE -> "容错破戒（未断连）"
        VisualDayState.HARD_RELAPSE -> "破戒（中断连续）"
        else -> "确认守住"
    }

    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (record.status == DayStatus.RELAPSE) tint else InkObsidian
            )
            if (record.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }
        Text(
            text = formatEpochDayShort(record.epochDay),
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = InkMuted
        )
        if (showChevron) {
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = InkMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun DayDetailSheet(
    habit: Habit,
    cell: CalendarDayCell,
    onDismiss: () -> Unit,
    onMarkHeld: () -> Unit,
    onMarkRelapse: () -> Unit,
    onResetAuto: () -> Unit
) {
    val stateLabel = when (cell.state) {
        VisualDayState.CONFIRMED_HELD -> "已确认守住"
        VisualDayState.AUTO_HELD -> "自动计为守住"
        VisualDayState.GRACE_RELAPSE -> "容错破戒（未断连）"
        VisualDayState.HARD_RELAPSE -> "断连破戒"
        VisualDayState.TODAY_PENDING -> "今日待确认"
        VisualDayState.BEFORE_START, VisualDayState.FUTURE -> "未在统计范围内"
    }

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = formatEpochDayFull(cell.epochDay),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = InkObsidian
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${habit.name} · $stateLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            if (cell.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FillCool,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "备注：${cell.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkObsidian,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onMarkHeld,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlatePrimary,
                    contentColor = CardSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("标记守住", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onMarkRelapse,
                border = BorderStroke(0.75.dp, BreakCrimson.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BreakCrimson),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("标记破戒", style = MaterialTheme.typography.labelLarge)
            }

            if (cell.state == VisualDayState.CONFIRMED_HELD ||
                cell.state == VisualDayState.GRACE_RELAPSE ||
                cell.state == VisualDayState.HARD_RELAPSE
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onResetAuto,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = if (cell.isToday) "恢复待确认" else "恢复自动计算",
                        color = InkSecondary
                    )
                }
            }
        }
    }
}
