package com.powerly.home.domain.use_case

import com.powerly.core.domain.manager.UserLocationManager
import com.powerly.logging.AppLog
import com.powerly.ui.util.PermissionsState
import org.koin.core.annotation.Single

@Single
class LocationServicesUseCase(
    private val locationManager: UserLocationManager
) {
    operator fun invoke(
        permissionsState: PermissionsState,
        requestManually: Boolean = false,
        onAllowed: () -> Unit
    ) {
        AppLog.i(TAG, "Requesting location services")
        // Location service and permissions are enabled, fetch location
        if (locationManager.allEnabled) {
            AppLog.v(TAG, "Location services are enabled")
            onAllowed()
        }
        // Location service is disabled or permissions are not granted
        else {
            if (!locationManager.serviceEnabled && requestManually) {
                AppLog.v(TAG, "requestManually")
                permissionsState.openLocationSettings {
                    if (locationManager.serviceEnabled) {
                        if (!permissionsState.isGranted()) {
                            permissionsState.request { granted ->
                                if (granted) {
                                    onAllowed()
                                } else {
                                    permissionsState.requestManually { mGranted ->
                                        if (mGranted) onAllowed()
                                    }
                                }
                            }
                        } else {
                            onAllowed()
                        }
                    }
                }
            } else if (!permissionsState.isGranted()) {
                AppLog.v(TAG, "permissionsState-request")
                permissionsState.request { granted ->
                    AppLog.v(TAG, "permission - $granted")
                    AppLog.v(TAG, "locationManager - ${locationManager.serviceEnabled}")
                    if (granted && locationManager.serviceEnabled) {
                        onAllowed()
                    } else if (requestManually) {
                        permissionsState.requestManually { mGranted ->
                            if (mGranted) onAllowed()
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "LocationServicesUseCase"
    }
}
