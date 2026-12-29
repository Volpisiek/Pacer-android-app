package com.pacer.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pacer.app.data.local.model.DailyActivitySummary
import com.pacer.app.data.update.AppUpdateInfo
import com.pacer.app.ui.PacerRoot
import com.pacer.app.ui.theme.PacerTheme
import com.pacer.app.widget.PacerWidgetUpdater
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as PacerApplication).container
        val preferencesRepository = container.preferencesRepository
        val taskRepository = container.taskRepository
        val sessionRepository = container.sessionRepository
        val timerController = container.timerController
        val completionFeedback = container.completionFeedback
        val updateChecker = container.updateChecker

        setContent {
            val scope = rememberCoroutineScope()
            val todayEpochDay = remember { LocalDate.now().toEpochDay() }
            val rangeStartEpochDay = remember(todayEpochDay) { todayEpochDay - 83L }
            val installedVersion = remember {
                updateChecker.getInstalledVersion(applicationContext)
            }
            val availablePhonkClips = remember {
                completionFeedback.countAvailablePhonkRawClips()
            }
            var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
            var isUpdateDismissed by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                availableUpdate = updateChecker.checkForUpdate(installedVersion.versionCode)
            }

            val preferences by preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = null)
            val timerState by timerController.state.collectAsStateWithLifecycle()
            val tasks by taskRepository.observeAllTasks()
                .collectAsStateWithLifecycle(initialValue = emptyList())
            val todaySummary by sessionRepository.observeTodaySummary(todayEpochDay)
                .collectAsStateWithLifecycle(
                    initialValue = DailyActivitySummary(todayEpochDay, 0, 0)
                )
            val activityRange by sessionRepository.observeActivityRange(rangeStartEpochDay, todayEpochDay)
                .collectAsStateWithLifecycle(initialValue = emptyList())
            val recentSessions by sessionRepository.observeRecentSessions(limit = 10)
                .collectAsStateWithLifecycle(initialValue = emptyList())

            val currentPreferences = preferences ?: return@setContent

            PacerTheme(theme = currentPreferences.selectedTheme) {
                PacerRoot(
                    preferences = currentPreferences,
                    timerState = timerState,
                    tasks = tasks,
                    todaySummary = todaySummary,
                    activityRange = activityRange,
                    recentSessions = recentSessions,
                    onSelectTheme = { theme ->
                        scope.launch {
                            preferencesRepository.setTheme(theme)
                            PacerWidgetUpdater.refreshAll(applicationContext)
                        }
                    },
                    onCompleteOnboarding = {
                        scope.launch { preferencesRepository.setOnboardingCompleted(true) }
                    },
                    onStartOrResumeTimer = timerController::startOrResume,
                    onPauseTimer = timerController::pause,
                    onResetTimer = timerController::reset,
                    onSwitchPhase = timerController::switchPhase,
                    onSelectPreset = timerController::selectPreset,
                    onAddTask = { title, dueDateEpochDay ->
                        scope.launch(Dispatchers.IO) {
                            taskRepository.addTask(title = title, dueDateEpochDay = dueDateEpochDay)
                            PacerWidgetUpdater.refreshAll(applicationContext)
                        }
                    },
                    onToggleTask = { taskId, completed ->
                        scope.launch(Dispatchers.IO) {
                            taskRepository.setTaskCompleted(taskId = taskId, completed = completed)
                            PacerWidgetUpdater.refreshAll(applicationContext)
                        }
                    },
                    onDeleteTask = { taskId ->
                        scope.launch(Dispatchers.IO) {
                            taskRepository.deleteTask(taskId = taskId)
                            PacerWidgetUpdater.refreshAll(applicationContext)
                        }
                    },
                    onSetAutoStartNextPhase = { enabled ->
                        scope.launch { preferencesRepository.setAutoStartNextPhase(enabled) }
                    },
                    onSetQuoteAuthorFilter = { filter ->
                        scope.launch { preferencesRepository.setQuoteAuthorFilter(filter) }
                    },
                    onSetCompletionSoundMode = { mode ->
                        completionFeedback.stopPlayback()
                        scope.launch { preferencesRepository.setCompletionSoundMode(mode) }
                    },
                    onSetVibrationEnabled = { enabled ->
                        scope.launch { preferencesRepository.setVibrationEnabled(enabled) }
                    },
                    onTestFeedback = {
                        completionFeedback.playCompletionFeedback(
                            mode = currentPreferences.completionSoundMode,
                            vibrationEnabled = currentPreferences.vibrationEnabled
                        )
                    },
                    onStopFeedback = {
                        completionFeedback.stopPlayback()
                    },
                    installedVersionName = installedVersion.versionName,
                    availableUpdate = if (isUpdateDismissed) null else availableUpdate,
                    onDownloadUpdate = { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    onDismissUpdate = {
                        isUpdateDismissed = true
                    },
                    availablePhonkClips = availablePhonkClips
                )
            }
        }
    }
}
