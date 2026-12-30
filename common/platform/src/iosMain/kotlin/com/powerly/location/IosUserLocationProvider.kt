@file:OptIn(ExperimentalForeignApi::class)

package com.powerly.location

import com.powerly.logging.AppLog
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLLocationAccuracyNearestTenMeters
import platform.Foundation.NSError
import platform.darwin.NSObject
import kotlin.coroutines.resume

@Single(binds = [UserLocationProvider::class])
internal class IosUserLocationProvider : UserLocationProvider {

    /** Keeps the running requests in memory: iOS holds their delegate weakly. */
    private val requests = mutableListOf<LocationRequest>()

    override val permissionGranted: Boolean
        get() {
            val status = CLLocationManager.authorizationStatus()
            return status == kCLAuthorizationStatusAuthorizedWhenInUse ||
                    status == kCLAuthorizationStatusAuthorizedAlways
        }

    override val serviceEnabled: Boolean get() = CLLocationManager.locationServicesEnabled()

    override suspend fun requestPhysicalLocation(): DeviceLocation? = withContext(Dispatchers.Main) {
        CLLocationManager().location?.toDeviceLocation()
    }

    override suspend fun requestUpdatedPhysicalLocation(): DeviceLocation? = withContext(Dispatchers.Main) {
        lateinit var request: LocationRequest
        try {
            suspendCancellableCoroutine<DeviceLocation?> { continuation ->
                request = LocationRequest { location ->
                    if (continuation.isActive) continuation.resume(location?.toDeviceLocation())
                }
                requests += request
                request.start()
            }
        } finally {
            request.stop()
            requests -= request
        }
    }

    private fun CLLocation.toDeviceLocation() = coordinate.useContents { DeviceLocation(latitude, longitude) }
}

/** Requests the current location once. */
private class LocationRequest(
    private val onResult: (CLLocation?) -> Unit
) : NSObject(), CLLocationManagerDelegateProtocol {

    private val manager = CLLocationManager()

    fun start() {
        manager.delegate = this
        manager.desiredAccuracy = kCLLocationAccuracyNearestTenMeters
        manager.requestLocation()
    }

    fun stop() {
        manager.delegate = null
        manager.stopUpdatingLocation()
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        onResult(didUpdateLocations.lastOrNull() as? CLLocation)
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        AppLog.e("LOCATION_MANAGER", "can't get the location - ${didFailWithError.localizedDescription}")
        onResult(null)
    }
}
