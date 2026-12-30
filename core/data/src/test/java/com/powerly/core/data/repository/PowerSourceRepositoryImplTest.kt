package com.powerly.core.data.repository

import com.powerly.core.data.TestBackend
import com.powerly.core.data.datasource.remote.PowerSourceRemoteDataSource
import com.powerly.core.domain.model.SourceStatus
import com.powerly.core.domain.model.SourcesStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PowerSourceRepositoryImplTest {
    private val backend = TestBackend()
    private val repository = PowerSourceRepositoryImpl(
        remoteDataSource = PowerSourceRemoteDataSource(backend.ktorClient),
        ioDispatcher = Dispatchers.Unconfined,
    )

    private val source =
        """{"id":"p1","title":"Mall","is_in_use":"1","connectors":[{"id":4,"status":"busy","max_power":22}]}"""

    @Test
    fun getNearPowerSourcesReturnsTheStations() = runTest {
        assertIs<SourcesStatus.Error>(repository.getNearPowerSources(10.0, 20.0))
        backend.replies["GET stations"] = """{"success":1,"data":[$source]}"""

        val result = assertIs<SourcesStatus.Success>(repository.getNearPowerSources(10.0, 20.0))
        assertEquals(listOf("p1"), result.sources.map { it.id })
    }

    @Test
    fun getPowerSourceReadsTheStation() = runTest {
        backend.replies["GET stations/p1"] = """{"success":1,"data":$source}"""

        val station = assertIs<SourceStatus.Success>(repository.getPowerSource("p1")).powerSource
        assertEquals("Mall", station.title)
        assertTrue(station.inUse)
        assertTrue(station.connectors.orEmpty().single().busy)
    }
}
