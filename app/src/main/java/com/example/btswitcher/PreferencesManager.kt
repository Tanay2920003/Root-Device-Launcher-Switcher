package com.example.btswitcher

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("config", Context.MODE_PRIVATE)

    var isEnabled: Boolean
        get() = prefs.getBoolean("is_enabled", false)
        set(value) = prefs.edit().putBoolean("is_enabled", value).apply()

    var targetMacAddress: String?
        get() = prefs.getString("target_mac", null)
        set(value) = prefs.edit().putString("target_mac", value).apply()

    var targetDeviceName: String?
        get() = prefs.getString("target_name", null)
        set(value) = prefs.edit().putString("target_name", value).apply()

    var onConnectLauncherComponent: String?
        get() = prefs.getString("launcher_connected", null)
        set(value) = prefs.edit().putString("launcher_connected", value).apply()

    var onDisconnectLauncherComponent: String?
        get() = prefs.getString("launcher_default", null)
        set(value) = prefs.edit().putString("launcher_default", value).apply()
}
