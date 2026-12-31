package com.powerly.home.presentation.map

import com.powerly.core.domain.manager.UserLocationManager
import com.powerly.core.domain.model.SourcesStatus
import com.powerly.core.domain.model.location.Target
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.repository.PowerSourceRepository
import com.powerly.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MyMapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PowerSourceRepository>()
    private val locationManager = mockk<UserLocationManager>(relaxed = true)
    private val viewModel by lazy { MyMapViewModel(repository, locationManager, mockk()) }

    private val lastKnown = Target(24.7136, 46.6753)
    private val station = PowerSource(id = "p1", latitude = 24.72, longitude = 46.68)

    private val farStation = PowerSource(id = "p3", latitude = 25.0, longitude = 46.68)

    private fun givenLocations(current: Target?) {
        coEvery { locationManager.requestLocation(forceUpdate = false) } returns lastKnown
        coEvery { locationManager.requestLocation(forceUpdate = true) } returns current
        coEvery { repository.getNearPowerSources(any(), any()) } returns
            SourcesStatus.Success(listOf(station))
    }

    @Test
    fun `initMap opens at the last known location without waiting for the current one`() = runTest {
        givenLocations(current = null)
        viewModel.initMap()

        assertEquals(lastKnown.latitude, viewModel.mapState.latitude, 0.0)
        coVerify(exactly = 0) { locationManager.requestLocation(forceUpdate = true) }
    }

    @Test
    fun `the map opens at the nearest station within 10 km`() = runTest {
        givenLocations(current = null)
        val further = PowerSource(id = "p2", latitude = 24.75, longitude = 46.70)
        coEvery { repository.getNearPowerSources(any(), any()) } returns
            SourcesStatus.Success(listOf(further, station))
        viewModel.initMap()
        viewModel.loadNearPowerSources()

        assertEquals(24.72, viewModel.mapState.latitude, 0.0)
        assertEquals(station, viewModel.nearestStation())
    }

    @Test
    fun `the map opens at the user when no station is within 10 km`() = runTest {
        givenLocations(current = null)
        coEvery { repository.getNearPowerSources(any(), any()) } returns
            SourcesStatus.Success(listOf(farStation))
        viewModel.initMap()
        viewModel.loadNearPowerSources()

        assertEquals(lastKnown.latitude, viewModel.mapState.latitude, 0.0)
        assertEquals(farStation, viewModel.nearestStation())
    }

    @Test
    fun `refreshLocation loads the stations again when the user is somewhere else`() = runTest {
        val jeddah = Target(21.4858, 39.1925)
        givenLocations(current = jeddah)
        viewModel.initMap()
        viewModel.refreshLocation(loadStations = true)

        assertEquals(jeddah, viewModel.userLocation.value)
        assertEquals(jeddah.latitude, viewModel.mapState.latitude, 0.0)
        coVerify(exactly = 1) { repository.getNearPowerSources(jeddah.latitude, jeddah.longitude) }
        assertEquals(listOf(station), viewModel.nearPowerSources.toList())
    }

    @Test
    fun `refreshLocation keeps the map when the user didn't move`() = runTest {
        givenLocations(current = Target(24.7137, 46.6754))
        viewModel.initMap()
        viewModel.refreshLocation(loadStations = true)

        assertEquals(lastKnown.latitude, viewModel.mapState.latitude, 0.0)
        coVerify(exactly = 0) { repository.getNearPowerSources(any(), any()) }
    }
}
