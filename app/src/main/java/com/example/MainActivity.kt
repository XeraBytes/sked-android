package com.example

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ClassBlock
import com.example.data.model.getOverlappingClasses
import com.example.data.prefs.AppPreferences
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.PaperOutlinedButton
import com.example.ui.components.SkedLaunchIntro
import com.example.ui.components.SkedLogoMark
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.UpdateDownloadDialog
import com.example.ui.components.UpdateErrorDialog
import com.example.ui.components.WhatsNewDialog
import com.example.ui.dialogs.ClassEditDialog
import com.example.ui.dialogs.ClassQuickActionsDialog
import com.example.ui.dialogs.EguroLoginDialog
import com.example.ui.dialogs.SettingsDialog
import com.example.ui.screens.DailyTimelineView
import com.example.ui.screens.QueueAndSyncScreen
import com.example.ui.screens.WeeklyGridView
import com.example.ui.theme.ScheduleMakerTheme
import com.example.ui.theme.ScheduleTheme
import com.example.ui.viewmodel.ScheduleViewModel
import com.example.updater.AppUpdateInstaller
import com.example.util.ExportHelper
import com.example.util.ScheduleLayoutHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var themeMode by rememberSaveable {
                mutableStateOf(AppPreferences.getThemeMode(this))
            }

            val isDarkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            ScheduleMakerTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ScheduleApp(
                        themeMode = themeMode,
                        showLaunchIntro = true,
                        showWhatsNewIfUpdated = true,
                        onThemeModeChange = { newMode ->
                            themeMode = newMode
                            AppPreferences.setThemeMode(this, newMode)
                        }
                    )
                }
            }
        }
    }
}

suspend fun saveImageToInternalStorage(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        try {
            // Remove older copies so every replacement creates a distinct URI & invalidates caches cleanly
            context.filesDir.listFiles { file ->
                file.name.startsWith("reference_schedule_") && file.name.endsWith(".jpg")
            }?.forEach { it.delete() }

            val targetFile = File(context.filesDir, "reference_schedule_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(targetFile).toString()
        } catch (_: Exception) {
            null
        }
    }

fun getFileName(context: Context, uri: Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = it.getString(index)
                }
            }
        }
    }
    if (result == null) {
        result = uri.path?.substringAfterLast('/')
    }
    return result ?: "Selected file"
}

enum class SkedTab(val label: String, val testTag: String) {
    Today("Today", "nav_tab_today"),
    Week("Week", "nav_tab_week"),
    Queue("Queue", "nav_tab_pool")
}

data class ConflictData(
    val block: ClassBlock,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val overlapping: List<ClassBlock>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleApp(
    themeMode: String = "system",
    showLaunchIntro: Boolean = false,
    showWhatsNewIfUpdated: Boolean = false,
    initialTab: SkedTab? = null,
    onThemeModeChange: (String) -> Unit = {},
    viewModel: ScheduleViewModel = viewModel()
) {
    val context = LocalContext.current
    val planner = ScheduleTheme.colors
    val classes by viewModel.classBlocks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val updaterState by viewModel.updaterState.collectAsStateWithLifecycle()
    val eguroState by viewModel.eguroState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var introActive by rememberSaveable(showLaunchIntro) { mutableStateOf(showLaunchIntro) }
    var activeTab by rememberSaveable {
        mutableStateOf(
            initialTab ?: when (AppPreferences.getPreferredScheduleTab(context)) {
                "week" -> SkedTab.Week
                else -> SkedTab.Today
            }
        )
    }
    var weekIncludeSaturday by rememberSaveable { mutableStateOf(false) }
    var gridStyle by rememberSaveable { mutableStateOf("classic") }
    var showQuickAddSheet by rememberSaveable { mutableStateOf(false) }
    var queueSourceFocus by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var openImportSettings by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var showEguroDialog by rememberSaveable { mutableStateOf(false) }
    var editingClassId by rememberSaveable { mutableStateOf<Int?>(null) }
    var quickActionClassId by rememberSaveable { mutableStateOf<Int?>(null) }
    var activePlacementBlockId by rememberSaveable { mutableStateOf<Int?>(null) }
    var showExportMenu by remember { mutableStateOf(false) }

    // Rotation-safe conflict dialog state
    var conflictBlockId by rememberSaveable { mutableStateOf<Int?>(null) }
    var conflictDay by rememberSaveable { mutableIntStateOf(0) }
    var conflictHour by rememberSaveable { mutableIntStateOf(0) }
    var conflictMinute by rememberSaveable { mutableIntStateOf(0) }

    val activePlacementBlock = remember(classes, activePlacementBlockId) {
        activePlacementBlockId?.let { id -> classes.find { it.id == id } }
    }
    val selectedClassForEdit = remember(classes, editingClassId) {
        editingClassId?.let { id -> classes.find { it.id == id } }
    }
    val quickActionClass = remember(classes, quickActionClassId) {
        quickActionClassId?.let { id -> classes.find { it.id == id } }
    }
    val conflictDialogData = remember(classes, conflictBlockId, conflictDay, conflictHour, conflictMinute) {
        val block = conflictBlockId?.let { id -> classes.find { it.id == id } } ?: return@remember null
        val candidate = block.copy(dayOfWeek = conflictDay, startHour = conflictHour, startMinute = conflictMinute)
        val overlapping = candidate.getOverlappingClasses(classes)
        if (overlapping.isEmpty()) null
        else ConflictData(block, conflictDay, conflictHour, conflictMinute, overlapping)
    }

    LaunchedEffect(Unit) {
        viewModel.runStartupUpdateCheckIfNeeded(context)
    }

    LaunchedEffect(introActive, showWhatsNewIfUpdated) {
        if (!introActive && showWhatsNewIfUpdated) {
            viewModel.checkWhatsNewOnLaunch(context)
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val internalPath = saveImageToInternalStorage(context, uri)
                if (internalPath != null) {
                    viewModel.saveSettings(
                        schoolName = settings.schoolName,
                        termName = settings.termName,
                        startHour = settings.startHour,
                        endHour = settings.endHour,
                        showWeekends = settings.showWeekends,
                        screenshotUri = internalPath
                    )
                    Toast.makeText(context, "Reference photo saved locally", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not save reference photo", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val performUnscheduleWithUndo: (ClassBlock) -> Unit = { block ->
        viewModel.unscheduleClassBlock(block.id)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Moved \"${block.name}\" to pool",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undo()
            }
        }
    }

    val performAutoArrange: () -> Unit = {
        viewModel.autoArrangePool { placedCount, remainingCount ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val msg = when {
                    placedCount == 0 -> "No conflict-free slots available within grid hours"
                    remainingCount == 0 -> "Auto-arranged $placedCount ${if (placedCount == 1) "course" else "courses"}"
                    else -> "Auto-arranged $placedCount courses ($remainingCount left in pool)"
                }
                val res = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = if (placedCount > 0) "Undo" else null,
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed && placedCount > 0) {
                    viewModel.undo()
                }
            }
        }
    }

    val selectTab: (SkedTab) -> Unit = { target ->
        activeTab = target
        when (target) {
            SkedTab.Today -> AppPreferences.setPreferredScheduleTab(context, "today")
            SkedTab.Week -> AppPreferences.setPreferredScheduleTab(context, "week")
            SkedTab.Queue -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = planner.paperBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp)
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SkedLogoMark(
                            size = 24.dp,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                        Column {
                            Text(
                                text = settings.schoolName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = planner.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = settings.termName,
                                style = MaterialTheme.typography.bodySmall,
                                color = planner.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    if (activeTab == SkedTab.Week && !settings.showWeekends) {
                        Surface(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { weekIncludeSaturday = !weekIncludeSaturday }
                                .testTag("week_days_toggle"),
                            shape = RoundedCornerShape(8.dp),
                            color = planner.surfaceVariant,
                            border = BorderStroke(1.dp, planner.ruleStrong)
                        ) {
                            Text(
                                text = if (weekIncludeSaturday) "Mon–Sat" else "Mon–Fri",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = planner.inkPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showExportMenu = true },
                            modifier = Modifier.testTag("export_dropdown_button")
                        ) {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = "Export schedule",
                                tint = planner.inkPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showExportMenu,
                            onDismissRequest = { showExportMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Save PNG Image") },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        ExportHelper.downloadPngToDevice(context, classes, settings)
                                            .onSuccess { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                                            .onFailure { err -> Toast.makeText(context, "Export failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show() }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null) },
                                modifier = Modifier.testTag("download_png_button")
                            )
                            DropdownMenuItem(
                                text = { Text("Save PDF Document") },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        ExportHelper.downloadPdfToDevice(context, classes, settings)
                                            .onSuccess { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                                            .onFailure { err -> Toast.makeText(context, "Export failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show() }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Filled.PictureAsPdf, contentDescription = null) },
                                modifier = Modifier.testTag("download_pdf_button")
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Share Schedule Image") },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        ExportHelper.exportAndSharePhoto(context, classes, settings)
                                            .onSuccess { intent -> context.startActivity(intent) }
                                            .onFailure { err -> Toast.makeText(context, "Share failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show() }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                                modifier = Modifier.testTag("export_photo_button")
                            )
                            DropdownMenuItem(
                                text = { Text("Share Schedule PDF") },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        ExportHelper.exportAndSharePdf(context, classes, settings)
                                            .onSuccess { intent -> context.startActivity(intent) }
                                            .onFailure { err -> Toast.makeText(context, "Share failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show() }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Filled.PictureAsPdf, contentDescription = null) },
                                modifier = Modifier.testTag("export_pdf_button")
                            )
                            if (activeTab == SkedTab.Week) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(if (gridStyle == "classic") "Card Style: Neutral Paper" else "Card Style: Color Tinted") },
                                    onClick = {
                                        gridStyle = if (gridStyle == "classic") "minimal" else "classic"
                                        showExportMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (gridStyle == "classic") Icons.Filled.GridView else Icons.Outlined.GridView,
                                            contentDescription = null
                                        )
                                    },
                                    modifier = Modifier.testTag("grid_style_toggle_button")
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Theme: ${themeMode.replaceFirstChar { it.uppercase() }}") },
                                onClick = {
                                    val nextMode = when (themeMode) {
                                        "light" -> "dark"
                                        "dark" -> "system"
                                        else -> "light"
                                    }
                                    onThemeModeChange(nextMode)
                                },
                                leadingIcon = {
                                    val icon = when (themeMode) {
                                        "light" -> Icons.Filled.LightMode
                                        "dark" -> Icons.Filled.DarkMode
                                        else -> Icons.Filled.Contrast
                                    }
                                    Icon(icon, contentDescription = null)
                                },
                                modifier = Modifier.testTag("quick_theme_toggle_button")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (updaterState.availableUpdate != null) {
                                            "Install Update (v${updaterState.availableUpdate!!.versionName})"
                                        } else {
                                            "Check for Updates"
                                        }
                                    )
                                },
                                onClick = {
                                    showExportMenu = false
                                    if (updaterState.availableUpdate != null) {
                                        viewModel.openUpdateDialog()
                                    } else {
                                        viewModel.triggerUpdateCheck(context, manual = true) { msg, isLong ->
                                            Toast.makeText(
                                                context,
                                                msg,
                                                if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Filled.SystemUpdate, contentDescription = null) },
                                modifier = Modifier.testTag("menu_check_updates_button")
                            )
                        }
                    }

                    IconButton(
                        onClick = { openImportSettings = false; showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (updaterState.availableUpdate != null) {
                                    Badge(containerColor = planner.terracotta)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = planner.inkPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = planner.paperSheet
                )
            )
        }
    ) { innerPadding ->
        val poolCount = classes.count { !it.isScheduled }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    SkedTab.Today -> DailyTimelineView(
                        classes = classes,
                        settings = settings,
                        activePlacementBlock = activePlacementBlock,
                        onClassClick = { editingClassId = it.id },
                        onCancelPlacement = { activePlacementBlockId = null },
                        onPlaceBlock = { block, day, hour ->
                            val minute = block.startMinute
                            val candidate = block.copy(dayOfWeek = day, startHour = hour, startMinute = minute)
                            val overlapping = candidate.getOverlappingClasses(classes)
                            if (overlapping.isNotEmpty()) {
                                conflictBlockId = block.id
                                conflictDay = day
                                conflictHour = hour
                                conflictMinute = minute
                            } else {
                                viewModel.updateClassSchedule(block.id, day, hour, minute)
                                activePlacementBlockId = null
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Placed \"${block.name}\" on ${ScheduleLayoutHelper.dayFullName(day)} at ${ScheduleLayoutHelper.formatTime12h(hour, minute)}",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undo()
                                    }
                                }
                            }
                        },
                        onUnscheduleBlock = performUnscheduleWithUndo,
                        onAddClassClick = { showAddDialog = true },
                        onChooseFromPoolClick = { selectTab(SkedTab.Queue) }
                    )

                    SkedTab.Week -> WeeklyGridView(
                        classes = classes,
                        settings = settings,
                        activePlacementBlock = activePlacementBlock,
                        gridStyle = gridStyle,
                        includeSaturday = weekIncludeSaturday,
                        enableTapToPeek = true,
                        onClassClick = { editingClassId = it.id },
                        onStartPlacement = { activePlacementBlockId = it.id },
                        onCancelPlacement = { activePlacementBlockId = null },
                        onPlaceBlock = { block, day, hour ->
                            val minute = block.startMinute
                            val candidate = block.copy(dayOfWeek = day, startHour = hour, startMinute = minute)
                            val overlapping = candidate.getOverlappingClasses(classes)
                            if (overlapping.isNotEmpty()) {
                                conflictBlockId = block.id
                                conflictDay = day
                                conflictHour = hour
                                conflictMinute = minute
                            } else {
                                viewModel.updateClassSchedule(block.id, day, hour, minute)
                                activePlacementBlockId = null
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Placed \"${block.name}\" on ${ScheduleLayoutHelper.dayFullName(day)} at ${ScheduleLayoutHelper.formatTime12h(hour, minute)}",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undo()
                                    }
                                }
                            }
                        },
                        onUnscheduleBlock = performUnscheduleWithUndo
                    )

                    SkedTab.Queue -> QueueAndSyncScreen(
                        classes = classes,
                        settings = settings,
                        viewModel = viewModel,
                        initialExpandedSource = queueSourceFocus,
                        onClassClick = { editingClassId = it.id },
                        onScheduleClick = { block ->
                            activePlacementBlockId = block.id
                            selectTab(SkedTab.Today)
                        },
                        onDeleteClick = { block ->
                            viewModel.deleteClassBlockById(block.id)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val res = snackbarHostState.showSnackbar(
                                    message = "Deleted \"${block.name}\"",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    viewModel.undo()
                                }
                            }
                        },
                        onAutoArrangeClick = performAutoArrange,
                        onImportReferenceClick = { imagePickerLauncher.launch("image/*") },
                        onClearReferenceClick = {
                            viewModel.saveSettings(
                                schoolName = settings.schoolName,
                                termName = settings.termName,
                                startHour = settings.startHour,
                                endHour = settings.endHour,
                                showWeekends = settings.showWeekends,
                                screenshotUri = null
                            )
                            Toast.makeText(context, "Reference image cleared", Toast.LENGTH_SHORT).show()
                        },
                        onOpenSettingsClick = { openImportSettings = true; showSettingsDialog = true },
                        onClassesSaved = { savedCount ->
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = "Saved $savedCount ${if (savedCount == 1) "class" else "classes"} to your schedule",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        onViewScheduleClick = { selectTab(SkedTab.Today) },
                        onConnectEguroClick = {
                            viewModel.clearEguroError()
                            showEguroDialog = true
                        }
                    )
                }
            }

            // Week Placement Instruction Banner
            if (activePlacementBlock != null && activeTab != SkedTab.Today) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopCenter)
                        .testTag("placement_banner"),
                    colors = CardDefaults.cardColors(containerColor = planner.paperSheet),
                    border = BorderStroke(1.5.dp, planner.terracotta),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = planner.sagePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Placing: ${activePlacementBlock.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = planner.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ScheduleLayoutHelper.formatDuration(activePlacementBlock.durationMinutes)} · Tap any slot on the weekly sheet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = planner.inkSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        PaperOutlinedButton(
                            onClick = { activePlacementBlockId = null },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("cancel_weekly_placement_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Floating 3-Pill Dock + Separate Circular "+" Button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.testTag("bottom_nav_bar"),
                    shape = RoundedCornerShape(28.dp),
                    color = planner.paperSheet,
                    border = BorderStroke(1.dp, planner.ruleStrong),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(4.dp)
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkedTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .selectable(
                                        selected = selected,
                                        role = Role.Tab,
                                        onClick = {
                                            queueSourceFocus = null
                                            selectTab(tab)
                                        }
                                    )
                                    .testTag(tab.testTag),
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) planner.inkPrimary else Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) planner.paperSheet else planner.inkSecondary,
                                        maxLines = 1
                                    )
                                    if (tab == SkedTab.Queue && poolCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = planner.terracotta
                                        ) {
                                            Text(
                                                text = poolCount.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable { showQuickAddSheet = true }
                        .testTag("quick_add_fab"),
                    shape = CircleShape,
                    color = planner.terracotta,
                    contentColor = Color.White,
                    shadowElevation = 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Quick add or import",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }

    if (showQuickAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQuickAddSheet = false },
            sheetState = sheetState,
            containerColor = planner.paperSheet,
            contentColor = planner.inkPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 28.dp)
                    .testTag("quick_add_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ADD TO SCHEDULE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.0.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = planner.inkSecondary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 2
                ) {
                    QuickAddActionTile(
                        icon = Icons.Filled.Add,
                        title = "New Class",
                        subtitle = "Create manual slot",
                        onClick = {
                            showQuickAddSheet = false
                            showAddDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_new_class")
                    )
                    QuickAddActionTile(
                        icon = Icons.Filled.School,
                        title = "CCC e-GURO",
                        subtitle = "Sync portal classes",
                        onClick = {
                            showQuickAddSheet = false
                            viewModel.clearEguroError()
                            showEguroDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_eguro")
                    )
                    QuickAddActionTile(
                        icon = Icons.Filled.DocumentScanner,
                        title = "Scan / Paste",
                        subtitle = "PDF, image, or text",
                        onClick = {
                            showQuickAddSheet = false
                            queueSourceFocus = "extract"
                            selectTab(SkedTab.Queue)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_scan_paste")
                    )
                    QuickAddActionTile(
                        icon = Icons.Outlined.PhotoLibrary,
                        title = "Reference Img",
                        subtitle = if (settings.referenceScreenshotUri != null) "View offline photo" else "Save local copy",
                        onClick = {
                            showQuickAddSheet = false
                            if (settings.referenceScreenshotUri != null) {
                                queueSourceFocus = "reference"
                                selectTab(SkedTab.Queue)
                            } else {
                                imagePickerLauncher.launch("image/*")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_reference_img")
                    )
                }
            }
        }
    }

    if (quickActionClass != null) {
        val overlapping = quickActionClass.getOverlappingClasses(classes)
        ClassQuickActionsDialog(
            classBlock = quickActionClass,
            overlappingClasses = overlapping,
            onEdit = {
                quickActionClassId = null
                editingClassId = quickActionClass.id
            },
            onMove = {
                quickActionClassId = null
                activePlacementBlockId = quickActionClass.id
            },
            onMoveToPool = {
                quickActionClassId = null
                performUnscheduleWithUndo(quickActionClass)
            },
            onDismiss = { quickActionClassId = null }
        )
    }

    if (showAddDialog) {
        ClassEditDialog(
            classBlock = null,
            settings = settings,
            onDismiss = { showAddDialog = false },
            onSave = { name, prof, room, day, hour, min, duration, color ->
                viewModel.addClassBlock(name, prof, room, day, hour, min, duration, color)
                showAddDialog = false
                Toast.makeText(context, "Course added", Toast.LENGTH_SHORT).show()
            },
            onSaveMultiDay = { name, prof, room, days, hour, min, duration, color ->
                days.forEach { d ->
                    viewModel.addClassBlock(name, prof, room, d, hour, min, duration, color)
                }
                showAddDialog = false
                val msg = if (days.size > 1) "${days.size} course slots added" else "Course added"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (selectedClassForEdit != null) {
        val editing = selectedClassForEdit
        ClassEditDialog(
            classBlock = editing,
            settings = settings,
            onDismiss = { editingClassId = null },
            onSave = { name, prof, room, day, hour, min, duration, color ->
                val updated = editing.copy(
                    name = name,
                    professor = prof,
                    room = room,
                    dayOfWeek = day,
                    startHour = hour,
                    startMinute = min,
                    durationMinutes = duration,
                    colorHex = color
                )
                viewModel.updateClassBlock(updated)
                editingClassId = null
                Toast.makeText(context, "Course updated", Toast.LENGTH_SHORT).show()
            },
            onDelete = {
                viewModel.deleteClassBlockById(editing.id)
                editingClassId = null
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted \"${editing.name}\"",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.undo()
                    }
                }
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            openImport = openImportSettings,
            context = context,
            settings = settings,
            themeMode = themeMode,
            isCheckingUpdates = updaterState.isCheckingUpdates,
            updateStatusSummary = updaterState.updateStatusSummary,
            onThemeModeChange = onThemeModeChange,
            onCheckForUpdates = {
                viewModel.triggerUpdateCheck(context, manual = true) { msg, isLong ->
                    Toast.makeText(
                        context,
                        msg,
                        if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { showSettingsDialog = false },
            onSave = { name, term, start, end, showWE ->
                viewModel.saveSettings(name, term, start, end, showWE, settings.referenceScreenshotUri)
                showSettingsDialog = false
                Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
            },
            onResetDemo = {
                viewModel.seedDemoSchedule()
                showSettingsDialog = false
                Toast.makeText(context, "Sample schedule loaded", Toast.LENGTH_SHORT).show()
            },
            onClearAll = {
                viewModel.clearAllData()
                showSettingsDialog = false
                Toast.makeText(context, "All classes cleared", Toast.LENGTH_SHORT).show()
            },
            onOpenWhatsNew = {
                showSettingsDialog = false
                viewModel.openWhatsNewDialog(context)
            }
        )
    }

    if (conflictDialogData != null) {
        val data = conflictDialogData
        AlertDialog(
            onDismissRequest = { conflictBlockId = null },
            containerColor = planner.paperSheet,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Time Conflict", color = planner.inkPrimary)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Proposed placement:",
                        style = MaterialTheme.typography.labelMedium,
                        color = planner.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = planner.sageContainer.copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, planner.sagePrimary.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            val c = try {
                                Color(android.graphics.Color.parseColor(ScheduleLayoutHelper.normalizeColorHex(data.block.colorHex)))
                            } catch (_: Exception) {
                                planner.sagePrimary
                            }
                            Box(modifier = Modifier.size(12.dp).background(c, CircleShape))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(data.block.name, style = MaterialTheme.typography.labelLarge, color = planner.inkPrimary)
                                Text(
                                    text = "${ScheduleLayoutHelper.dayFullName(data.day)} · ${
                                        ScheduleLayoutHelper.formatTimeRange(
                                            data.hour,
                                            data.minute,
                                            data.block.durationMinutes
                                        )
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = planner.inkSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Overlaps with:",
                        style = MaterialTheme.typography.labelMedium,
                        color = planner.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    data.overlapping.forEach { other ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                val c = try {
                                    Color(android.graphics.Color.parseColor(ScheduleLayoutHelper.normalizeColorHex(other.colorHex)))
                                } catch (_: Exception) {
                                    MaterialTheme.colorScheme.primary
                                }
                                Box(modifier = Modifier.size(12.dp).background(c, CircleShape))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        other.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = "${ScheduleLayoutHelper.dayFullName(other.dayOfWeek)} · ${
                                            ScheduleLayoutHelper.formatTimeRange(
                                                other.startHour,
                                                other.startMinute,
                                                other.durationMinutes
                                            )
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Place alongside anyway?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = planner.inkPrimary
                    )
                }
            },
            confirmButton = {
                ClayPrimaryButton(
                    onClick = {
                        viewModel.updateClassSchedule(data.block.id, data.day, data.hour, data.minute)
                        conflictBlockId = null
                        activePlacementBlockId = null
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val res = snackbarHostState.showSnackbar(
                                message = "Placed \"${data.block.name}\" on ${ScheduleLayoutHelper.dayFullName(data.day)} at ${ScheduleLayoutHelper.formatTime12h(data.hour, data.minute)} (with conflict)",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (res == SnackbarResult.ActionPerformed) {
                                viewModel.undo()
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("confirm_conflict_placement_button")
                ) {
                    Text("Place Anyway", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                PaperOutlinedButton(
                    onClick = { conflictBlockId = null },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("dismiss_conflict_placement_button")
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            },
            modifier = Modifier.testTag("schedule_conflict_dialog")
        )
    }

    if (updaterState.showUpdateDialog && updaterState.availableUpdate != null) {
        val update = updaterState.availableUpdate!!
        val lifecycleOwner = LocalLifecycleOwner.current
        var canInstall by remember(update.versionName) {
            mutableStateOf(AppUpdateInstaller.canInstallPackages(context))
        }
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    canInstall = AppUpdateInstaller.canInstallPackages(context)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        UpdateAvailableDialog(
            release = update.release,
            latestVersion = update.versionName,
            needsInstallPermission = !canInstall,
            onInstallClick = {
                viewModel.startUpdateDownload(context, update.release) { errMsg ->
                    Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                }
            },
            onGrantPermissionClick = { AppUpdateInstaller.openInstallPermissionSettings(context) },
            onSkipVersion = { viewModel.skipUpdateVersion(context) },
            onDismiss = { viewModel.dismissUpdateDialog() },
            onOpenReleasePage = {
                val targetUrl = update.release.htmlUrl.ifBlank {
                    "https://github.com/${AppPreferences.getUpdateOwner(context)}/${AppPreferences.getUpdateRepo(context)}/releases"
                }
                AppUpdateInstaller.openReleasePage(context, targetUrl)
            }
        )
    }

    if (updaterState.showWhatsNewDialog) {
        WhatsNewDialog(
            versionName = BuildConfig.VERSION_NAME,
            notes = updaterState.whatsNewNotes,
            onDontShowAgain = { viewModel.dismissWhatsNewDialog(context, dontShowAgain = true) },
            onDismiss = { viewModel.dismissWhatsNewDialog(context, dontShowAgain = false) }
        )
    }

    if (updaterState.updateError != null) {
        val releaseUrl = updaterState.updateErrorReleaseUrl.orEmpty()
        UpdateErrorDialog(
            message = updaterState.updateError!!,
            hasReleaseUrl = releaseUrl.startsWith("https://", ignoreCase = true),
            onOpenReleasePage = {
                viewModel.clearUpdateError()
                AppUpdateInstaller.openReleasePage(context, releaseUrl)
            },
            onDismiss = { viewModel.clearUpdateError() }
        )
    }

    if (updaterState.downloadingRelease != null && updaterState.downloadProgress != null) {
        val prog = updaterState.downloadProgress!!
        UpdateDownloadDialog(
            versionName = updaterState.availableUpdate?.versionName ?: updaterState.downloadingRelease!!.tagName,
            downloadedBytes = prog.downloadedBytes,
            totalBytes = prog.totalBytes,
            onCancel = { viewModel.cancelUpdateDownload() }
        )
    }

    if (showEguroDialog) {
        EguroLoginDialog(
            initialUsername = eguroState.savedUsername,
            initialSchedulePath = eguroState.customSchedulePath,
            isSyncing = eguroState.isSyncing,
            errorMessage = eguroState.syncError,
            onSync = { user, pass, path ->
                viewModel.syncFromEguro(
                    context = context,
                    username = user,
                    password = pass,
                    customSchedulePath = path,
                    onSuccess = { result ->
                        showEguroDialog = false
                        queueSourceFocus = "extract"
                        activeTab = SkedTab.Queue
                        val subjects = result.classes.distinctBy { it.name.trim().lowercase() }.size
                        val meetings = result.classes.count { it.isScheduled }
                        val summary = if (subjects == 0) {
                            "Signed in to e-GURO. No subjects found."
                        } else {
                            "$subjects ${if (subjects == 1) "subject" else "subjects"} · " +
                                "$meetings scheduled ${if (meetings == 1) "meeting" else "meetings"}"
                        }
                        Toast.makeText(
                            context,
                            summary,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            },
            onDismiss = {
                viewModel.clearEguroError()
                showEguroDialog = false
            }
        )
    }

    if (introActive) {
        SkedLaunchIntro(onFinished = { introActive = false })
    }
    }
}

@Composable
private fun QuickAddActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val planner = ScheduleTheme.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = planner.paperBackground,
        border = BorderStroke(1.dp, planner.ruleStrong),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = planner.paperSheet,
                border = BorderStroke(1.dp, planner.ruleFine)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = planner.inkPrimary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = planner.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = planner.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
