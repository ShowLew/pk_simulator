package com.example.screenshooter.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.screenshooter.R
import com.example.screenshooter.ui.MainActivity

/**
 * Foreground Service，保证 App 在后台时截图上传不被系统杀死。
 * 实际截图逻辑由 MainViewModel 的 captureJob 驱动，
 * 此 Service 仅负责维持前台状态和显示通知。
 */
class CaptureService : Service() {

    companion object {
        const val CHANNEL_ID = "screenshot_capture"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.example.screenshooter.STOP_CAPTURE"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val stopIntent = Intent(this, CaptureService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = Intent(this, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("截图上传中")
            .setContentText("正在定时截图并上传到服务器")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(openPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "停止", stopPendingIntent)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "截图上传服务",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "截图上传运行时的持久通知"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
