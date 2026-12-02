package com.example.ui.dialogs

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.window.DialogProperties
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.data.model.ClassBlock
import com.example.data.model.ScheduleSettings
import com.example.data.prefs.AppPreferences
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.PaperOutlinedButton
import com.example.ui.theme.CourseColorSwatches
import com.example.ui.theme.ScheduleTheme
import com.example.util.ScheduleLayoutHelper
import kotlin.math.roundToInt

/**
 * One-tap details and actions sheet for compact or overlapping weekly grid blocks.
 */
@Composable
fun ClassQuickActionsDialog(
    classBlock: ClassBlock,
    overlappingClasses: List<ClassBlock>,
    onEdit: () -> Unit,
    onMove: () -> Unit,
    onMoveToPool: () -> Unit,
    onDismiss: () -> Unit
) {
    val planner = ScheduleTheme.colors
    val accentColor = remember(classBlock.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(ScheduleLayoutHelper.normalizeColorHex(classBlock.colorHex)))
        } catch (_: Exception) {
            planner.sagePrimary
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("class_quick_actions_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = planner.paperSheet),
            border = BorderStroke(1.dp, planner.ruleStrong)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 6.dp, height = 28.dp)
                            .background(accentColor, RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = classBlock.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = planner.inkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = planner.sagePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${ScheduleLayoutHelper.dayFullName(classBlock.dayOfWeek)} · ${
                            ScheduleLayoutHelper.formatTimeRange(
                                classBlock.startHour,
                                classBlock.startMinute,
                                classBlock.durationMinutes
                            )
                        } (${ScheduleLayoutHelper.formatDuration(classBlock.durationMinutes)})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = planner.inkPrimary
                    )
                }

                if (classBlock.room.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = planner.inkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = classBlock.room,
                            style = MaterialTheme.typography.bodyMedium,
                            color = planner.inkSecondary
                        )
                    }
                }

                if (classBlock.professor.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = null,
                            tint = planner.inkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = classBlock.professor,
                            style = MaterialTheme.typography.bodyMedium,
                            color = planner.inkSecondary
                        )
                    }
                }

                if (overlappingClasses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Overlaps with:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            overlappingClasses.forEach { other ->
                                Text(
                                    text = "• ${other.name} (${ScheduleLayoutHelper.formatTimeRange(other.startHour, other.startMinute, other.durationMinutes)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClayPrimaryButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_action_edit_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Class", style = MaterialTheme.typography.labelLarge)
                    }
                    PaperOutlinedButton(
                        onClick = onMove,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_action_move_button")
                    ) {
                        Icon(Icons.Filled.OpenWith, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Move / Reschedule", style = MaterialTheme.typography.labelLarge)
                    }
                    PaperOutlinedButton(
                        onClick = onMoveToPool,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_action_pool_button")
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Move to Pool", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

/**
 * Native soft-clay sign-in dialog for CCC e-GURO (https://lms.ccc.edu.ph).
 * Keeps credentials in-app without launching a web browser or WebView page.
 */
@Composable
fun EguroLoginDialog(
    initialUsername: String,
    initialSchedulePath: String,
    isSyncing: Boolean,
    errorMessage: String?,
    onSync: (username: String, password: String, schedulePath: String) -> Unit,
    onDismiss: () -> Unit
) {
    val planner = ScheduleTheme.colors
    var username by remember { mutableStateOf(initialUsername) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showAdvancedPath by remember { mutableStateOf(initialSchedulePath.isNotBlank()) }
    var schedulePath by remember { mutableStateOf(initialSchedulePath) }

    Dialog(onDismissRequest = { if (!isSyncing) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eguro_login_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = planner.paperSheet),
            border = BorderStroke(1.dp, planner.ruleStrong)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = planner.sageContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = planner.sageOnContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connect CCC e-GURO",
                            style = MaterialTheme.typography.titleLarge,
                            color = planner.inkPrimary
                        )
                        Text(
                            text = "Optional native sign-in to lms.ccc.edu.ph",
                            style = MaterialTheme.typography.bodySmall,
                            color = planner.inkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    enabled = !isSyncing,
                    label = { Text("CCC e-GURO Username") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("eguro_username_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    enabled = !isSyncing,
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("eguro_password_input")
                )

                TextButton(
                    onClick = { showAdvancedPath = !showAdvancedPath },
                    enabled = !isSyncing,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        if (showAdvancedPath) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Optional schedule page path")
                }

                AnimatedVisibility(visible = showAdvancedPath) {
                    OutlinedTextField(
                        value = schedulePath,
                        onValueChange = { schedulePath = it },
                        enabled = !isSyncing,
                        label = { Text("Schedule URL or path (auto-detect if blank)") },
                        placeholder = { Text("e.g. student/schedule.php") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("eguro_path_input")
                    )
                }

                Surface(
                    color = planner.terracottaContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, planner.terracotta.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = "Your password is used once to sign in and is not saved on disk. Note: CCC e-GURO locks accounts after 3 failed login attempts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = planner.onTerracottaContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eguro_error_banner")
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ClayPrimaryButton(
                    onClick = { onSync(username.trim(), password, schedulePath.trim()) },
                    enabled = !isSyncing && username.isNotBlank() && password.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eguro_submit_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            color = planner.inkSecondary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Signing in & detecting…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Text("Sign in & Detect Schedule", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                PaperOutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eguro_cancel_button")
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun isColorHexLight(hex: String): Boolean = try {
    val color = android.graphics.Color.parseColor(hex)
    val r = android.graphics.Color.red(color)
    val g = android.graphics.Color.green(color)
    val b = android.graphics.Color.blue(color)
    (0.299 * r + 0.587 * g + 0.114 * b) > 180
} catch (_: Exception) {
    false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassEditDialog(
    classBlock: ClassBlock?,
    settings: ScheduleSettings,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int, Int, Int, String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onSaveMultiDay: ((String, String, String, List<Int>, Int, Int, Int, String) -> Unit)? = null
) {
    val planner = ScheduleTheme.colors
    var name by remember { mutableStateOf(classBlock?.name ?: "") }
    var nameError by remember { mutableStateOf(false) }
    var professor by remember { mutableStateOf(classBlock?.professor ?: "") }
    var room by remember { mutableStateOf(classBlock?.room ?: "") }

    val allowMultiDay = classBlock == null && onSaveMultiDay != null
    val initialDay = classBlock?.dayOfWeek ?: 1
    var isQueued by remember { mutableStateOf(initialDay == 0) }
    var selectedDays by remember { mutableStateOf(setOf(if (initialDay > 0) initialDay else 1)) }

    val initialHour24 = (classBlock?.startHour ?: 9).coerceIn(0, 23)
    var isPm by remember { mutableStateOf(initialHour24 >= 12) }
    var hour12 by remember {
        mutableStateOf(
            when (val h = initialHour24 % 12) {
                0 -> 12
                else -> h
            }
        )
    }
    var minute by remember { mutableStateOf((classBlock?.startMinute ?: 0).coerceIn(0, 59)) }
    var showTimeEditor by remember { mutableStateOf(false) }

    val durationPresets = listOf(45, 60, 90, 120)
    val initialDuration = (classBlock?.durationMinutes ?: 60).coerceIn(15, 480)
    var useCustomDuration by remember { mutableStateOf(initialDuration !in durationPresets) }
    var durationText by remember { mutableStateOf(initialDuration.toString()) }

    var showRoomField by remember { mutableStateOf(room.isNotBlank()) }
    var showProfessorField by remember { mutableStateOf(professor.isNotBlank()) }

    var colorHex by remember {
        mutableStateOf(
            ScheduleLayoutHelper.normalizeColorHex(classBlock?.colorHex, CourseColorSwatches.first())
        )
    }
    var showCustomPicker by remember {
        mutableStateOf(!CourseColorSwatches.any { it.equals(colorHex, ignoreCase = true) })
    }
    var confirmDelete by remember { mutableStateOf(false) }

    val parsedDuration = durationText.toIntOrNull()
    val durationValid = parsedDuration != null && parsedDuration in 15..480
    val hour24 = when {
        hour12 == 12 && !isPm -> 0
        hour12 == 12 && isPm -> 12
        isPm -> hour12 + 12
        else -> hour12
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = planner.inkPrimary,
        unfocusedBorderColor = planner.ruleStrong,
        focusedLabelColor = planner.inkPrimary,
        unfocusedLabelColor = planner.inkSecondary,
        cursorColor = planner.inkPrimary,
        focusedTextColor = planner.inkPrimary,
        unfocusedTextColor = planner.inkPrimary,
        errorBorderColor = MaterialTheme.colorScheme.error,
        errorLabelColor = MaterialTheme.colorScheme.error,
        errorCursorColor = MaterialTheme.colorScheme.error
    )

    if (confirmDelete && onDelete != null) {
        ConfirmDangerDialog(
            title = "Delete Class",
            message = "Remove \"${classBlock?.name ?: "this class"}\" from your schedule?",
            confirmLabel = "Delete",
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = planner.paperSheet,
        dragHandle = { BottomSheetDefaults.DragHandle(color = planner.ruleStrong) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("class_edit_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                if (classBlock != null) {
                    Text(
                        text = "EDIT COURSE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = planner.inkSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                // Borderless editorial title input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (nameError) 4.dp else 14.dp)
                ) {
                    if (name.isEmpty()) {
                        Text(
                            text = "Course name...",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = planner.inkSecondary.copy(alpha = 0.6f)
                        )
                    }
                    BasicTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) nameError = false
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = planner.inkPrimary
                        ),
                        cursorBrush = SolidColor(planner.inkPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("input_subject_name")
                    )
                    HorizontalDivider(
                        thickness = 1.5.dp,
                        color = if (nameError) MaterialTheme.colorScheme.error else planner.inkPrimary,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                if (nameError) {
                    Text(
                        text = "Course name is required",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // On Timetable / In Queue segmented control
                Surface(
                    color = planner.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        listOf(false to "On Timetable", true to "In Queue").forEach { (queuedFlag, label) ->
                            val selected = isQueued == queuedFlag
                            Surface(
                                color = if (selected) planner.inkPrimary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { isQueued = queuedFlag }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) planner.paperSheet else planner.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (isQueued) {
                    Surface(
                        color = planner.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, planner.ruleFine),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = "Saved to Queue with no fixed day or time yet. Place it manually later or use Auto-Place.",
                            style = MaterialTheme.typography.bodySmall,
                            color = planner.inkSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    // Equal-width day selector row (supports multi-day when creating)
                    val limit = if (settings.showWeekends) 7 else 6
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (i in 1..limit) {
                            val selected = i in selectedDays
                            Surface(
                                color = if (selected) planner.inkPrimary else planner.paperSheet,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (selected) planner.inkPrimary else planner.ruleStrong),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedDays = if (allowMultiDay) {
                                            if (selected && selectedDays.size > 1) selectedDays - i else selectedDays + i
                                        } else {
                                            setOf(i)
                                        }
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ScheduleLayoutHelper.dayShortName(i),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (selected) planner.paperSheet else planner.inkPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Compact Tap-to-Edit Time Row
                    val startLabel = ScheduleLayoutHelper.formatTime12h(hour24, minute)
                    val endTotal = (hour24 * 60 + minute + (parsedDuration ?: 60)).coerceAtMost(23 * 60 + 59)
                    val endLabel = ScheduleLayoutHelper.formatTime12h(endTotal / 60, endTotal % 60)

                    Surface(
                        color = planner.paperSheet,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (showTimeEditor) planner.inkPrimary else planner.ruleStrong),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (showTimeEditor) 10.dp else 12.dp)
                            .clickable { showTimeEditor = !showTimeEditor }
                            .testTag("time_picker_row")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$startLabel → $endLabel",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = planner.inkPrimary
                            )
                            Text(
                                text = if (showTimeEditor) "Done" else "Tap to edit",
                                style = MaterialTheme.typography.labelMedium,
                                color = planner.inkSecondary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showTimeEditor) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = planner.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, planner.ruleStrong),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease hour", tint = planner.inkPrimary, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = hour12.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = planner.inkPrimary
                                    )
                                    IconButton(
                                        onClick = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase hour", tint = planner.inkPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Text(":", style = MaterialTheme.typography.titleMedium, color = planner.inkSecondary)

                            Surface(
                                color = planner.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, planner.ruleStrong),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { minute = (minute - 5 + 60) % 60 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease minute", tint = planner.inkPrimary, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = minute.toString().padStart(2, '0'),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = planner.inkPrimary,
                                        modifier = Modifier.clickable {
                                            minute = when {
                                                minute < 15 -> 15
                                                minute < 30 -> 30
                                                minute < 45 -> 45
                                                else -> 0
                                            }
                                        }
                                    )
                                    IconButton(
                                        onClick = { minute = (minute + 5) % 60 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase minute", tint = planner.inkPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Surface(
                                color = planner.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, planner.ruleStrong)
                            ) {
                                Row(modifier = Modifier.padding(3.dp)) {
                                    listOf(false to "AM", true to "PM").forEach { (pmFlag, label) ->
                                        val selected = isPm == pmFlag
                                        Surface(
                                            color = if (selected) planner.inkPrimary else Color.Transparent,
                                            shape = RoundedCornerShape(7.dp),
                                            modifier = Modifier.clickable { isPm = pmFlag }
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (selected) planner.paperSheet else planner.inkSecondary,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Duration Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (useCustomDuration) 8.dp else 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val labels = listOf(45 to "45m", 60 to "1h", 90 to "1.5h", 120 to "2h")
                    labels.forEach { (preset, label) ->
                        val selected = !useCustomDuration && parsedDuration == preset
                        Surface(
                            color = if (selected) planner.inkPrimary else planner.paperSheet,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) planner.inkPrimary else planner.ruleStrong),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    useCustomDuration = false
                                    durationText = preset.toString()
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) planner.paperSheet else planner.inkPrimary
                                )
                            }
                        }
                    }
                    Surface(
                        color = if (useCustomDuration) planner.inkPrimary else planner.paperSheet,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (useCustomDuration) planner.inkPrimary else planner.ruleStrong),
                        modifier = Modifier
                            .weight(0.75f)
                            .clickable { useCustomDuration = !useCustomDuration }
                            .testTag("duration_custom_chip")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (useCustomDuration) planner.paperSheet else planner.inkPrimary
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = useCustomDuration) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { v -> durationText = v.filter { it.isDigit() }.take(3) },
                        label = { Text("Custom minutes (15–480)") },
                        isError = !durationValid,
                        supportingText = if (!durationValid) ({ Text("Enter between 15 and 480 minutes") }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("input_custom_duration")
                    )
                }

                // Inline Optional + Room / + Instructor chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (showRoomField || showProfessorField) 10.dp else 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (showRoomField) planner.inkPrimary else planner.surfaceVariant,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, if (showRoomField) planner.inkPrimary else planner.ruleStrong),
                        modifier = Modifier
                            .clickable { showRoomField = !showRoomField }
                            .testTag("chip_add_room")
                    ) {
                        Text(
                            text = if (room.isNotBlank() && !showRoomField) "Room: $room" else "+ Room",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (showRoomField) planner.paperSheet else planner.inkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Surface(
                        color = if (showProfessorField) planner.inkPrimary else planner.surfaceVariant,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, if (showProfessorField) planner.inkPrimary else planner.ruleStrong),
                        modifier = Modifier
                            .clickable { showProfessorField = !showProfessorField }
                            .testTag("chip_add_professor")
                    ) {
                        Text(
                            text = if (professor.isNotBlank() && !showProfessorField) professor else "+ Instructor",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (showProfessorField) planner.paperSheet else planner.inkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showRoomField) {
                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it },
                        label = { Text("Room / Location") },
                        placeholder = { Text("e.g. Room 302") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("input_room")
                    )
                }

                AnimatedVisibility(visible = showProfessorField) {
                    OutlinedTextField(
                        value = professor,
                        onValueChange = { professor = it },
                        label = { Text("Instructor") },
                        placeholder = { Text("e.g. Dr. Santos") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("input_professor")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Color Marker", style = MaterialTheme.typography.labelLarge)
                    TextButton(
                        onClick = { showCustomPicker = !showCustomPicker },
                        modifier = Modifier.testTag("toggle_custom_color_button")
                    ) {
                        Icon(
                            imageVector = if (showCustomPicker) Icons.Filled.ExpandLess else Icons.Filled.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showCustomPicker) "Hide Custom" else "Custom")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 14.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CourseColorSwatches.forEach { swatch ->
                        val isSelected = colorHex.equals(swatch, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(android.graphics.Color.parseColor(swatch)), CircleShape)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent
                                    ),
                                    CircleShape
                                )
                                .clickable { colorHex = swatch },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (isColorHexLight(swatch)) Color.Black else Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    val isCustomActive = !CourseColorSwatches.any { it.equals(colorHex, ignoreCase = true) }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(Color(0xFF2E5A4F), Color(0xFFB85D3B), Color(0xFF38598B))),
                                shape = CircleShape
                            )
                            .border(
                                BorderStroke(if (isCustomActive) 2.5.dp else 1.dp, MaterialTheme.colorScheme.outline),
                                CircleShape
                            )
                            .clickable { showCustomPicker = true }
                            .testTag("custom_color_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isCustomActive) Icons.Filled.Check else Icons.Filled.Palette,
                            contentDescription = "Custom color",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showCustomPicker) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("custom_color_picker_panel"),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val currentHsv = remember(colorHex) {
                                FloatArray(3).also { hsv ->
                                    try {
                                        android.graphics.Color.colorToHSV(android.graphics.Color.parseColor(colorHex), hsv)
                                    } catch (_: Exception) {
                                        hsv[0] = 150f; hsv[1] = 0.5f; hsv[2] = 0.4f
                                    }
                                }
                            }
                            val updateHsv = { h: Float, s: Float, v: Float ->
                                val c = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
                                colorHex = String.format("#%06X", 0xFFFFFF and c)
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Hue", style = MaterialTheme.typography.labelMedium)
                                Text("${currentHsv[0].roundToInt()}°", style = MaterialTheme.typography.labelMedium)
                            }
                            Slider(
                                value = currentHsv[0],
                                onValueChange = { updateHsv(it, currentHsv[1], currentHsv[2]) },
                                valueRange = 0f..360f,
                                modifier = Modifier.testTag("hue_slider")
                            )

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Saturation", style = MaterialTheme.typography.labelMedium)
                                Text("${(currentHsv[1] * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                            }
                            Slider(
                                value = currentHsv[1],
                                onValueChange = { updateHsv(currentHsv[0], it, currentHsv[2]) },
                                valueRange = 0f..1f,
                                modifier = Modifier.testTag("saturation_slider")
                            )

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Brightness", style = MaterialTheme.typography.labelMedium)
                                Text("${(currentHsv[2] * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                            }
                            Slider(
                                value = currentHsv[2],
                                onValueChange = { updateHsv(currentHsv[0], currentHsv[1], it) },
                                valueRange = 0f..1f,
                                modifier = Modifier.testTag("value_slider")
                            )

                            var hexInput by remember(colorHex) { mutableStateOf(colorHex) }
                            OutlinedTextField(
                                value = hexInput,
                                onValueChange = { input ->
                                    hexInput = input
                                    val candidate = if (input.startsWith("#")) input else "#$input"
                                    if (candidate.length == 7) {
                                        runCatching { android.graphics.Color.parseColor(candidate) }
                                            .onSuccess { colorHex = candidate.uppercase() }
                                    }
                                },
                                label = { Text("Hex Code") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hex_code_input")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = planner.ruleFine)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                val dayCount = if (isQueued) 1 else selectedDays.size
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = planner.inkSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ClayPrimaryButton(
                        onClick = {
                            if (name.isBlank()) {
                                nameError = true
                                return@ClayPrimaryButton
                            }
                            val d = (parsedDuration ?: 60).coerceIn(15, 480)
                            if (allowMultiDay && !isQueued) {
                                onSaveMultiDay?.invoke(
                                    name.trim(),
                                    professor.trim(),
                                    room.trim(),
                                    selectedDays.sorted(),
                                    hour24,
                                    minute,
                                    d,
                                    colorHex
                                )
                            } else {
                                val targetDay = if (isQueued) 0 else (selectedDays.firstOrNull() ?: 1)
                                onSave(name.trim(), professor.trim(), room.trim(), targetDay, hour24, minute, d, colorHex)
                            }
                        },
                        enabled = durationValid,
                        modifier = Modifier.testTag("save_class_button")
                    ) {
                        Text(
                            when {
                                classBlock != null -> "Save"
                                dayCount > 1 -> "Add $dayCount Slots"
                                else -> "Add Course"
                            }
                        )
                    }
                }
            }
        }
    }
}

private enum class SettingsSection(val title: String, val summary: String) {
    Timetable("Timetable", "Term, teaching hours and days"),
    Appearance("Appearance", "Light, dark or system"),
    Import("Import", "Gemini extraction key"),
    Updates("Updates", "Version and update preferences"),
    Data("Schedule data", "Restore sample or clear classes")
}

@Composable
fun SettingsDialog(
    context: Context,
    settings: ScheduleSettings,
    themeMode: String,
    isCheckingUpdates: Boolean,
    updateStatusSummary: String?,
    onThemeModeChange: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Boolean) -> Unit,
    onResetDemo: () -> Unit,
    onClearAll: () -> Unit,
    openImport: Boolean = false,
    onOpenWhatsNew: () -> Unit = {}
) {
    var schoolName by rememberSaveable { mutableStateOf(settings.schoolName) }
    var termName by rememberSaveable { mutableStateOf(settings.termName) }
    var startHour by rememberSaveable { mutableStateOf(settings.startHour) }
    var endHour by rememberSaveable { mutableStateOf(settings.endHour) }
    var showWeekends by rememberSaveable { mutableStateOf(settings.showWeekends) }

    // API key & Updater configuration
    val initialGeminiKey = remember(context) { AppPreferences.getCustomGeminiApiKey(context) }
    var geminiKey by remember { mutableStateOf(initialGeminiKey) }
    var showGeminiKey by remember { mutableStateOf(false) }

    var autoCheckUpdates by remember { mutableStateOf(AppPreferences.isAutoCheckUpdatesEnabled(context)) }
    var showUpdateSourceConfig by remember { mutableStateOf(false) }
    val initialRepoOwner = remember(context) { AppPreferences.getUpdateOwner(context) }
    var repoOwner by rememberSaveable { mutableStateOf(initialRepoOwner) }
    val initialRepoName = remember(context) { AppPreferences.getUpdateRepo(context) }
    var repoName by rememberSaveable { mutableStateOf(initialRepoName) }
    val initialRepoToken = remember(context) { AppPreferences.getUpdateToken(context) }
    var repoToken by remember { mutableStateOf(initialRepoToken) }
    var showRepoToken by remember { mutableStateOf(false) }

    var pendingConfirmAction by remember { mutableStateOf<String?>(null) } // "reset" or "clear"

    if (pendingConfirmAction != null) {
        val isReset = pendingConfirmAction == "reset"
        ConfirmDangerDialog(
            title = if (isReset) "Reset to Sample Schedule?" else "Clear All Schedule Data?",
            message = if (isReset) {
                "Your current classes and settings will be replaced with the sample timetable."
            } else {
                "All scheduled and unscheduled classes will be permanently removed."
            },
            confirmLabel = if (isReset) "Reset" else "Clear All",
            onConfirm = {
                pendingConfirmAction = null
                if (isReset) onResetDemo() else onClearAll()
            },
            onDismiss = { pendingConfirmAction = null }
        )
    }

    var selected by rememberSaveable { mutableStateOf(if (openImport) SettingsSection.Import else null) }
    val planner = ScheduleTheme.colors

    var wideLayout by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = { if (!wideLayout && selected != null) selected = null else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalContentColor provides planner.inkPrimary) {
            BoxWithConstraints(
                Modifier.fillMaxSize().background(planner.paperSheet).safeDrawingPadding().testTag("settings_dialog"),
                contentAlignment = Alignment.TopCenter
            ) {
                val wide = maxWidth >= 680.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
                val section = selected ?: SettingsSection.Timetable.takeIf { wide }
                val returnToIndex = section != null && !wide
                SideEffect { wideLayout = wide }
                Column(Modifier.widthIn(max = 960.dp).fillMaxSize().padding(horizontal = 20.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (returnToIndex) {
                            IconButton(onClick = { selected = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Settings index", tint = planner.inkPrimary)
                            }
                        }
                        Text(
                            if (returnToIndex) section!!.title else "Settings",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif),
                            color = planner.inkPrimary
                        )
                        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close settings", tint = planner.inkPrimary) }
                    }
                    HorizontalDivider(color = planner.ruleStrong)
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        if (wide || section == null) {
                            Column(
                                (if (wide) Modifier.width(220.dp) else Modifier.fillMaxWidth())
                                    .verticalScroll(rememberScrollState())
                            ) {
                                SettingsSection.entries.forEach { item ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable { selected = item }
                                            .background(if (wide && section == item) planner.sageContainer else Color.Transparent)
                                            .padding(horizontal = 8.dp, vertical = 15.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                                            Text(item.summary, style = MaterialTheme.typography.bodySmall, color = planner.inkSecondary)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = planner.inkSecondary)
                                    }
                                    HorizontalDivider(color = planner.ruleFine)
                                }
                            }
                        }
                        if (section != null) key(section) {
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp)) {
                                if (wide) Text(section.title, Modifier.padding(bottom = 16.dp),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Serif))
                                when (section) {
                                    SettingsSection.Timetable -> {
                                        Text(
                                            text = "TERM DETAILS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                        OutlinedTextField(
                                            value = schoolName,
                                            onValueChange = { schoolName = it },
                                            label = { Text("School / Program Name") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp)
                                                .testTag("settings_school_name")
                                        )
                                        OutlinedTextField(
                                            value = termName,
                                            onValueChange = { termName = it },
                                            label = { Text("Semester / Term") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp)
                                                .testTag("settings_term_details")
                                        )

                                        Text(
                                            text = "VISIBLE HOURS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            HourStepperBox(
                                                label = "Start",
                                                hour = startHour,
                                                onDecrement = { if (startHour > 0) startHour -= 1 },
                                                onIncrement = { if (startHour < endHour - 1) startHour += 1 },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            HourStepperBox(
                                                label = "End",
                                                hour = endHour,
                                                onDecrement = { if (endHour > startHour + 1) endHour -= 1 },
                                                onIncrement = { if (endHour < 23) endHour += 1 },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Include Sunday (Mon–Sun)", style = MaterialTheme.typography.bodyMedium)
                                            Switch(
                                                checked = showWeekends,
                                                onCheckedChange = { showWeekends = it },
                                                modifier = Modifier.testTag("settings_weekend_switch")
                                            )
                                        }

                                    }
                                    SettingsSection.Appearance -> {
                                        Text(
                                            text = "THEME",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .padding(3.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf(
                                                Triple("light", Icons.Filled.LightMode, "Light"),
                                                Triple("dark", Icons.Filled.DarkMode, "Dark"),
                                                Triple("system", Icons.Filled.Contrast, "System")
                                            ).forEach { (mode, icon, label) ->
                                                val selected = themeMode == mode
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { onThemeModeChange(mode) },
                                                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(vertical = 8.dp)
                                                    ) {
                                                        Icon(
                                                            icon,
                                                            contentDescription = null,
                                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(label, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    SettingsSection.Import -> {
                                        Text(
                                            text = "GEMINI EXTRACTION KEY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                                        )
                                        OutlinedTextField(
                                            value = geminiKey,
                                            onValueChange = { geminiKey = it },
                                            label = { Text("Gemini API Key (Optional override)") },
                                            singleLine = true,
                                            visualTransformation = if (showGeminiKey) VisualTransformation.None else PasswordVisualTransformation(),
                                            trailingIcon = {
                                                IconButton(onClick = { showGeminiKey = !showGeminiKey }) {
                                                    Icon(
                                                        if (showGeminiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                        contentDescription = "Toggle key visibility"
                                                    )
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 12.dp)
                                        )

                                    }
                                    SettingsSection.Updates -> {
                                        Text(
                                            text = "APP UPDATES",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "Version ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                                            style = MaterialTheme.typography.titleSmall
                                                        )
                                                        Text(
                                                            text = updateStatusSummary ?: "Source: $repoOwner/$repoName",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Button(
                                                        onClick = {
                                                            AppPreferences.setUpdateRepository(context, repoOwner, repoName)
                                                            AppPreferences.setUpdateToken(context, repoToken)
                                                            onCheckForUpdates()
                                                        },
                                                        enabled = !isCheckingUpdates,
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                        modifier = Modifier.testTag("check_updates_button")
                                                    ) {
                                                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(if (isCheckingUpdates) "Checking…" else "Check")
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(8.dp))
                                                var skippedVersion by remember {
                                                    mutableStateOf(AppPreferences.getSkippedVersion(context))
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    PaperOutlinedButton(
                                                        onClick = onOpenWhatsNew,
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                        modifier = Modifier.testTag("settings_whats_new_button")
                                                    ) {
                                                        Text("What's New", style = MaterialTheme.typography.labelLarge)
                                                    }
                                                    if (!skippedVersion.isNullOrBlank()) {
                                                        PaperOutlinedButton(
                                                            onClick = {
                                                                AppPreferences.setSkippedVersion(context, null)
                                                                skippedVersion = null
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                            modifier = Modifier.testTag("reset_skipped_version_button")
                                                        ) {
                                                            Text("Reset skipped (v$skippedVersion)", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Auto-check on launch", style = MaterialTheme.typography.bodySmall)
                                                    Switch(
                                                        checked = autoCheckUpdates,
                                                        onCheckedChange = {
                                                            autoCheckUpdates = it
                                                            AppPreferences.setAutoCheckUpdatesEnabled(context, it)
                                                        }
                                                    )
                                                }

                                                TextButton(
                                                    onClick = { showUpdateSourceConfig = !showUpdateSourceConfig },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Icon(
                                                        if (showUpdateSourceConfig) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Release Repository & Token")
                                                }

                                                AnimatedVisibility(visible = showUpdateSourceConfig) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedTextField(
                                                            value = repoOwner,
                                                            onValueChange = { repoOwner = it },
                                                            label = { Text("GitHub Owner") },
                                                            singleLine = true,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                        OutlinedTextField(
                                                            value = repoName,
                                                            onValueChange = { repoName = it },
                                                            label = { Text("GitHub Repository") },
                                                            singleLine = true,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                        OutlinedTextField(
                                                            value = repoToken,
                                                            onValueChange = { repoToken = it },
                                                            label = { Text("GitHub Token (only needed for private repos)") },
                                                            singleLine = true,
                                                            visualTransformation = if (showRepoToken) VisualTransformation.None else PasswordVisualTransformation(),
                                                            trailingIcon = {
                                                                IconButton(onClick = { showRepoToken = !showRepoToken }) {
                                                                    Icon(
                                                                        if (showRepoToken) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                                        contentDescription = "Toggle token"
                                                                    )
                                                                }
                                                            },
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                    }
                                    SettingsSection.Data -> {
                                        Text(
                                            text = "DATA MAINTENANCE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { pendingConfirmAction = "reset" },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Load Sample Schedule")
                                            }
                                            OutlinedButton(
                                                onClick = { pendingConfirmAction = "clear" },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Clear All Data")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val hasDraft = schoolName != settings.schoolName || termName != settings.termName ||
                        startHour != settings.startHour || endHour != settings.endHour || showWeekends != settings.showWeekends ||
                        geminiKey != initialGeminiKey || repoOwner != initialRepoOwner ||
                        repoName != initialRepoName || repoToken != initialRepoToken
                    if (hasDraft) {
                        HorizontalDivider(color = planner.ruleStrong)
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.End) {
                            ClayPrimaryButton(
                                onClick = {
                                    AppPreferences.setCustomGeminiApiKey(context, geminiKey)
                                    AppPreferences.setUpdateRepository(context, repoOwner, repoName)
                                    AppPreferences.setUpdateToken(context, repoToken)
                                    onSave(schoolName, termName, startHour, endHour, showWeekends)
                                },
                                modifier = Modifier.testTag("settings_save_button")
                            ) { Text("Save settings") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourStepperBox(
    label: String,
    hour: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.background(ScheduleTheme.colors.clayInsetTrack, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(16.dp))
            }
            Text(
                ScheduleLayoutHelper.formatHourShort(hour),
                style = MaterialTheme.typography.labelLarge
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Filled.Add, contentDescription = "Increase $label", modifier = Modifier.size(16.dp))
            }
        }
    }
}
