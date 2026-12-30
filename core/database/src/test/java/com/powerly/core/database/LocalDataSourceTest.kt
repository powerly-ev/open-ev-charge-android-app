package com.powerly.core.database

import com.powerly.core.domain.model.location.Country
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LocalDataSourceTest {
    private val egypt = Country(id = 1, name = "Egypt", iso = "EG")
    private val spain = Country(id = 2, name = "Spain", iso = "ES")

    @Test
    fun findsStoredCountries() = runTest {
        val source = LocalDataSource(MapSettings())
        assertNull(source.getCountries())
        source.insertCountries(listOf(spain, egypt))

        assertEquals(listOf(egypt, spain), source.getCountries())
        assertEquals(spain, source.getCountryById(2))
        assertEquals(egypt, source.getCountryByIso("EG"))
        assertNull(source.getCountryById(9))
    }

    @Test
    fun insertReplacesTheSameCountry() = runTest {
        val source = LocalDataSource(MapSettings())
        source.insertCountries(listOf(egypt, spain))
        source.insertCountries(listOf(egypt.copy(name = "Misr")))

        assertEquals(listOf("Misr", "Spain"), source.getCountries()?.map { it.name })
        source.clearCountry()
        assertNull(source.getCountries())
    }

    @Test
    fun damagedDataCountsAsEmpty() = runTest {
        assertNull(LocalDataSource(MapSettings("countries" to "{oops")).getCountries())
    }
}
