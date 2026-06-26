package com.example.btswitcher

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class LauncherTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile
        tile.state = Tile.STATE_INACTIVE
        tile.label = "Switch to Home"
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        val prefs = PreferencesManager(this)
        val defaultLauncher = prefs.onDisconnectLauncherComponent
        
        if (defaultLauncher != null) {
            RootShellManager.setHomeActivity(defaultLauncher)
            if (prefs.changeFontSize) RootShellManager.setFontScale(1.0f)
            if (prefs.enableDnd) RootShellManager.setDndEnabled(false)
            if (prefs.enableScreenZoom) RootShellManager.resetDisplayDensity()
            // Toast doesn't always show from background tiles in Android 12+, but we'll try
            Toast.makeText(this, "Switched to Home Launcher", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Default launcher not set in app", Toast.LENGTH_SHORT).show()
        }
        
        // Ensure tile goes back to inactive state
        val tile = qsTile
        tile.state = Tile.STATE_INACTIVE
        tile.updateTile()
        
        // Collapse the notification panel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ deprecates Intent.ACTION_CLOSE_SYSTEM_DIALOGS
        } else {
            @Suppress("DEPRECATION")
            val closeIntent = android.content.Intent(android.content.Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
            sendBroadcast(closeIntent)
        }
    }
}
