package com.powerly.ui.util

import androidx.compose.runtime.Composable

enum class AppPermission { LOCATION, CAMERA, NOTIFICATIONS }

/**
 * @property requestSpecific Asks for one permission.
 * @property request Asks for the permissions of the state.
 * @property requestManually Opens the app's settings, and returns whether the permissions are granted
 * when the user comes back.
 * @property openLocationSettings Opens the location settings, or the app's settings on iOS, and calls
 * back when the user returns.
 * @property isGranted Checks the permissions of the state.
 * @property isItGranted Checks one permission.
 */
class PermissionsState(
    val requestSpecific: (AppPermission, onResult: ((granted: Boolean) -> Unit)?) -> Unit,
    val request: (onResult: ((granted: Boolean) -> Unit)?) -> Unit,
    val requestManually: (onResult: ((granted: Boolean) -> Unit)?) -> Unit,
    val openLocationSettings: (onReturn: () -> Unit) -> Unit,
    val isGranted: () -> Boolean,
    val isItGranted: (AppPermission) -> Boolean
)

/**
 * Creates and remembers a [PermissionsState] for the given permissions.
 *
 * On web the browser asks when the location or the camera is used, so they count as granted.
 */
@Composable
expect fun rememberPermissionsState(vararg permissions: AppPermission): PermissionsState
