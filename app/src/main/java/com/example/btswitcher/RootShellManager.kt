package com.example.btswitcher

import android.util.Log
import com.topjohnwu.superuser.Shell

object RootShellManager {

    private const val TAG = "RootShellManager"

    // Optional: Pre-initialize the shell. 
    // Shell.getShell() handles initialization.
    fun checkRootAccess(): Boolean {
        return Shell.getShell().isRoot
    }

    fun setHomeActivity(componentName: String): Boolean {
        val command = "cmd package set-home-activity $componentName"
        Log.d(TAG, "Executing: $command")
        
        val result = Shell.cmd(command).exec()
        
        if (result.isSuccess) {
            Log.d(TAG, "Command succeeded")
            return true
        } else {
            Log.e(TAG, "Command failed. Exit code: ${result.code}")
            result.out.forEach { Log.e(TAG, "OUT: $it") }
            result.err.forEach { Log.e(TAG, "ERR: $it") }
            return false
        }
    }
    fun setDndEnabled(enabled: Boolean): Boolean {
        val zenMode = if (enabled) 1 else 0
        val command = "settings put global zen_mode $zenMode"
        Log.d(TAG, "Executing: $command")

        val result = Shell.cmd(command).exec()

        if (result.isSuccess) {
            Log.d(TAG, "DND ${if (enabled) "enabled" else "disabled"}")
            return true
        } else {
            Log.e(TAG, "Failed to set DND. Exit code: ${result.code}")
            return false
        }
    }

    fun setFontScale(scale: Float): Boolean {
        val command = "settings put system font_scale $scale"
        Log.d(TAG, "Executing: $command")
        
        val result = Shell.cmd(command).exec()
        
        if (result.isSuccess) {
            Log.d(TAG, "Font scale set to $scale")
            return true
        } else {
            Log.e(TAG, "Failed to set font scale. Exit code: ${result.code}")
            return false
        }
    }

    fun setDisplayDensity(dpi: Int): Boolean {
        val command = "wm density $dpi"
        Log.d(TAG, "Executing: $command")

        val result = Shell.cmd(command).exec()

        if (result.isSuccess) {
            Log.d(TAG, "Display density set to $dpi")
            return true
        } else {
            Log.e(TAG, "Failed to set display density. Exit code: ${result.code}")
            return false
        }
    }

    fun resetDisplayDensity(): Boolean {
        val command = "wm density reset"
        Log.d(TAG, "Executing: $command")

        val result = Shell.cmd(command).exec()

        if (result.isSuccess) {
            Log.d(TAG, "Display density reset to default")
            return true
        } else {
            Log.e(TAG, "Failed to reset display density. Exit code: ${result.code}")
            return false
        }
    }
}
