package com.example.btswitcher

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import androidx.core.app.ActivityCompat

data class BluetoothDeviceItem(val name: String, val address: String)

data class LauncherItem(val name: String, val componentName: String, val packageName: String)

object AppHelper {

    fun getInstalledLaunchers(context: Context): List<LauncherItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfos: List<ResolveInfo> = pm.queryIntentActivities(intent, 0)
        
        return resolveInfos.map { info ->
            val appName = info.loadLabel(pm).toString()
            val packageName = info.activityInfo.packageName
            val activityName = info.activityInfo.name
            val componentName = "$packageName/$activityName"
            LauncherItem(appName, componentName, packageName)
        }.sortedBy { it.name }
    }

    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(context: Context): List<BluetoothDeviceItem> {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
        
        if (bluetoothAdapter == null) return emptyList()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return emptyList()
            }
        }

        return bluetoothAdapter.bondedDevices.map { device ->
            BluetoothDeviceItem(device.name ?: "Unknown", device.address)
        }.sortedBy { it.name }
    }
}
