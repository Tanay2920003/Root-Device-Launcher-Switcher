package com.example.btswitcher

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BluetoothEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesManager(context)
        
        // If the service is disabled in the app, do nothing
        if (!prefs.isEnabled) return

        val targetMac = prefs.targetMacAddress ?: return
        val onConnectPkg = prefs.onConnectLauncherComponent ?: return
        val onDisconnectPkg = prefs.onDisconnectLauncherComponent ?: return

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BTLauncher", "Boot completed, receiver registered")
            return
        }

        // Get the device from the intent
        val device: BluetoothDevice? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }

        if (device?.address != targetMac) return

        Log.d("BTLauncher", "Matched device: ${device.address}, Action: ${intent.action}")

        val targetComponent = when (intent.action) {
            BluetoothDevice.ACTION_ACL_CONNECTED -> onConnectPkg
            BluetoothDevice.ACTION_ACL_DISCONNECTED -> onDisconnectPkg
            else -> return
        }

        // Execute root command
        val success = RootShellManager.setHomeActivity(targetComponent)
        Log.d("BTLauncher", "Launcher switched to $targetComponent: $success")
    }
}
