package com.example.btswitcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast

class NotificationActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_SWITCH_HOME = "com.example.btswitcher.SWITCH_HOME"
        const val ACTION_SWITCH_CAR = "com.example.btswitcher.SWITCH_CAR"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesManager(context)
        
        when (intent.action) {
            ACTION_SWITCH_HOME -> {
                val defaultLauncher = prefs.onDisconnectLauncherComponent
                if (defaultLauncher != null) {
                    RootShellManager.setHomeActivity(defaultLauncher)
                    if (prefs.changeFontSize) RootShellManager.setFontScale(1.0f)
                    if (prefs.enableDnd) RootShellManager.setDndEnabled(false)
                    if (prefs.enableScreenZoom) RootShellManager.resetDisplayDensity()
                    Toast.makeText(context, "Switched to Home Launcher", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Default launcher not set", Toast.LENGTH_SHORT).show()
                }
                // Tell the foreground service to update its notification
                notifyServiceUpdate(context, false)
            }
            ACTION_SWITCH_CAR -> {
                val carLauncher = prefs.onConnectLauncherComponent
                if (carLauncher != null) {
                    RootShellManager.setHomeActivity(carLauncher)
                    if (prefs.changeFontSize) RootShellManager.setFontScale(1.3f)
                    if (prefs.enableDnd) RootShellManager.setDndEnabled(true)
                    if (prefs.enableScreenZoom) RootShellManager.setDisplayDensity(480)
                    Toast.makeText(context, "Switched to Car Launcher", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Car launcher not set", Toast.LENGTH_SHORT).show()
                }
                // Tell the foreground service to update its notification
                notifyServiceUpdate(context, true)
            }
        }
    }

    private fun notifyServiceUpdate(context: Context, isCarMode: Boolean) {
        val updateIntent = Intent(context, BluetoothForegroundService::class.java).apply {
            action = BluetoothForegroundService.ACTION_UPDATE_NOTIFICATION
            putExtra(BluetoothForegroundService.EXTRA_IS_CAR_MODE, isCarMode)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(updateIntent)
        } else {
            context.startService(updateIntent)
        }
    }
}
