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


    /** The nearest station to the user, or the first one when the user's location is unknown. */
    fun nearestStation(): PowerSource? =
        if (userLocation.value == null) nearPowerSources.firstOrNull()
        else nearPowerSources.minByOrNull { it.distance() }

    /**
     * Loads the stations near the user, and centers the map on the [nearestStation].
     * When it is further than [NEAR_KM], centers the map on the user.
     */
    suspend fun loadNearPowerSources() {
        val user = userLocation.value
        val target = user ?: DEFAULT_LOCATION
        AppLog.v(TAG, "loadNearPowerSources - ($target)")
        val result = powerSourceRepository.getNearPowerSources(target.latitude, target.longitude)
        val sources = (result as? SourcesStatus.Success)?.sources
        if (sources != null) {
            powerSourcesMap.clear()
            displayPowerSources(sources)
        }
        val station = if (sources == null) null else nearestStation()
        val isNear = station != null && (user == null || station.distance() < NEAR_KM)
        mapState.initCenterLocation(if (isNear) station.location else target)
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
     * Gets the current location. When it is not where the map opened, centers the map again.
     *
     * @param loadStations Loads the stations near the new location, and centers the map as
     * [loadNearPowerSources] does. Otherwise centers it on the user.
     */
    fun refreshLocation(loadStations: Boolean) {
        viewModelScope.launch {
            val openedAt = userLocation.value
            val location = locationManager.requestLocation(forceUpdate = true) ?: return@launch
            userLocation.value = location
            val moved = openedAt == null || openedAt.distanceTo(location) >= MIN_MOVE_KM
            AppLog.i(TAG, "refreshLocation - moved = $moved")
            if (!moved) return@launch
            if (loadStations) loadNearPowerSources()
            else mapState.initCenterLocation(location)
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

        /** How far from the user a station can be for Home to open at it. */
        private const val NEAR_KM = 10.0

        /** Riyadh, where the map opens when the user's location is unknown. */
        private val DEFAULT_LOCATION = Target(latitude = 24.7136, longitude = 46.6753)
    }
}
