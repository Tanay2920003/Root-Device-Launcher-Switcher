package com.example.btswitcher

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class BluetoothForegroundService : Service() {

    companion object {
        const val ACTION_UPDATE_NOTIFICATION = "com.example.btswitcher.UPDATE_NOTIFICATION"
        const val EXTRA_IS_CAR_MODE = "is_car_mode"
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "bt_switcher_channel"
    }

    private val receiver = BluetoothEventReceiver()
    private var isCarMode = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val notification = buildNotification(isCarMode = false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        registerReceiver(receiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_UPDATE_NOTIFICATION -> {
                isCarMode = intent.getBooleanExtra(EXTRA_IS_CAR_MODE, false)
                updateNotification()
            }
        }
        return START_STICKY
    }

    fun updateNotification() {
        val notification = buildNotification(isCarMode)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(isCarMode: Boolean): android.app.Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)

        if (isCarMode) {
            builder.setContentTitle("🚗 Car Mode Active")
            builder.setContentText("DND is on • Tap to switch back to Home")

            // "Switch to Home" action button
            val homeIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_SWITCH_HOME
            }
            val homePendingIntent = PendingIntent.getBroadcast(
                this, 0, homeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "🏠 Switch to Home", homePendingIntent)
        } else {
            builder.setContentTitle("Bluetooth Switcher Active")
            builder.setContentText("Listening for Bluetooth connections...")

            // "Switch to Car" action button
            val carIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_SWITCH_CAR
            }
            val carPendingIntent = PendingIntent.getBroadcast(
                this, 1, carIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "🚗 Switch to Car", carPendingIntent)
        }

        return builder.build()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            // Ignored if not registered
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bluetooth Switcher Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the background listener alive"
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
