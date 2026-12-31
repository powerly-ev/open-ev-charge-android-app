package com.powerly.home.presentation.map

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerly.core.domain.manager.UserLocationManager
import com.powerly.core.domain.model.SourcesStatus
import com.powerly.core.domain.model.location.Target
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.repository.PowerSourceRepository
import com.powerly.home.domain.use_case.LocationServicesUseCase
import com.powerly.logging.AppLog
import com.powerly.ui.map.initMapViewState
import com.powerly.ui.util.PermissionsState
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel


@KoinViewModel
class MyMapViewModel(
    private val powerSourceRepository: PowerSourceRepository,
    private val locationManager: UserLocationManager,
    private val locationServicesUseCase: LocationServicesUseCase
) : ViewModel() {

    val userLocation = mutableStateOf<Target?>(null)

    val mapState = initMapViewState(
        initialLocation = userLocation.value,
        zoom = 11f,
        observeLocation = false,
        scrollGesturesEnabled = true,
        zoomGesturesEnabled = true,
        locationEnabled = locationManager.allEnabled
    )

    val selectedPowerSource = mutableStateOf<PowerSource?>(null)

    fun setSelectedPowerSource(powerSource: PowerSource?) {
        selectedPowerSource.value = powerSource
    }

    val nearPowerSources = mutableStateListOf<PowerSource>()
    private val powerSourcesMap = mutableMapOf<String, PowerSource>()


    fun loadPowerSources(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            when (val result = powerSourceRepository.getNearPowerSources(latitude, longitude)) {
                is SourcesStatus.Success -> displayPowerSources(result.sources)
                else -> {}
            }
        }
    }


    /**
     * Loads the stations near the user.
     *
     * @param moveToNearest Also moves the map to the nearest station.
     */
    suspend fun loadNearPowerSources(moveToNearest: Boolean = true) {
        val target = userLocation.value ?: DEFAULT_LOCATION
        AppLog.v(TAG, "loadNearPowerSources - ($target)")
        val result = powerSourceRepository.getNearPowerSources(target.latitude, target.longitude)
        if (result is SourcesStatus.Success) {
            val sources = result.sources
            powerSourcesMap.clear()
            displayPowerSources(sources)
            if (sources.isEmpty() || !moveToNearest) return
            val nearestSource = sources.minBy { it.distance() }.takeIf { it.distance() < 10.0 }
                ?: sources.first()
            mapState.moveCamera(nearestSource.location)
        }
    }

    fun displayPowerSources(powerSources: List<PowerSource>) {
        val userLat = userLocation.value?.latitude
        val userLng = userLocation.value?.longitude
        powerSources.forEach {
            it.distance(userLat, userLng)
            powerSourcesMap[it.id] = it
        }
        nearPowerSources.clear()
        nearPowerSources.addAll(powerSourcesMap.values.toList())
    }

    fun requestLocationServices(
        permissionsState: PermissionsState,
        requestManually: Boolean = false,
        onAllowed: () -> Unit
    ) {
        viewModelScope.launch {
            locationServicesUseCase(
                permissionsState = permissionsState,
                requestManually = requestManually,
                onAllowed = onAllowed
            )
        }
    }

    /** Opens the map at the last location the device knows, without waiting for the current one. */
    suspend fun initMap() {
        AppLog.i(TAG, "initMap")
        mapState.locationEnabled.value = true
        val location = locationManager.requestLocation()
        if (location != null) {
            userLocation.value = location
            mapState.initCenterLocation(location)
        } else if (mapState.hasLocation.not()) {
            mapState.initCenterLocation(DEFAULT_LOCATION)
        }
    }

    /**
     * Gets the current location, and centers the map there.
     *
     * @param loadStations Also loads the stations again when the user is not where the map opened.
     */
    fun refreshLocation(loadStations: Boolean) {
        viewModelScope.launch {
            val openedAt = userLocation.value
            val location = locationManager.requestLocation(forceUpdate = true) ?: return@launch
            userLocation.value = location
            mapState.initCenterLocation(location)
            val moved = openedAt == null || openedAt.distanceTo(location) >= MIN_MOVE_KM
            AppLog.i(TAG, "refreshLocation - moved = $moved")
            if (loadStations && moved) loadNearPowerSources(moveToNearest = false)
        }
    }

    fun updateMapLocation() {
        viewModelScope.launch {
            val location = locationManager.requestLocation(forceUpdate = true)
            if (location != null) mapState.moveCamera(location)
        }
    }

    companion object {
        private const val TAG = "MapViewModel"

        private const val MIN_MOVE_KM = 0.1

        /** Riyadh, where the map opens when the user's location is unknown. */
        private val DEFAULT_LOCATION = Target(latitude = 24.7136, longitude = 46.6753)
    }
}
