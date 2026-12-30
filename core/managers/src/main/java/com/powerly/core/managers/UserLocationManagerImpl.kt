package com.powerly.core.managers

import com.powerly.core.domain.manager.UserLocationManager
import com.powerly.core.domain.model.location.Target
import com.powerly.location.UserLocationProvider
import org.koin.core.annotation.Single

/**
 * Default [UserLocationManager]: checks permission/service state and fetches the
 * physical location via [UserLocationProvider].
 */
@Single(binds = [UserLocationManager::class])
internal class UserLocationManagerImpl(
    private val locationProvider: UserLocationProvider
) : UserLocationManager {
    private var lastLocation: Target? = null

    override fun getLastLocation() = lastLocation

    override val allEnabled: Boolean get() = permissionGranted && serviceEnabled

    override val serviceEnabled: Boolean get() = locationProvider.serviceEnabled

    override val permissionGranted: Boolean get() = locationProvider.permissionGranted

    override suspend fun requestLocation(forceUpdate: Boolean): Target? {
        if (!permissionGranted) return null
        val savedLocation = if (forceUpdate) null else locationProvider.requestPhysicalLocation()
        val location = (savedLocation ?: locationProvider.requestUpdatedPhysicalLocation())?.toTarget()
        if (location != null) lastLocation = location
        return location
    }
}
