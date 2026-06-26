package com.example.btswitcher

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val btConnectGranted = permissions[Manifest.permission.BLUETOOTH_CONNECT] ?: false
        if (!btConnectGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Toast.makeText(this, "Bluetooth permissions are required", Toast.LENGTH_LONG).show()
        }
        val postNotificationsGranted = permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        if (!postNotificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, "Notification permission is required for background service", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request permissions
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppConfigScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppConfigScreen() {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    
    var isEnabled by remember { mutableStateOf(prefs.isEnabled) }
    var targetMac by remember { mutableStateOf(prefs.targetMacAddress) }
    var targetName by remember { mutableStateOf(prefs.targetDeviceName) }
    var onConnectLauncher by remember { mutableStateOf(prefs.onConnectLauncherComponent) }
    var onDisconnectLauncher by remember { mutableStateOf(prefs.onDisconnectLauncherComponent) }

    var showDevicePicker by remember { mutableStateOf(false) }
    var showConnectLauncherPicker by remember { mutableStateOf(false) }
    var showDisconnectLauncherPicker by remember { mutableStateOf(false) }
    
    val launchers = remember { AppHelper.getInstalledLaunchers(context) }
    var btDevices by remember { mutableStateOf(AppHelper.getPairedBluetoothDevices(context)) }

    var rootStatus by remember { mutableStateOf("Checking...") }
    
    LaunchedEffect(Unit) {
        val hasRoot = RootShellManager.checkRootAccess()
        rootStatus = if (hasRoot) "Root Access Granted" else "No Root Access!"
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("BT Launcher Switcher", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Root Status: $rootStatus", color = if (rootStatus.contains("Granted")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        
        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable Switcher", modifier = Modifier.weight(1f))
            Switch(
                checked = isEnabled,
                onCheckedChange = { 
                    isEnabled = it
                    prefs.isEnabled = it
                    val serviceIntent = android.content.Intent(context, BluetoothForegroundService::class.java)
                    if (it) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent)
                        } else {
                            context.startService(serviceIntent)
                        }
                    } else {
                        context.stopService(serviceIntent)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Auto-Change Font Size (Max on Car)", modifier = Modifier.weight(1f))
            var changeFont by remember { mutableStateOf(prefs.changeFontSize) }
            Switch(
                checked = changeFont,
                onCheckedChange = { 
                    changeFont = it
                    prefs.changeFontSize = it
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable DND in Car Mode", modifier = Modifier.weight(1f))
            var dndEnabled by remember { mutableStateOf(prefs.enableDnd) }
            Switch(
                checked = dndEnabled,
                onCheckedChange = { 
                    dndEnabled = it
                    prefs.enableDnd = it
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Screen Zoom 2x in Car Mode")
                Text("240 → 480 DPI", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            var screenZoom by remember { mutableStateOf(prefs.enableScreenZoom) }
            Switch(
                checked = screenZoom,
                onCheckedChange = { 
                    screenZoom = it
                    prefs.enableScreenZoom = it
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedCard(modifier = Modifier
            .fillMaxWidth()
            .clickable { 
                btDevices = AppHelper.getPairedBluetoothDevices(context)
                showDevicePicker = true 
            }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Target Bluetooth Device")
                Text(targetName ?: "None selected", style = MaterialTheme.typography.bodyLarge)
                if (targetMac != null) Text(targetMac!!, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedCard(modifier = Modifier
            .fillMaxWidth()
            .clickable { showConnectLauncherPicker = true }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("On Connect Launcher")
                Text(onConnectLauncher ?: "None selected", style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedCard(modifier = Modifier
            .fillMaxWidth()
            .clickable { showDisconnectLauncherPicker = true }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("On Disconnect Launcher (Default)")
                Text(onDisconnectLauncher ?: "None selected", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    if (showDevicePicker) {
        AlertDialog(
            onDismissRequest = { showDevicePicker = false },
            title = { Text("Select Device") },
            text = {
                LazyColumn {
                    items(btDevices) { device ->
                        Text(
                            text = "${device.name}\n${device.address}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    targetName = device.name
                                    targetMac = device.address
                                    prefs.targetDeviceName = device.name
                                    prefs.targetMacAddress = device.address
                                    showDevicePicker = false
                                }
                                .padding(16.dp)
                        )
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDevicePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (showConnectLauncherPicker || showDisconnectLauncherPicker) {
        AlertDialog(
            onDismissRequest = { 
                showConnectLauncherPicker = false
                showDisconnectLauncherPicker = false
            },
            title = { Text("Select Launcher") },
            text = {
                LazyColumn {
                    items(launchers) { launcher ->
                        Text(
                            text = "${launcher.name}\n${launcher.packageName}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (showConnectLauncherPicker) {
                                        onConnectLauncher = launcher.componentName
                                        prefs.onConnectLauncherComponent = launcher.componentName
                                        showConnectLauncherPicker = false
                                    } else {
                                        onDisconnectLauncher = launcher.componentName
                                        prefs.onDisconnectLauncherComponent = launcher.componentName
                                        showDisconnectLauncherPicker = false
                                    }
                                }
                                .padding(16.dp)
                        )
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { 
                    showConnectLauncherPicker = false
                    showDisconnectLauncherPicker = false
                }) { Text("Cancel") }
            }
        )
    }
}
