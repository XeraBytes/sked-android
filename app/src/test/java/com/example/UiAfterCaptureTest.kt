package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.example.ui.dialogs.ClassEditDialog
import com.example.ui.dialogs.SettingsDialog
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.ScheduleDatabase
import com.example.data.model.ClassBlock
import com.example.data.model.ScheduleSettings
import com.example.data.prefs.AppPreferences
import com.example.ui.components.SkedLaunchIntro
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.WhatsNewDialog
import com.example.ui.screens.ClassPoolView
import com.example.ui.screens.MainScheduleContainer
import com.example.ui.screens.ScreenshotReferenceView
import com.example.ui.theme.ScheduleMakerTheme
import com.example.ui.viewmodel.ScheduleViewModel
import com.example.updater.ReleaseAsset
import com.example.updater.ReleaseInfo
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.cancel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi", sdk = [36])
class UiAfterCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSettings = ScheduleSettings(
        schoolName = "College of Engineering",
        termName = "First Semester 2026–2027",
        startHour = 8,
        endHour = 18,
        showWeekends = false
    )

    private val sampleClasses = listOf(
        ClassBlock(
            id = 1,
            name = "Introduction to Distributed Systems & Consensus Algorithms",
            professor = "Dr. K. Watanabe",
            room = "Systems Lab 204",
            dayOfWeek = 1,
            startHour = 9,
            startMinute = 0,
            durationMinutes = 90,
            colorHex = "#3B5B8C"
        ),
        ClassBlock(
            id = 2,
            name = "Organic Chemistry II Lab",
            professor = "Dr. M. Navarro",
            room = "Sci 108",
            dayOfWeek = 1,
            startHour = 9,
            startMinute = 30,
            durationMinutes = 60,
            colorHex = "#3F6E52"
        ),
        ClassBlock(
            id = 5,
            name = "Digital Logic Lab",
            professor = "Engr. L. Santos",
            room = "ECE Lab B",
            dayOfWeek = 1,
            startHour = 13,
            startMinute = 0,
            durationMinutes = 90,
            colorHex = "#A64B38"
        ),
        ClassBlock(
            id = 3,
            name = "Linear Algebra",
            professor = "Prof. R. Mendoza",
            room = "North 204",
            dayOfWeek = 3,
            startHour = 11,
            startMinute = 0,
            durationMinutes = 60,
            colorHex = "#9E7124"
        ),
        ClassBlock(
            id = 4,
            name = "Compiler Construction",
            professor = "Dr. D. Ocampo",
            room = "CS Room 405",
            dayOfWeek = 0,
            startHour = 9,
            startMinute = 0,
            durationMinutes = 90,
            colorHex = "#6B4673"
        )
    )

    @Test
    fun captureAfter_schedule_grid_light() {
        showLightGrid(enableTapToPeek = true)
        composeTestRule.onNodeWithContentDescription("Monday").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Friday").assertIsDisplayed()
        composeTestRule.onNodeWithTag("class_card_3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("week_live_time_line").assertIsDisplayed()
        composeTestRule.onNodeWithTag("class_card_1").performClick()
        composeTestRule.onNodeWithTag("week_peek_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("peek_edit_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("peek_queue_button").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/schedule_grid_light.png")
    }

    @Test
    @Config(qualifiers = "w1000dp-h720dp-mdpi")
    fun captureAfter_grid_tablet() {
        showLightGrid(includeSaturday = true, enableTapToPeek = true)
        composeTestRule.onNodeWithContentDescription("Monday").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Saturday").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Next days").assertDoesNotExist()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/grid_tablet.png")
    }

    @Test
    fun large_text_can_place_a_pool_course_on_sunday() {
        var placedDay: Int? = null
        val course = sampleClasses.last()
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ScheduleMakerTheme {
                    MainScheduleContainer(
                        classes = sampleClasses,
                        settings = sampleSettings.copy(showWeekends = true),
                        activePlacementBlock = course,
                        gridStyle = "classic",
                        viewMode = "grid",
                        onViewModeChange = {},
                        onClassClick = {},
                        onStartPlacement = {},
                        onCancelPlacement = {},
                        onPlaceBlock = { _, day, _ -> placedDay = day },
                        onUnscheduleBlock = {},
                        onAddClassClick = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("grid_slot_7_8").assertIsDisplayed().performClick()
        composeTestRule.runOnIdle { org.junit.Assert.assertEquals(7, placedDay) }
    }

    private fun showSettings() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        composeTestRule.setContent {
            ScheduleMakerTheme {
                SettingsDialog(context, sampleSettings, "system", false, null, {}, {}, {}, { _, _, _, _, _ -> }, {}, {})
            }
        }
    }

    @Test
    fun captureAfter_settings_phone() {
        showSettings()
        composeTestRule.onNodeWithTag("settings_dialog").captureRoboImage("src/test/screenshots/after/settings_phone.png")
        composeTestRule.onNodeWithText("Timetable").performClick()
        composeTestRule.onNodeWithTag("settings_school_name").performTextReplacement("Evening program")
        composeTestRule.onNodeWithContentDescription("Settings index").performClick()
        composeTestRule.onNodeWithTag("settings_save_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Timetable").performClick()
        composeTestRule.onNodeWithTag("settings_school_name").assertTextContains("Evening program")
        composeTestRule.onNodeWithContentDescription("Settings index").performClick()
        composeTestRule.onNodeWithText("Updates").performClick()
        composeTestRule.onNodeWithTag("check_updates_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_whats_new_button").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1000dp-h720dp-mdpi")
    fun captureAfter_settings_tablet() {
        showSettings()
        composeTestRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_school_name").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_dialog").captureRoboImage("src/test/screenshots/after/settings_tablet.png")
    }

    private fun showLightGrid(
        includeSaturday: Boolean = false,
        enableTapToPeek: Boolean = false
    ) {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                MainScheduleContainer(
                    classes = sampleClasses,
                    settings = sampleSettings,
                    activePlacementBlock = null,
                    gridStyle = "classic",
                    viewMode = "grid",
                    onViewModeChange = {},
                    onClassClick = {},
                    onStartPlacement = {},
                    onCancelPlacement = {},
                    onPlaceBlock = { _, _, _ -> },
                    onUnscheduleBlock = {},
                    onAddClassClick = {},
                    includeSaturday = includeSaturday,
                    enableTapToPeek = enableTapToPeek,
                    currentTimeMinutesOverride = 9 * 60 + 15,
                    todayDayOverride = 1
                )
            }
        }
    }

    @Test
    fun captureAfter_schedule_grid_dark() {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = true) {
                MainScheduleContainer(
                    classes = sampleClasses,
                    settings = sampleSettings,
                    activePlacementBlock = null,
                    gridStyle = "classic",
                    viewMode = "grid",
                    onViewModeChange = {},
                    onClassClick = {},
                    onStartPlacement = {},
                    onCancelPlacement = {},
                    onPlaceBlock = { _, _, _ -> },
                    onUnscheduleBlock = {},
                    onAddClassClick = {},
                    enableTapToPeek = true,
                    currentTimeMinutesOverride = 9 * 60 + 15,
                    todayDayOverride = 1
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/schedule_grid_dark.png")
    }

    @Test
    fun captureAfter_schedule_timeline_light() {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                MainScheduleContainer(
                    classes = sampleClasses,
                    settings = sampleSettings,
                    activePlacementBlock = null,
                    gridStyle = "classic",
                    viewMode = "timeline",
                    onViewModeChange = {},
                    onClassClick = {},
                    onStartPlacement = {},
                    onCancelPlacement = {},
                    onPlaceBlock = { _, _, _ -> },
                    onUnscheduleBlock = {},
                    onAddClassClick = {},
                    currentTimeMinutesOverride = 9 * 60 + 15,
                    todayDayOverride = 1
                )
            }
        }
        composeTestRule.onNodeWithTag("today_status_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_time_rule").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlap_tag_1", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Overlaps 09:30").assertIsDisplayed()
        composeTestRule.onNodeWithText("2h 30m free").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/schedule_timeline_light.png")
    }

    @Test
    fun captureAfter_schedule_timeline_dark() {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = true) {
                MainScheduleContainer(
                    classes = sampleClasses,
                    settings = sampleSettings,
                    activePlacementBlock = null,
                    gridStyle = "classic",
                    viewMode = "timeline",
                    onViewModeChange = {},
                    onClassClick = {},
                    onStartPlacement = {},
                    onCancelPlacement = {},
                    onPlaceBlock = { _, _, _ -> },
                    onUnscheduleBlock = {},
                    onAddClassClick = {},
                    currentTimeMinutesOverride = 9 * 60 + 15,
                    todayDayOverride = 1
                )
            }
        }
        composeTestRule.onNodeWithTag("today_status_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_time_rule").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlap_tag_1", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Overlaps 09:30").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/schedule_timeline_dark.png")
    }

    @Test
    fun captureAfter_schedule_timeline_200pct_font() {
        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 2.0f)) {
                ScheduleMakerTheme(darkTheme = false) {
                    MainScheduleContainer(
                        classes = sampleClasses,
                        settings = sampleSettings,
                        activePlacementBlock = null,
                        gridStyle = "classic",
                        viewMode = "timeline",
                        onViewModeChange = {},
                        onClassClick = {},
                        onStartPlacement = {},
                        onCancelPlacement = {},
                        onPlaceBlock = { _, _, _ -> },
                        onUnscheduleBlock = {},
                        onAddClassClick = {}
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/schedule_timeline_font200.png")
    }

    @Test
    fun captureAfter_pool_light() {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                ClassPoolView(
                    classes = sampleClasses,
                    onClassClick = {},
                    onScheduleClick = {},
                    onDeleteClick = {}
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/pool_light.png")
    }

    @Test
    fun captureAfter_import_light() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ScheduleViewModel(app)
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                ScreenshotReferenceView(
                    settings = sampleSettings,
                    viewModel = vm,
                    onImportClick = {},
                    onClearClick = {},
                    onOpenSettingsClick = {},
                    onAiImportCompleted = {},
                    resolveFileName = { "timetable.pdf" }
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/import_light.png")
    }

    @Test
    fun captureAfter_updater_light() {
        val rel = ReleaseInfo(
            tagName = "v1.2.0",
            name = "1.2.0",
            body = "Soft clay controls, paper timetable, and improved overlap scanning.",
            publishedAt = "2026-11-26T00:00:00Z",
            htmlUrl = "https://github.com/example/repo/releases/tag/v1.2.0",
            isPrerelease = false,
            asset = ReleaseAsset(
                name = "app-release.apk",
                browserDownloadUrl = "https://example.com/app.apk",
                apiUrl = "",
                sizeBytes = 12_582_912L
            )
        )
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                UpdateAvailableDialog(
                    release = rel,
                    latestVersion = "1.2.0",
                    needsInstallPermission = false,
                    onInstallClick = {},
                    onGrantPermissionClick = {},
                    onSkipVersion = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/updater_light.png")
    }

    @Test
    fun captureAfter_whats_new_light() {
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                WhatsNewDialog(
                    versionName = "1.1.0",
                    notes = listOf(
                        "Home tab with Next Class spotlight and quick shortcuts",
                        "Animated Sked folio launch intro",
                        "CCC e-GURO parser & editorial Settings updates"
                    ),
                    onDontShowAgain = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("whats_new_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("whats_new_dont_show_again_button").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/whats_new_light.png")
    }

    @Test
    fun captureAfter_intro_light() {
        var dismissed = false
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                SkedLaunchIntro(onFinished = { dismissed = true })
            }
        }
        composeTestRule.mainClock.advanceTimeBy(750)
        composeTestRule.onNodeWithTag("sked_launch_intro").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sked").assertIsDisplayed()
        composeTestRule.onNodeWithText("ACADEMIC TIMETABLE STUDIO").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/intro_light.png")
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.onNodeWithTag("sked_launch_intro").performClick()
        composeTestRule.runOnIdle { assertTrue(dismissed) }
    }

    @Test
    fun floatingDock_switchesTodayWeekQueue_andOpensQuickAddSheet() {
        ScheduleDatabase.resetForTest()
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppPreferences.setPreferredScheduleTab(app, "today")
        val vm = ScheduleViewModel(app)
        try {
            composeTestRule.setContent {
                ScheduleMakerTheme(darkTheme = false) {
                    ScheduleApp(showLaunchIntro = false, showWhatsNewIfUpdated = false, viewModel = vm)
                }
            }
            composeTestRule.onNodeWithTag("daily_timeline_view").assertIsDisplayed()
            composeTestRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()
            composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/dock_today_light.png")

            // Switch to Week -> remembers preference & shows Mon-Fri / Mon-Sat toggle
            composeTestRule.onNodeWithTag("nav_tab_week").performClick()
            composeTestRule.onNodeWithTag("weekly_grid_view").assertIsDisplayed()
            composeTestRule.onNodeWithTag("week_days_toggle").assertIsDisplayed().performClick()
            composeTestRule.onNodeWithContentDescription("Saturday").assertIsDisplayed()
            assertTrue(AppPreferences.getPreferredScheduleTab(app) == "week")

            // Switch to Queue -> shows Unscheduled Queue + Sources
            composeTestRule.onNodeWithTag("nav_tab_pool").performClick()
            composeTestRule.onNodeWithTag("class_pool_view").assertIsDisplayed()
            composeTestRule.onNodeWithTag("queue_sources_section").assertIsDisplayed()
            composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/queue_sync_light.png")

            // Open circular "+" Quick Add sheet
            composeTestRule.onNodeWithTag("quick_add_fab").performClick()
            composeTestRule.onNodeWithTag("quick_add_sheet").assertIsDisplayed()
            composeTestRule.onNodeWithTag("quick_add_new_class").assertIsDisplayed()
            composeTestRule.onNodeWithTag("quick_add_eguro").assertIsDisplayed()
            composeTestRule.onNodeWithTag("quick_add_scan_paste").assertIsDisplayed()
            composeTestRule.onNodeWithTag("quick_add_reference_img").assertIsDisplayed()
        } finally {
            vm.viewModelScope.cancel()
            ScheduleDatabase.resetForTest()
        }
    }

    @Test
    fun captureAfter_add_course_light() {
        var savedName = ""
        var savedDay = -1
        composeTestRule.setContent {
            ScheduleMakerTheme(darkTheme = false) {
                ClassEditDialog(
                    classBlock = null,
                    settings = sampleSettings,
                    onDismiss = {},
                    onSave = { name, _, _, day, _, _, _, _ ->
                        savedName = name
                        savedDay = day
                    }
                )
            }
        }
        composeTestRule.onNodeWithTag("class_edit_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("input_subject_name").performTextReplacement("Calculus II")
        composeTestRule.onNodeWithText("Assign Time").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save to Queue").assertIsDisplayed()
        composeTestRule.onNodeWithText("9:00 AM – 10:00 AM").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/after/add_course_light.png")

        composeTestRule.onNodeWithTag("save_class_button").performClick()
        composeTestRule.runOnIdle {
            assertTrue(savedName == "Calculus II")
            assertTrue(savedDay == 1)
        }
    }
}
