package com.powerly.core.database

import com.powerly.core.database.model.CountryEntity
import com.powerly.core.database.model.asCountry
import com.powerly.core.database.model.asEntity
import com.powerly.core.domain.model.location.Country
import com.powerly.logging.AppLog
import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/** Keeps the countries as a JSON list in [settings]. */
@Single
class LocalDataSource(
    private val settings: Settings
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** Returns the stored countries sorted by id, or null when there are none. */
    suspend fun getCountries(): List<Country>? =
        readCountries().map(CountryEntity::asCountry).ifEmpty { null }

    suspend fun getCountryById(id: Int): Country? =
        readCountries().firstOrNull { it.id == id }?.asCountry()

    suspend fun getCountryByIso(iso: String): Country? =
        readCountries().firstOrNull { it.iso == iso }?.asCountry()

    /** Adds [countries], replacing the stored ones with the same id. */
    suspend fun insertCountries(countries: List<Country>) {
        val merged = (readCountries() + countries.map(Country::asEntity))
            .associateBy { it.id }
            .values
            .sortedBy { it.id }
        try {
            settings.putString(COUNTRIES, json.encodeToString(merged))
        } catch (e: Exception) {
            AppLog.e(TAG, "couldn't save countries", e)
        }
    }

    suspend fun clearCountry() = settings.remove(COUNTRIES)

    private fun readCountries(): List<CountryEntity> = try {
        settings.getStringOrNull(COUNTRIES)
            ?.let { json.decodeFromString<List<CountryEntity>>(it) }
            .orEmpty()
    } catch (e: Exception) {
        AppLog.e(TAG, "couldn't read countries", e)
        emptyList()
    }

    private companion object {
        const val TAG = "LocalDataSource"
        const val COUNTRIES = "countries"
    }
}
