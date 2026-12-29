package com.powerly.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AVFoundation.*
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import platform.darwin.NSObjectProtocol
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberPermissionsState(vararg permissions: AppPermission): PermissionsState = remember {
    val ios = IosPermissions()
    val all = permissions.toList()
    PermissionsState(
        requestSpecific = { permission, onResult ->
            ios.request(permission) { onResult?.invoke(it) }
        },
        request = { onResult -> ios.requestAll(all) { onResult?.invoke(it) } },
        requestManually = { onResult ->
            ios.openSettings { onResult?.invoke(all.all(ios::isGranted)) }
        },
        openLocationSettings = ios::openSettings,
        isGranted = { all.all(ios::isGranted) },
        isItGranted = ios::isGranted
    )
}

private class IosPermissions {

    /** Keeps the running request in memory: iOS holds its delegate weakly. */
    private var locationRequest: LocationPermissionRequest? = null

    // iOS tells the notification permission only asynchronously
    private var notificationsGranted = false

    init {
        refreshNotifications()
    }

    fun isGranted(permission: AppPermission): Boolean = when (permission) {
        AppPermission.LOCATION -> isLocationGranted()
        AppPermission.CAMERA ->
            AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo) ==
                    AVAuthorizationStatusAuthorized

        AppPermission.NOTIFICATIONS -> notificationsGranted
    }

    /** Asks for the permissions one after the other. */
    fun requestAll(permissions: List<AppPermission>, onResult: (Boolean) -> Unit) {
        val first = permissions.firstOrNull() ?: return onResult(true)
        request(first) { granted ->
            if (permissions.size == 1) onResult(granted)
            else requestAll(permissions.drop(1)) { onResult(granted && it) }
        }
    }

    /** iOS asks the user once. After that the result is the current state. */
    fun request(permission: AppPermission, onResult: (Boolean) -> Unit) {
        when (permission) {
            AppPermission.LOCATION -> requestLocation(onResult)

            AppPermission.CAMERA ->
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                    onMain { onResult(granted) }
                }

            AppPermission.NOTIFICATIONS -> {
                val options = UNAuthorizationOptionAlert or
                        UNAuthorizationOptionSound or
                        UNAuthorizationOptionBadge
                UNUserNotificationCenter.currentNotificationCenter()
                    .requestAuthorizationWithOptions(options) { granted, _ ->
                        onMain {
                            notificationsGranted = granted
                            onResult(granted)
                        }
                    }
            }
        }
    }

    /** Opens the app's page in Settings, and calls [onReturn] when the app is active again. */
    fun openSettings(onReturn: () -> Unit) {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        var observer: NSObjectProtocol? = null
        observer = NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            observer?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
            observer = null
            refreshNotifications()
            onReturn()
        }
        UIApplication.sharedApplication.openURL(
            url,
            options = emptyMap<Any?, Any>(),
            completionHandler = null
        )
    }

    private fun requestLocation(onResult: (Boolean) -> Unit) {
        if (CLLocationManager.authorizationStatus() != kCLAuthorizationStatusNotDetermined) {
            onResult(isLocationGranted())
            return
        }
        locationRequest = LocationPermissionRequest {
            locationRequest = null
            onResult(isLocationGranted())
        }.also { it.start() }
    }

    private fun refreshNotifications() {
        UNUserNotificationCenter.currentNotificationCenter()
            .getNotificationSettingsWithCompletionHandler { settings ->
                val granted = settings?.authorizationStatus == UNAuthorizationStatusAuthorized
                onMain { notificationsGranted = granted }
            }
    }
}

private fun isLocationGranted(): Boolean {
    val status = CLLocationManager.authorizationStatus()
    return status == kCLAuthorizationStatusAuthorizedWhenInUse ||
            status == kCLAuthorizationStatusAuthorizedAlways
}

private fun onMain(block: () -> Unit) = dispatch_async(dispatch_get_main_queue()) { block() }

/** Asks for the location permission, and calls [onAnswer] when the user answers. */
private class LocationPermissionRequest(
    private val onAnswer: () -> Unit
) : NSObject(), CLLocationManagerDelegateProtocol {

    private val manager = CLLocationManager()

    fun start() {
        manager.delegate = this
        manager.requestWhenInUseAuthorization()
    }

    // iOS also calls this once before the user answers
    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        if (CLLocationManager.authorizationStatus() == kCLAuthorizationStatusNotDetermined) return
        manager.delegate = null
        onAnswer()
    }
}
