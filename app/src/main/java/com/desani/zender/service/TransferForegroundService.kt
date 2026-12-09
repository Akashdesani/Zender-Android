package com.desani.zender.service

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
import com.desani.zender.MainActivity
import com.desani.zender.R
import com.desani.zender.database.dao.TransferFileDao
import com.desani.zender.database.dao.TransferHistoryDao
import com.desani.zender.domain.model.TransferStatus
import com.desani.zender.transfer.TransferEngine
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Android Foreground Service for active long-running offline transfers.
 * - Uses proper notification channel and foregroundServiceType (dataSync | connectedDevice).
 * - Provides direct Cancel action in the notification.
 * - Handles process death / incomplete history recovery gracefully without promising
 *   uninterrupted transfers when OS battery killers intervene.
 */
@AndroidEntryPoint
class TransferForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "zender_active_transfers_channel"
        const val NOTIFICATION_ID = 4091
        const val ACTION_START_FOREGROUND = "com.desani.zender.action.START_FOREGROUND"
        const val ACTION_CANCEL_ALL = "com.desani.zender.action.CANCEL_ALL"
        const val ACTION_STOP_FOREGROUND = "com.desani.zender.action.STOP_FOREGROUND"

        fun startServiceIfNeeded(context: Context) {
            val intent = Intent(context, TransferForegroundService::class.java).apply {
                action = ACTION_START_FOREGROUND
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    @Inject lateinit var transferEngine: TransferEngine
    @Inject lateinit var transferHistoryDao: TransferHistoryDao
    @Inject lateinit var transferFileDao: TransferFileDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        observeActiveTransferProgress()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL_ALL -> {
                transferEngine.cancelAllActiveTransfers()
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_STOP_FOREGROUND -> {
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val notification = buildProgressNotification(
                    title = "Zender Offline Transfer Active",
                    contentText = "Maintaining authenticated local socket connection...",
                    progressPercent = 0,
                    indeterminate = true
                )
                startForegroundWithProperType(notification)
            }
        }
        return START_NOT_STICKY
    }

    private fun observeActiveTransferProgress() {
        serviceScope.launch {
            transferEngine.activeQueue.collectLatest { queue ->
                val activeItems = queue.filter {
                    it.status == TransferStatus.IN_PROGRESS ||
                        it.status == TransferStatus.HANDSHAKING ||
                        it.status == TransferStatus.VERIFYING_HASH
                }

                if (activeItems.isNotEmpty()) {
                    val primary = activeItems.first()
                    val speedMb = primary.speedBytesPerSec / (1024.0 * 1024.0)
                    val notification = buildProgressNotification(
                        title = "Transferring ${primary.sanitizedFileName}",
                        contentText = String.format(
                            "%d%% • %.1f MB/s • %d file(s) active",
                            primary.progressPercent,
                            speedMb,
                            activeItems.size
                        ),
                        progressPercent = primary.progressPercent,
                        indeterminate = primary.status == TransferStatus.HANDSHAKING
                    )
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.notify(NOTIFICATION_ID, notification)
                }
            }
        }
    }

    private fun startForegroundWithProperType(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC or ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            startForeground(NOTIFICATION_ID, notification, type)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildProgressNotification(
        title: String,
        contentText: String,
        progressPercent: Int,
        indeterminate: Boolean
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cancelIntent = Intent(this, TransferForegroundService::class.java).apply {
            action = ACTION_CANCEL_ALL
        }
        val cancelPendingIntent = PendingIntent.getService(
            this,
            1,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_zender_logo)
            .setContentTitle(title)
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progressPercent.coerceIn(0, 100), indeterminate)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.action_cancel_transfer),
                cancelPendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Recover incomplete transfer records accurately if OS kills the task
        CoroutineScope(Dispatchers.IO).launch {
            transferHistoryDao.markInterruptedTransfersAsFailed(
                "Process terminated by Android OS during background transfer"
            )
            transferFileDao.recoverIncompleteQueueOnStartup(
                "Paused after OS process termination; verify chunk offset to resume"
            )
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
