package com.powerly.location

/** The device's location. Check [permissionGranted] before requesting it. */
interface UserLocationProvider {

    /** Always true on web, where the browser asks when the location is requested. */
    val permissionGranted: Boolean

    /** True when the device's location services are on. */
    val serviceEnabled: Boolean

    /** The last location the device knows, or null. */
    suspend fun requestPhysicalLocation(): DeviceLocation?

    /** The current location, or null when it can't be found. */
    suspend fun requestUpdatedPhysicalLocation(): DeviceLocation?
}

data class DeviceLocation(val latitude: Double, val longitude: Double)
