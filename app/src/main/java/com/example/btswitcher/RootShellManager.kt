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
}
