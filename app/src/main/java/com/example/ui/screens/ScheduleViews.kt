package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.ClassBlock
import com.example.data.model.ScheduleSettings
import com.example.data.model.getOverlappingClasses
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.PaperOutlinedButton
import com.example.ui.theme.ScheduleTheme
import com.example.util.LanePlacement
import com.example.util.ScheduleLayoutHelper
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private fun currentDayOfWeekMonFirst(): Int {
    return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
}

private fun formatTabular24h(totalMinutes: Int): String {
    val safe = ((totalMinutes % 1440) + 1440) % 1440
    return String.format(Locale.US, "%02d:%02d", safe / 60, safe % 60)
}

private fun formatCompactGridHour(hour24: Int): String {
    val normalized = ((hour24 % 24) + 24) % 24
    val display = when {
        normalized == 0 -> 12
        normalized > 12 -> normalized - 12
        else -> normalized
    }
    return "$display${if (normalized >= 12) "P" else "A"}"
}

private fun compactCourseLabel(name: String): String {
    val trimmed = name.trim()
    val dashParts = trimmed.split(" - ", " – ", ": ")
    if (dashParts.size > 1 && dashParts.first().length in 2..12) {
        return dashParts.first().trim()
    }
    val words = trimmed.split(Regex("""\s+""")).filter { it.isNotBlank() }
    if (words.size >= 2 && words[0].length <= 6 && words[1].any { it.isDigit() }) {
        return "${words[0]} ${words[1]}"
    }
    if (trimmed.length <= 14) return trimmed
    val initials = words.filter { it.length > 2 && it.lowercase(Locale.US) !in setOf("and", "the", "for", "with") }
    return if (initials.size >= 2) {
        initials.take(4).joinToString("") { it.first().uppercaseChar().toString() }
    } else {
        trimmed.take(12)
    }
}

private sealed interface TimelineRow {
    val rowKey: String

    data class ClassRow(
        val block: ClassBlock,
        val overlapping: List<ClassBlock>,
        val isNow: Boolean
    ) : TimelineRow {
        override val rowKey: String = "class_${block.id}"
    }

    data class NowRuleRow(val minuteOfDay: Int) : TimelineRow {
        override val rowKey: String = "now_rule"
    }

    data class FreeGapRow(val gapMinutes: Int, val index: Int) : TimelineRow {
        override val rowKey: String = "gap_$index"
    }
}

private fun buildTimelineRows(
    sortedClasses: List<ClassBlock>,
    showNowRule: Boolean,
    nowMinutes: Int
): List<TimelineRow> {
    val rows = mutableListOf<TimelineRow>()
    var nowInserted = false
    var maxEndSoFar = -1

    for ((idx, cls) in sortedClasses.withIndex()) {
        val start = cls.startHour * 60 + cls.startMinute
        val end = start + cls.durationMinutes

        if (idx > 0 && maxEndSoFar in 0 until start) {
            val gap = start - maxEndSoFar
            if (gap >= 15) {
                if (showNowRule && !nowInserted && nowMinutes in maxEndSoFar until start) {
                    rows.add(TimelineRow.NowRuleRow(nowMinutes))
                    nowInserted = true
                }
                rows.add(TimelineRow.FreeGapRow(gap, idx))
            }
        }

        if (showNowRule && !nowInserted && nowMinutes <= start) {
            rows.add(TimelineRow.NowRuleRow(nowMinutes))
            nowInserted = true
        }

        val overlapping = cls.getOverlappingClasses(sortedClasses)
        val isNow = showNowRule && nowMinutes in start until end
        rows.add(TimelineRow.ClassRow(cls, overlapping, isNow))

        if (showNowRule && !nowInserted && nowMinutes in start until end) {
            rows.add(TimelineRow.NowRuleRow(nowMinutes))
            nowInserted = true
        }

        maxEndSoFar = maxOf(maxEndSoFar, end)
    }

    if (showNowRule && !nowInserted) {
        rows.add(TimelineRow.NowRuleRow(nowMinutes))
    }
    return rows
}

@Composable
fun MainScheduleContainer(
    classes: List<ClassBlock>,
    settings: ScheduleSettings,
    activePlacementBlock: ClassBlock?,
    gridStyle: String = "classic",
    viewMode: String,
    onViewModeChange: (String) -> Unit,
    onClassClick: (ClassBlock) -> Unit,
    onGridClassClick: (ClassBlock) -> Unit = onClassClick,
    onStartPlacement: (ClassBlock) -> Unit,
    onCancelPlacement: () -> Unit,
    onPlaceBlock: (ClassBlock, Int, Int) -> Unit,
    onUnscheduleBlock: (ClassBlock) -> Unit,
    onAddClassClick: () -> Unit,
    onChooseFromPoolClick: () -> Unit = {},
    includeSaturday: Boolean = false,
    enableTapToPeek: Boolean = false,
    bottomDockPadding: Dp = 92.dp,
    currentTimeMinutesOverride: Int? = null,
    todayDayOverride: Int? = null
) {
    val planner = ScheduleTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(planner.paperBackground)
    ) {
        if (viewMode == "timeline") {
            DailyTimelineView(
                classes = classes,
                settings = settings,
                activePlacementBlock = activePlacementBlock,
                onClassClick = onClassClick,
                onCancelPlacement = onCancelPlacement,
                onPlaceBlock = onPlaceBlock,
                onUnscheduleBlock = onUnscheduleBlock,
                onAddClassClick = onAddClassClick,
                onChooseFromPoolClick = onChooseFromPoolClick,
                bottomDockPadding = bottomDockPadding,
                currentTimeMinutesOverride = currentTimeMinutesOverride,
                todayDayOverride = todayDayOverride
            )
        } else {
            WeeklyGridView(
                classes = classes,
                settings = settings,
                activePlacementBlock = activePlacementBlock,
                gridStyle = gridStyle,
                includeSaturday = includeSaturday,
                enableTapToPeek = enableTapToPeek,
                bottomDockPadding = bottomDockPadding,
                currentTimeMinutesOverride = currentTimeMinutesOverride,
                todayDayOverride = todayDayOverride,
                onClassClick = onGridClassClick,
                onStartPlacement = onStartPlacement,
                onCancelPlacement = onCancelPlacement,
                onPlaceBlock = onPlaceBlock,
                onUnscheduleBlock = onUnscheduleBlock
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTimelineView(
    classes: List<ClassBlock>,
    settings: ScheduleSettings,
    activePlacementBlock: ClassBlock?,
    onClassClick: (ClassBlock) -> Unit,
    onCancelPlacement: () -> Unit = {},
    onPlaceBlock: (ClassBlock, Int, Int) -> Unit,
    onUnscheduleBlock: (ClassBlock) -> Unit,
    onAddClassClick: () -> Unit,
    onChooseFromPoolClick: () -> Unit = {},
    initialSelectedDay: Int? = null,
    bottomDockPadding: Dp = 92.dp,
    currentTimeMinutesOverride: Int? = null,
    todayDayOverride: Int? = null
) {
    val planner = ScheduleTheme.colors

    var selectedDay by rememberSaveable {
        val initial = initialSelectedDay ?: run {
            val today = todayDayOverride ?: currentDayOfWeekMonFirst()
            if (!settings.showWeekends && today > 6) 1 else today
        }
        mutableIntStateOf(initial)
    }

    LaunchedEffect(settings.showWeekends) {
        if (!settings.showWeekends && selectedDay > 6) {
            selectedDay = 1
        }
    }

    var currentTimeMinutes by remember(currentTimeMinutesOverride) {
        mutableIntStateOf(
            currentTimeMinutesOverride ?: Calendar.getInstance().let {
                it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
            }
        )
    }
    var todayMonFirst by remember(todayDayOverride) {
        mutableIntStateOf(todayDayOverride ?: currentDayOfWeekMonFirst())
    }
    LaunchedEffect(currentTimeMinutesOverride, todayDayOverride) {
        if (currentTimeMinutesOverride != null && todayDayOverride != null) return@LaunchedEffect
        while (true) {
            val cal = Calendar.getInstance()
            if (todayDayOverride == null) todayMonFirst = currentDayOfWeekMonFirst()
            if (currentTimeMinutesOverride == null) {
                currentTimeMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            }
            delay(30_000L)
        }
    }

    val scheduledClasses = remember(classes) { classes.filter { it.isScheduled } }
    val poolCount = remember(classes) { classes.count { !it.isScheduled } }
    val daysRange = if (settings.showWeekends) 1..7 else 1..6
    val dayClassesSorted = remember(scheduledClasses, selectedDay) {
        scheduledClasses
            .filter { it.dayOfWeek == selectedDay }
            .sortedWith(
                compareBy<ClassBlock> { it.startHour * 60 + it.startMinute }
                    .thenBy { it.durationMinutes }
                    .thenBy { it.id }
            )
    }

    val liveNowClass = remember(dayClassesSorted, selectedDay, todayMonFirst, currentTimeMinutes) {
        if (selectedDay != todayMonFirst) null
        else dayClassesSorted.firstOrNull { cls ->
            val start = cls.startHour * 60 + cls.startMinute
            currentTimeMinutes in start until (start + cls.durationMinutes)
        }
    }
    val nextTodayClass = remember(dayClassesSorted, selectedDay, todayMonFirst, currentTimeMinutes) {
        if (selectedDay != todayMonFirst) null
        else dayClassesSorted.firstOrNull { cls ->
            (cls.startHour * 60 + cls.startMinute) > currentTimeMinutes
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(planner.paperBackground)
            .testTag("daily_timeline_view")
    ) {
        // 6-day MON–SAT (or MON–SUN) pill scrubber
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(planner.paperBackground)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (day in daysRange) {
                val count = scheduledClasses.count { it.dayOfWeek == day }
                DaySelectorChip(
                    day = day,
                    isSelected = selectedDay == day,
                    isToday = day == todayMonFirst,
                    classesCount = count,
                    onClick = { selectedDay = day },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("day_chip_$day")
                )
            }
        }

        // Compact single-line Now / Next status strip
        val totalMinutes = dayClassesSorted.sumOf { it.durationMinutes }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(planner.paperSheet)
                .padding(horizontal = 16.dp, vertical = 9.dp)
                .testTag("today_status_strip"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedDay == todayMonFirst && (liveNowClass != null || nextTodayClass != null)) {
                val active = liveNowClass ?: nextTodayClass!!
                val startMin = active.startHour * 60 + active.startMinute
                val endMin = startMin + active.durationMinutes
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(
                            color = if (liveNowClass != null) planner.terracotta else planner.inkPrimary,
                            shape = CircleShape
                        )
                )
                Text(
                    text = if (liveNowClass != null) "Now" else "Next",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (liveNowClass != null) planner.terracotta else planner.inkPrimary
                )
                val detail = buildString {
                    append(active.name)
                    append(if (liveNowClass != null) " until ${formatTabular24h(endMin)}" else " at ${formatTabular24h(startMin)}")
                    if (active.room.isNotBlank()) append(" · ${active.room}")
                }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = planner.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = ScheduleLayoutHelper.dayFullName(selectedDay).uppercase(Locale.US),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = planner.inkSecondary,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (dayClassesSorted.isEmpty()) "Open day"
                    else "${dayClassesSorted.size} ${if (dayClassesSorted.size == 1) "class" else "classes"} · ${ScheduleLayoutHelper.formatDuration(totalMinutes)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = planner.inkSecondary
                )
            }
        }
        HorizontalDivider(color = planner.ruleFine)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(planner.paperBackground)
        ) {
            if (dayClassesSorted.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 24.dp,
                            top = 24.dp,
                            end = 24.dp,
                            bottom = if (activePlacementBlock != null) 220.dp else bottomDockPadding + 16.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.EventNote,
                        contentDescription = null,
                        tint = planner.inkSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Classes on ${ScheduleLayoutHelper.dayFullName(selectedDay)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = planner.inkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (poolCount > 0) {
                            "Add a new class or place one of $poolCount waiting in Queue."
                        } else {
                            "Tap + to add a class or sync from CCC e-GURO."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = planner.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClayPrimaryButton(
                            onClick = onAddClassClick,
                            modifier = Modifier.testTag("add_class_empty_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Class", style = MaterialTheme.typography.labelLarge)
                        }
                        if (poolCount > 0) {
                            PaperOutlinedButton(
                                onClick = onChooseFromPoolClick,
                                modifier = Modifier.testTag("choose_from_pool_empty_button")
                            ) {
                                Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose from Queue", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                val rows = remember(dayClassesSorted, selectedDay, todayMonFirst, currentTimeMinutes) {
                    buildTimelineRows(
                        sortedClasses = dayClassesSorted,
                        showNowRule = selectedDay == todayMonFirst,
                        nowMinutes = currentTimeMinutes
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        top = 12.dp,
                        end = 14.dp,
                        bottom = if (activePlacementBlock != null) 220.dp else bottomDockPadding + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(rows, key = { it.rowKey }) { row ->
                        when (row) {
                            is TimelineRow.NowRuleRow -> LiveTimeRuleRow(minuteOfDay = row.minuteOfDay)
                            is TimelineRow.FreeGapRow -> FreeGapIndicatorRow(gapMinutes = row.gapMinutes)
                            is TimelineRow.ClassRow -> TimelineClassCard(
                                classBlock = row.block,
                                overlappingClasses = row.overlapping,
                                isNowInSession = row.isNow,
                                onClick = { onClassClick(row.block) },
                                onUnschedule = { onUnscheduleBlock(row.block) }
                            )
                        }
                    }
                }
            }

            // Placement Quick Slot Tray
            if (activePlacementBlock != null) {
                val safeStart = settings.startHour.coerceIn(0, 22)
                val safeEnd = settings.endHour.coerceIn(safeStart + 1, 23)
                val blockColor = remember(activePlacementBlock.colorHex) {
                    parseColorSafe(activePlacementBlock.colorHex, planner.inkPrimary)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 12.dp, end = 12.dp, bottom = bottomDockPadding)
                        .testTag("timeline_placement_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = planner.paperSheet,
                    border = BorderStroke(1.5.dp, planner.terracotta),
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(blockColor, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = activePlacementBlock.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = planner.inkPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ScheduleLayoutHelper.formatDuration(activePlacementBlock.durationMinutes)} · ${ScheduleLayoutHelper.dayFullName(selectedDay)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = planner.terracotta
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            PaperOutlinedButton(
                                onClick = onCancelPlacement,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("cancel_placement_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cancel", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Choose start time on ${ScheduleLayoutHelper.dayFullName(selectedDay)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = planner.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (h in safeStart until safeEnd) {
                                val hourLabel = ScheduleLayoutHelper.formatHourShort(h)
                                PaperOutlinedButton(
                                    onClick = { onPlaceBlock(activePlacementBlock, selectedDay, h) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .testTag("place_slot_${selectedDay}_$h")
                                        .semantics {
                                            contentDescription = "Select start time $hourLabel on ${ScheduleLayoutHelper.dayFullName(selectedDay)}"
                                        }
                                ) {
                                    Text(
                                        text = hourLabel,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTimeRuleRow(minuteOfDay: Int) {
    val planner = ScheduleTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .testTag("live_time_rule"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatTabular24h(minuteOfDay),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = planner.terracotta,
            modifier = Modifier.width(52.dp)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(planner.terracotta, CircleShape)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.5.dp,
            color = planner.terracotta
        )
    }
}

@Composable
private fun FreeGapIndicatorRow(gapMinutes: Int) {
    val planner = ScheduleTheme.colors
    val dashColor = planner.ruleStrong
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(52.dp))
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = dashColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
        }
        Text(
            text = "${ScheduleLayoutHelper.formatDuration(gapMinutes)} free",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = planner.inkSecondary,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = dashColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
        }
    }
}

@Composable
private fun DaySelectorChip(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    classesCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val planner = ScheduleTheme.colors
    val fullName = ScheduleLayoutHelper.dayFullName(day)
    val shortName = ScheduleLayoutHelper.dayShortName(day).uppercase(Locale.US)
    val countDescription = if (classesCount == 0) "no classes"
    else "$classesCount ${if (classesCount == 1) "class" else "classes"}"
    val todayDescription = if (isToday) ", today" else ""

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .semantics(mergeDescendants = true) {
                selected = isSelected
                contentDescription = "$fullName$todayDescription, $countDescription"
            }
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = when {
            isSelected -> planner.inkPrimary
            else -> planner.paperSheet
        },
        border = BorderStroke(
            width = if (isSelected || isToday) 1.5.dp else 1.dp,
            color = when {
                isSelected -> planner.inkPrimary
                isToday -> planner.terracotta.copy(alpha = 0.7f)
                else -> planner.ruleFine
            }
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 8.dp)
        ) {
            Text(
                text = shortName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.4.sp
                ),
                color = when {
                    isSelected -> planner.paperSheet
                    isToday -> planner.terracotta
                    else -> planner.inkPrimary
                },
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(
                        color = when {
                            classesCount <= 0 -> Color.Transparent
                            isSelected -> planner.terracotta
                            else -> planner.terracotta.copy(alpha = 0.85f)
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimelineClassCard(
    classBlock: ClassBlock,
    overlappingClasses: List<ClassBlock> = emptyList(),
    isNowInSession: Boolean = false,
    onClick: () -> Unit,
    onUnschedule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val planner = ScheduleTheme.colors
    val cardColor = remember(classBlock.colorHex) {
        parseColorSafe(classBlock.colorHex, Color(0xFF3B5B8C))
    }
    val startTotal = classBlock.startHour * 60 + classBlock.startMinute
    val endTotal = startTotal + classBlock.durationMinutes.coerceAtLeast(1)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("timeline_card_${classBlock.id}"),
        verticalAlignment = Alignment.Top
    ) {
        // Left-aligned tabular start / end times
        Column(
            modifier = Modifier
                .width(52.dp)
                .padding(top = 12.dp, end = 6.dp)
        ) {
            Text(
                text = formatTabular24h(startTotal),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (isNowInSession) planner.terracotta else planner.inkPrimary,
                maxLines = 1
            )
            Text(
                text = formatTabular24h(endTotal),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = planner.inkSecondary,
                maxLines = 1
            )
        }

        // Clean 1dp bordered class card with soft architectural pigment tint + 3dp left strip
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable(onClickLabel = "Edit ${classBlock.name}", onClick = onClick),
            colors = CardDefaults.cardColors(containerColor = planner.paperSheet),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(
                width = if (isNowInSession) 1.5.dp else 1.dp,
                color = if (isNowInSession) planner.terracotta else planner.ruleStrong
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardColor.copy(alpha = if (planner.isDark) 0.14f else 0.05f))
                    .drawBehind {
                        drawRect(
                            color = cardColor,
                            size = Size(3.dp.toPx(), size.height)
                        )
                    }
                    .padding(start = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = classBlock.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = planner.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (classBlock.room.isNotBlank()) {
                            Surface(
                                color = planner.surfaceVariant,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.5.dp, planner.ruleStrong)
                            ) {
                                Text(
                                    text = classBlock.room,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = planner.inkPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Surface(
                            color = planner.surfaceVariant,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = ScheduleLayoutHelper.formatDuration(classBlock.durationMinutes),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = planner.inkSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (overlappingClasses.isNotEmpty()) {
                            val firstOverlap = overlappingClasses.first()
                            val ovStart = firstOverlap.startHour * 60 + firstOverlap.startMinute
                            Surface(
                                color = planner.terracottaContainer,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.testTag("overlap_tag_${classBlock.id}")
                            ) {
                                Text(
                                    text = "Overlaps ${formatTabular24h(ovStart)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = planner.onTerracottaContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (classBlock.professor.isNotBlank()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = planner.inkSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = classBlock.professor,
                                style = MaterialTheme.typography.bodySmall,
                                color = planner.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(end = 2.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = onClick) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit ${classBlock.name}",
                            tint = planner.inkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onUnschedule) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Move ${classBlock.name} to queue",
                            tint = planner.inkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyGridView(
    classes: List<ClassBlock>,
    settings: ScheduleSettings,
    activePlacementBlock: ClassBlock?,
    gridStyle: String = "classic",
    includeSaturday: Boolean = false,
    enableTapToPeek: Boolean = false,
    bottomDockPadding: Dp = 92.dp,
    currentTimeMinutesOverride: Int? = null,
    todayDayOverride: Int? = null,
    onClassClick: (ClassBlock) -> Unit,
    onStartPlacement: (ClassBlock) -> Unit,
    onCancelPlacement: () -> Unit,
    onPlaceBlock: (ClassBlock, Int, Int) -> Unit,
    onUnscheduleBlock: (ClassBlock) -> Unit
) {
    val planner = ScheduleTheme.colors
    var activePlacementDay by remember { mutableStateOf<Int?>(null) }
    var activePlacementHour by remember { mutableStateOf<Int?>(null) }
    var draggingBlockId by remember { mutableStateOf<Int?>(null) }
    var peekBlockId by rememberSaveable { mutableStateOf<Int?>(null) }

    val safeStartHour = settings.startHour.coerceIn(0, 22)
    val safeEndHour = settings.endHour.coerceIn(safeStartHour + 1, 23)
    val numHours = safeEndHour - safeStartHour
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val rowHeightDp = 64.dp * fontScale
    val timeGutterWidth = if (fontScale > 1.3f) 46.dp else 34.dp

    val scheduledClasses = remember(classes) { classes.filter { it.isScheduled } }
    val visibleDays = when {
        settings.showWeekends -> 1..7
        includeSaturday -> 1..6
        else -> 1..5
    }

    val selectedPeekBlock = remember(scheduledClasses, peekBlockId) {
        peekBlockId?.let { id -> scheduledClasses.find { it.id == id } }
    }

    val currentTimeMinutes = currentTimeMinutesOverride ?: remember {
        Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
    }
    val todayMonFirst = todayDayOverride ?: remember { currentDayOfWeekMonFirst() }

    val laneByDay = remember(scheduledClasses, visibleDays) {
        visibleDays.associateWith { day ->
            ScheduleLayoutHelper.computeDayLanes(scheduledClasses.filter { it.dayOfWeek == day })
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(planner.paperBackground)
            .testTag("weekly_grid_view")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Full Mon–Fri / Mon–Sat Matrix Headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(planner.paperSheet)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(timeGutterWidth))
                for (day in visibleDays) {
                    val isToday = day == todayMonFirst
                    Text(
                        text = ScheduleLayoutHelper.dayShortName(day).uppercase(Locale.US),
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = ScheduleLayoutHelper.dayFullName(day) },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = if (isToday) planner.terracotta else planner.inkPrimary
                    )
                }
            }
            HorizontalDivider(color = planner.ruleStrong)

            // Scrollable Matrix Body
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(planner.paperSheet)
                    .verticalScroll(rememberScrollState())
            ) {
                val density = LocalDensity.current
                val totalSheetWidthPx = with(density) { maxWidth.toPx() }
                val gutterPx = with(density) { timeGutterWidth.toPx() }
                val dayColumnWidthPx = ((totalSheetWidthPx - gutterPx) / visibleDays.count()).coerceAtLeast(1f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (selectedPeekBlock != null) bottomDockPadding + 136.dp else bottomDockPadding)
                ) {
                    // Hour Rows & Drop Targets
                    Column {
                        for (h in 0 until numHours) {
                            val currentHour = safeStartHour + h
                            val hourLabel = formatCompactGridHour(currentHour)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeightDp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(timeGutterWidth)
                                        .height(rowHeightDp)
                                        .padding(top = 3.dp, end = 4.dp),
                                    contentAlignment = Alignment.TopEnd
                                ) {
                                    Text(
                                        text = hourLabel,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = planner.inkSecondary
                                    )
                                }

                                Row(modifier = Modifier.weight(1f)) {
                                    for (day in visibleDays) {
                                        val placement = activePlacementBlock
                                        val isPlacementActive = placement != null
                                        val isHovered = isPlacementActive &&
                                            activePlacementDay == day &&
                                            activePlacementHour == currentHour

                                        val cellBg by animateColorAsState(
                                            targetValue = when {
                                                isHovered -> planner.sageContainer
                                                isPlacementActive -> planner.sageContainer.copy(alpha = 0.25f)
                                                else -> planner.paperSheet
                                            },
                                            animationSpec = tween(100),
                                            label = "cellBg"
                                        )

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(rowHeightDp)
                                                .background(cellBg)
                                                .border(
                                                    width = if (isHovered) 1.5.dp else 0.5.dp,
                                                    color = if (isHovered) planner.sagePrimary else planner.ruleFine
                                                )
                                                .then(
                                                    if (placement != null) {
                                                        Modifier
                                                            .testTag("grid_slot_${day}_$currentHour")
                                                            .clickable {
                                                                onPlaceBlock(placement, day, currentHour)
                                                                activePlacementDay = null
                                                                activePlacementHour = null
                                                            }
                                                            .semantics {
                                                                contentDescription = "Place ${placement.name} on ${ScheduleLayoutHelper.dayFullName(day)} at ${ScheduleLayoutHelper.formatHourShort(currentHour)}"
                                                            }
                                                    } else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isPlacementActive) {
                                                Icon(
                                                    imageVector = if (isHovered) Icons.Filled.CheckCircle else Icons.Filled.AddCircle,
                                                    contentDescription = null,
                                                    tint = if (isHovered) planner.sagePrimary
                                                    else planner.sagePrimary.copy(alpha = 0.55f),
                                                    modifier = Modifier.size(if (isHovered) 22.dp else 16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Positioned Course Blocks Overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = timeGutterWidth)
                    ) {
                        for (day in visibleDays) {
                            val dayClasses = scheduledClasses.filter { it.dayOfWeek == day }
                            val dayLanes = laneByDay[day].orEmpty()
                            val columnBeingDragged = dayClasses.any { it.id == draggingBlockId }

                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(rowHeightDp * numHours)
                                    .zIndex(if (columnBeingDragged) 20f else 1f)
                            ) {
                                val colWidthDp = maxWidth
                                for (cls in dayClasses) {
                                    val startFraction = cls.startHour + cls.startMinute / 60f
                                    val endFraction = startFraction + cls.durationMinutes.coerceAtLeast(15) / 60f
                                    if (endFraction <= safeStartHour || startFraction >= safeEndHour) continue

                                    val clampedStart = maxOf(startFraction, safeStartHour.toFloat())
                                    val clampedEnd = minOf(endFraction, safeEndHour.toFloat())
                                    val offsetY = ((clampedStart - safeStartHour) * rowHeightDp.value).dp
                                    val cardHeight = ((clampedEnd - clampedStart) * rowHeightDp.value).dp.coerceAtLeast(24.dp)

                                    val lane = dayLanes[cls.id] ?: LanePlacement(0, 1)
                                    val laneWidth = colWidthDp / lane.totalLanes
                                    val laneOffsetX = laneWidth * lane.laneIndex
                                    val overlapping = cls.getOverlappingClasses(scheduledClasses)

                                    ClassGridCard(
                                        classBlock = cls,
                                        overlappingClasses = overlapping,
                                        lanePlacement = lane,
                                        gridStyle = gridStyle,
                                        isSelected = enableTapToPeek && peekBlockId == cls.id,
                                        visibleDays = visibleDays,
                                        safeStartHour = safeStartHour,
                                        safeEndHour = safeEndHour,
                                        dayColumnWidthPx = dayColumnWidthPx,
                                        rowHeightDp = rowHeightDp,
                                        modifier = Modifier
                                            .offset(x = laneOffsetX, y = offsetY)
                                            .width(laneWidth)
                                            .height(cardHeight)
                                            .padding(horizontal = 1.dp, vertical = 1.dp),
                                        onClick = {
                                            if (enableTapToPeek) {
                                                peekBlockId = if (peekBlockId == cls.id) null else cls.id
                                            } else {
                                                onClassClick(cls)
                                            }
                                        },
                                        onMoveRequest = {
                                            onStartPlacement(cls)
                                            activePlacementDay = cls.dayOfWeek
                                            activePlacementHour = cls.startHour.coerceIn(safeStartHour, safeEndHour - 1)
                                        },
                                        onUnscheduleRequest = { onUnscheduleBlock(cls) },
                                        onPlaceBlock = { block, targetDay, targetHour ->
                                            onPlaceBlock(block, targetDay, targetHour)
                                            activePlacementDay = null
                                            activePlacementHour = null
                                        },
                                        onCancelPlacement = {
                                            onCancelPlacement()
                                            activePlacementDay = null
                                            activePlacementHour = null
                                        },
                                        onDragStateChange = { isDragging ->
                                            draggingBlockId = if (isDragging) cls.id else null
                                            if (!isDragging) {
                                                activePlacementDay = null
                                                activePlacementHour = null
                                            }
                                        },
                                        onDragTargetChange = { targetDay, targetHour ->
                                            activePlacementDay = targetDay
                                            activePlacementHour = targetHour
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Live current-time vermilion line across the matrix
                    val nowFraction = currentTimeMinutes / 60f
                    if (nowFraction in safeStartHour.toFloat()..safeEndHour.toFloat()) {
                        val lineY = ((nowFraction - safeStartHour) * rowHeightDp.value).dp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = timeGutterWidth)
                                .offset(y = lineY)
                                .zIndex(15f)
                                .testTag("week_live_time_line"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(planner.terracotta, CircleShape)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.5.dp,
                                color = planner.terracotta
                            )
                        }
                    }
                }
            }
        }

        // Inline Bottom Tap-to-Peek Details Card
        AnimatedVisibility(
            visible = enableTapToPeek && selectedPeekBlock != null,
            enter = fadeIn(tween(140)) + slideInVertically(tween(160)) { it / 3 },
            exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 3 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = bottomDockPadding)
                .zIndex(25f)
        ) {
            selectedPeekBlock?.let { peek ->
                val peekColor = parseColorSafe(peek.colorHex, planner.inkPrimary)
                val peekOverlaps = peek.getOverlappingClasses(scheduledClasses)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("week_peek_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = planner.paperSheet,
                    border = BorderStroke(1.dp, planner.ruleStrong),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(4.dp)
                                .background(peekColor)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = peek.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = planner.inkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { peekBlockId = null },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Dismiss peek",
                                        tint = planner.inkSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${ScheduleLayoutHelper.dayFullName(peek.dayOfWeek)} · ${
                                    ScheduleLayoutHelper.formatTimeRange(
                                        peek.startHour,
                                        peek.startMinute,
                                        peek.durationMinutes
                                    )
                                }${if (peek.room.isNotBlank()) " · ${peek.room}" else ""}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = planner.inkSecondary
                            )
                            if (peekOverlaps.isNotEmpty()) {
                                val ov = peekOverlaps.first()
                                Text(
                                    text = "Overlaps ${ov.name} (${formatTabular24h(ov.startHour * 60 + ov.startMinute)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = planner.terracotta,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClayPrimaryButton(
                                    onClick = {
                                        peekBlockId = null
                                        onClassClick(peek)
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("peek_edit_button")
                                ) {
                                    Text("Edit Slot", style = MaterialTheme.typography.labelLarge)
                                }
                                PaperOutlinedButton(
                                    onClick = {
                                        peekBlockId = null
                                        onUnscheduleBlock(peek)
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("peek_queue_button")
                                ) {
                                    Text("Move to Queue", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassGridCard(
    classBlock: ClassBlock,
    overlappingClasses: List<ClassBlock> = emptyList(),
    lanePlacement: LanePlacement = LanePlacement(0, 1),
    gridStyle: String = "classic",
    isSelected: Boolean = false,
    visibleDays: IntRange = 1..5,
    safeStartHour: Int = 8,
    safeEndHour: Int = 18,
    dayColumnWidthPx: Float = 160f,
    rowHeightDp: Dp = 64.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onMoveRequest: () -> Unit,
    onUnscheduleRequest: () -> Unit,
    onPlaceBlock: (ClassBlock, Int, Int) -> Unit,
    onCancelPlacement: () -> Unit,
    onDragStateChange: (Boolean) -> Unit,
    onDragTargetChange: (Int, Int) -> Unit
) {
    val planner = ScheduleTheme.colors
    val cardColor = remember(classBlock.colorHex) {
        parseColorSafe(classBlock.colorHex, Color(0xFF3B5B8C))
    }

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val rowHeightPx = with(density) { rowHeightDp.toPx() }

    var isDragging by remember(classBlock.id) { mutableStateOf(false) }
    var dragOffset by remember(classBlock.id) { mutableStateOf(Offset.Zero) }
    val isOverlapping = overlappingClasses.isNotEmpty()
    val isNarrowLane = lanePlacement.totalLanes > 1
    val isShortBlock = classBlock.durationMinutes <= 45

    val maxStartHour = (safeEndHour - 1).coerceAtLeast(safeStartHour)

    val dragGestureModifier = Modifier.pointerInput(
        classBlock.id,
        classBlock.dayOfWeek,
        classBlock.startHour,
        classBlock.startMinute,
        visibleDays,
        safeStartHour,
        safeEndHour,
        dayColumnWidthPx
    ) {
        detectDragGesturesAfterLongPress(
            onDragStart = {
                isDragging = true
                dragOffset = Offset.Zero
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDragStateChange(true)
                onMoveRequest()
                onDragTargetChange(
                    classBlock.dayOfWeek.coerceIn(visibleDays),
                    classBlock.startHour.coerceIn(safeStartHour, maxStartHour)
                )
            },
            onDrag = { change, dragAmount ->
                change.consume()
                dragOffset = Offset(dragOffset.x + dragAmount.x, dragOffset.y + dragAmount.y)
                val deltaDays = (dragOffset.x / dayColumnWidthPx).roundToInt()
                val deltaHours = (dragOffset.y / rowHeightPx).roundToInt()
                val targetDay = (classBlock.dayOfWeek + deltaDays).coerceIn(visibleDays)
                val targetHour = (classBlock.startHour + deltaHours).coerceIn(safeStartHour, maxStartHour)
                onDragTargetChange(targetDay, targetHour)
            },
            onDragEnd = {
                isDragging = false
                val deltaDays = (dragOffset.x / dayColumnWidthPx).roundToInt()
                val deltaHours = (dragOffset.y / rowHeightPx).roundToInt()
                val targetDay = (classBlock.dayOfWeek + deltaDays).coerceIn(visibleDays)
                val targetHour = (classBlock.startHour + deltaHours).coerceIn(safeStartHour, maxStartHour)
                dragOffset = Offset.Zero
                onDragStateChange(false)
                onPlaceBlock(classBlock, targetDay, targetHour)
            },
            onDragCancel = {
                isDragging = false
                dragOffset = Offset.Zero
                onDragStateChange(false)
                onCancelPlacement()
            }
        )
    }

    // Soft tinted architectural surface with 3dp left pigment strip (never flooded red on overlaps)
    val containerColor = when {
        gridStyle == "minimal" -> planner.surfaceVariant
        else -> cardColor.copy(alpha = if (planner.isDark) 0.24f else 0.12f)
    }
    val borderColor = when {
        isSelected || isDragging -> planner.terracotta
        gridStyle == "minimal" -> planner.ruleStrong
        else -> cardColor.copy(alpha = if (planner.isDark) 0.55f else 0.36f)
    }

    val timeRange = remember(classBlock.startHour, classBlock.startMinute, classBlock.durationMinutes) {
        ScheduleLayoutHelper.formatTimeRange(
            classBlock.startHour,
            classBlock.startMinute,
            classBlock.durationMinutes
        )
    }
    val accessibleDesc = buildString {
        append(classBlock.name)
        append(", ")
        append(ScheduleLayoutHelper.dayFullName(classBlock.dayOfWeek))
        append(", ")
        append(timeRange)
        if (classBlock.room.isNotBlank()) append(", ${classBlock.room}")
        if (classBlock.professor.isNotBlank()) append(", ${classBlock.professor}")
        if (isOverlapping) append(", conflicts with ${overlappingClasses.joinToString { it.name }}")
    }

    Box(modifier = modifier.zIndex(if (isDragging || isSelected) 30f else 1f)) {
        if (isDragging) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cardColor.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = cardColor.copy(alpha = 0.55f),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                            ),
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                    }
            )
        }

        Card(
            modifier = Modifier
                .fillMaxSize()
                .defaultMinSize(minHeight = 24.dp)
                .then(dragGestureModifier)
                .graphicsLayer {
                    scaleX = if (isDragging) 1.04f else 1f
                    scaleY = if (isDragging) 1.04f else 1f
                    alpha = if (isDragging) 0.92f else 1f
                    translationX = if (isDragging) dragOffset.x else 0f
                    translationY = if (isDragging) dragOffset.y else 0f
                }
                .semantics(mergeDescendants = true) {
                    contentDescription = accessibleDesc
                    onClick(label = "Peek class details") {
                        onClick()
                        true
                    }
                }
                .clickable(onClickLabel = "Peek class details", onClick = onClick)
                .testTag("class_card_${classBlock.id}"),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(if (isSelected || isDragging) 1.5.dp else 1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(3.dp)
                        .background(cardColor)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            start = if (isNarrowLane) 2.dp else 4.dp,
                            top = 3.dp,
                            end = 2.dp,
                            bottom = 2.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = remember(classBlock.name) { compactCourseLabel(classBlock.name) },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isNarrowLane) 9.sp else 10.5.sp,
                                lineHeight = 12.sp,
                                letterSpacing = 0.sp
                            ),
                            color = planner.inkPrimary,
                            maxLines = if (isNarrowLane || isShortBlock) 1 else 2,
                            softWrap = !isNarrowLane && !isShortBlock,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isOverlapping) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 2.dp)
                                    .size(5.dp)
                                    .background(planner.terracotta, CircleShape)
                            )
                        }
                    }

                    if (!isNarrowLane && !isShortBlock && classBlock.room.isNotBlank()) {
                        Text(
                            text = classBlock.room,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
                            color = planner.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun parseColorSafe(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(ScheduleLayoutHelper.normalizeColorHex(hex)))
} catch (_: Exception) {
    fallback
}
