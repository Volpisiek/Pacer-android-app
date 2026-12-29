package com.pacer.app

import android.content.Context
import com.pacer.app.data.local.PacerDatabase
import com.pacer.app.data.preferences.PacerPreferencesRepository
import com.pacer.app.data.preferences.PreferencesRepository
import com.pacer.app.data.repository.OfflineSessionRepository
import com.pacer.app.data.repository.OfflineTaskRepository
import com.pacer.app.data.repository.SessionRepository
import com.pacer.app.data.repository.TaskRepository
import com.pacer.app.data.update.GitHubReleaseUpdateChecker
import com.pacer.app.data.update.UpdateChecker
import com.pacer.app.service.CompletionFeedback
import com.pacer.app.service.PomodoroTimerController
import com.pacer.app.service.SessionCompletionFeedback

interface AppContainer {
    val preferencesRepository: PreferencesRepository
    val taskRepository: TaskRepository
    val sessionRepository: SessionRepository
    val updateChecker: UpdateChecker
    val completionFeedback: CompletionFeedback
    val timerController: PomodoroTimerController
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    private val database: PacerDatabase by lazy {
        PacerDatabase.create(appContext)
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        PacerPreferencesRepository(appContext)
    }

    override val taskRepository: TaskRepository by lazy {
        OfflineTaskRepository(database.taskDao())
    }

    override val sessionRepository: SessionRepository by lazy {
        OfflineSessionRepository(database.pomodoroSessionDao())
    }

    override val updateChecker: UpdateChecker by lazy {
        GitHubReleaseUpdateChecker()
    }

    override val completionFeedback: CompletionFeedback by lazy {
        SessionCompletionFeedback(appContext)
    }

    override val timerController: PomodoroTimerController by lazy {
        PomodoroTimerController(
            context = appContext,
            preferencesRepository = preferencesRepository,
            sessionRepository = sessionRepository,
            completionFeedback = completionFeedback
        )
    }
}
