package com.powerly.ui.util

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPermissionsState(vararg permissions: AppPermission): PermissionsState = WebPermissions

private val WebPermissions = PermissionsState(
    requestSpecific = { _, onResult -> onResult?.invoke(true) },
    request = { onResult -> onResult?.invoke(true) },
    requestManually = { onResult -> onResult?.invoke(true) },
    openLocationSettings = { onReturn -> onReturn() },
    isGranted = { true },
    isItGranted = { true }
)
