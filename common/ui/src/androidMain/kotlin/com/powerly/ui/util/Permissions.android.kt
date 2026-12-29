package com.powerly.ui.util

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.powerly.logging.AppLog

@Composable
actual fun rememberPermissionsState(vararg permissions: AppPermission): PermissionsState {
    val context = LocalContext.current
    var onResult by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    var onSettingsClosed by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        onResult?.invoke(result.values.any { it })
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        onSettingsClosed?.invoke()
    }

    return remember {
        fun request(requested: List<AppPermission>, callback: ((Boolean) -> Unit)?) {
            val names = requested.flatMap { it.manifestNames }
            if (names.isEmpty()) {
                callback?.invoke(true)
            } else {
                onResult = callback
                permissionsLauncher.launch(names.toTypedArray())
            }
        }

        fun openSettings(intent: Intent, onClosed: () -> Unit) {
            onSettingsClosed = onClosed
            try {
                settingsLauncher.launch(intent)
            } catch (e: ActivityNotFoundException) {
                AppLog.e("Permissions", "can't open the settings", e)
            }
        }

        PermissionsState(
            requestSpecific = { permission, callback -> request(listOf(permission), callback) },
            request = { callback -> request(permissions.toList(), callback) },
            requestManually = { callback ->
                val uri = Uri.fromParts("package", context.packageName, null)
                openSettings(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)) {
                    callback?.invoke(permissions.all(context::isGranted))
                }
            },
            openLocationSettings = { onReturn ->
                openSettings(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), onReturn)
            },
            isGranted = { permissions.all(context::isGranted) },
            isItGranted = context::isGranted
        )
    }
}

private val AppPermission.manifestNames: List<String>
    get() = when (this) {
        AppPermission.LOCATION -> listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        AppPermission.CAMERA -> listOf(Manifest.permission.CAMERA)

        AppPermission.NOTIFICATIONS ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                listOf(Manifest.permission.POST_NOTIFICATIONS)
            else emptyList()
    }

/** An approximate location is enough. */
private fun Context.isGranted(permission: AppPermission): Boolean {
    val names = permission.manifestNames
    return names.isEmpty() || names.any {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
}
