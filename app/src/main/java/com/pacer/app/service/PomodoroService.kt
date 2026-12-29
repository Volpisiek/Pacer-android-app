package com.pacer.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.pacer.app.MainActivity
import com.pacer.app.PacerApplication
import com.pacer.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PomodoroService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observerJob: Job? = null
    private var isForegroundStarted = false
    private var lastNotificationKey: Triple<TimerPhase, TimerStatus, String>? = null

    private val timerController: PomodoroTimerController
        get() = (application as PacerApplication).container.timerController

    private val notificationManager: NotificationManager
        get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannels()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> timerController.pause()
            ACTION_RESUME -> timerController.startOrResume()
            ACTION_RESET -> {
                timerController.reset()
                stopForegroundAndSelf()
                return START_NOT_STICKY
            }
            ACTION_NOTIFY_COMPLETED -> {
                val phaseName = intent.getStringExtra(EXTRA_COMPLETED_PHASE)
                val completedPhase = runCatching {
                    TimerPhase.valueOf(phaseName.orEmpty())
                }.getOrDefault(TimerPhase.FOCUS)
                postCompletionNotification(completedPhase)
                val activeState = timerController.state.value
                if (activeState.isActive) {
                    startOrUpdateForeground(activeState)
                    observeTimerState()
                } else {
                    stopForegroundAndSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_STOP -> {
                stopForegroundAndSelf()
                return START_NOT_STICKY
            }
        }

        val currentState = timerController.state.value
        if (!currentState.isActive) {
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        startOrUpdateForeground(currentState)
        observeTimerState()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        observerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun observeTimerState() {
        if (observerJob?.isActive == true) return

        observerJob = serviceScope.launch {
            timerController.state.collect { state ->
                if (!state.isActive) {
                    stopForegroundAndSelf()
                    return@collect
                }
                startOrUpdateForeground(state)
            }
        }
    }

    private fun startOrUpdateForeground(state: PomodoroTimerState) {
        val key = Triple(state.phase, state.status, state.formattedRemaining)
        if (isForegroundStarted && lastNotificationKey == key) return

        val notification = buildOngoingNotification(state)
        if (!isForegroundStarted) {
            val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            ServiceCompat.startForeground(
                this,
                ONGOING_NOTIFICATION_ID,
                notification,
                foregroundType
            )
            isForegroundStarted = true
        } else {
            notificationManager.notify(ONGOING_NOTIFICATION_ID, notification)
        }
        lastNotificationKey = key
    }

    private fun buildOngoingNotification(state: PomodoroTimerState): Notification {
        val phaseLabel = getString(
            if (state.phase == TimerPhase.FOCUS) {
                R.string.timer_phase_focus
            } else {
                R.string.timer_phase_break
            }
        )
        val title = if (state.status == TimerStatus.PAUSED) {
            "$phaseLabel • ${getString(R.string.timer_status_paused)}"
        } else {
            phaseLabel
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val toggleAction = if (state.status == TimerStatus.RUNNING) {
            NotificationCompat.Action.Builder(
                0,
                getString(R.string.timer_action_pause),
                servicePendingIntent(ACTION_PAUSE, REQUEST_CODE_PAUSE)
            ).build()
        } else {
            NotificationCompat.Action.Builder(
                0,
                getString(R.string.timer_action_resume),
                servicePendingIntent(ACTION_RESUME, REQUEST_CODE_RESUME)
            ).build()
        }

        val resetAction = NotificationCompat.Action.Builder(
            0,
            getString(R.string.timer_action_reset),
            servicePendingIntent(ACTION_RESET, REQUEST_CODE_RESET)
        ).build()

        return NotificationCompat.Builder(this, CHANNEL_ONGOING_ID)
            .setSmallIcon(R.drawable.ic_stat_pacer)
            .setContentTitle(title)
            .setContentText(state.formattedRemaining)
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .addAction(toggleAction)
            .addAction(resetAction)
            .build()
    }

    private fun postCompletionNotification(completedPhase: TimerPhase) {
        val titleRes = if (completedPhase == TimerPhase.FOCUS) {
            R.string.timer_completed_focus_title
        } else {
            R.string.timer_completed_break_title
        }
        val bodyRes = if (completedPhase == TimerPhase.FOCUS) {
            R.string.timer_completed_focus_body
        } else {
            R.string.timer_completed_break_body
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_COMPLETION_ID)
            .setSmallIcon(R.drawable.ic_stat_pacer)
            .setContentTitle(getString(titleRes))
            .setContentText(getString(bodyRes))
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setSilent(true)
            .build()

        notificationManager.notify(COMPLETION_NOTIFICATION_ID, notification)
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, PomodoroService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun stopForegroundAndSelf() {
        observerJob?.cancel()
        observerJob = null
        lastNotificationKey = null
        if (isForegroundStarted) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForegroundStarted = false
        }
        stopSelf()
    }

    private fun ensureNotificationChannels() {
        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING_ID,
            getString(R.string.timer_notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.timer_notification_channel_desc)
            setShowBadge(false)
        }

        val completionChannel = NotificationChannel(
            CHANNEL_COMPLETION_ID,
            getString(R.string.timer_completion_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.timer_completion_channel_desc)
            setSound(null, null)
            enableVibration(false)
        }

        notificationManager.createNotificationChannel(ongoingChannel)
        notificationManager.createNotificationChannel(completionChannel)
    }

    companion object {
        private const val CHANNEL_ONGOING_ID = "pacer_timer_ongoing"
        private const val CHANNEL_COMPLETION_ID = "pacer_timer_completion"
        private const val ONGOING_NOTIFICATION_ID = 1001
        private const val COMPLETION_NOTIFICATION_ID = 1002

        private const val REQUEST_CODE_PAUSE = 10
        private const val REQUEST_CODE_RESUME = 11
        private const val REQUEST_CODE_RESET = 12

        const val ACTION_SYNC = "com.pacer.app.action.TIMER_SYNC"
        const val ACTION_PAUSE = "com.pacer.app.action.TIMER_PAUSE"
        const val ACTION_RESUME = "com.pacer.app.action.TIMER_RESUME"
        const val ACTION_RESET = "com.pacer.app.action.TIMER_RESET"
        const val ACTION_NOTIFY_COMPLETED = "com.pacer.app.action.TIMER_COMPLETED"
        const val ACTION_STOP = "com.pacer.app.action.TIMER_STOP"
        const val EXTRA_COMPLETED_PHASE = "extra_completed_phase"

        fun startOrSync(context: Context) {
            val intent = Intent(context, PomodoroService::class.java).apply {
                action = ACTION_SYNC
            }
            runCatching {
                context.startForegroundService(intent)
            }
        }

        fun notifyCompleted(context: Context, completedPhase: TimerPhase) {
            val intent = Intent(context, PomodoroService::class.java).apply {
                action = ACTION_NOTIFY_COMPLETED
                putExtra(EXTRA_COMPLETED_PHASE, completedPhase.name)
            }
            runCatching {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PomodoroService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.stopService(intent)
            }
        }
    }
}
