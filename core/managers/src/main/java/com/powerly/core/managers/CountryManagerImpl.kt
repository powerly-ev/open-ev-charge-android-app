package com.powerly.core.managers

import com.powerly.core.domain.manager.CountryManager
import com.powerly.core.domain.manager.UserLocationManager
import com.powerly.core.domain.model.location.Country
import com.powerly.core.domain.repository.AppRepository
import com.powerly.location.PlacesProvider
import com.powerly.logging.AppLog
import org.koin.core.annotation.Single

/**
 * Default [CountryManager]: detects the country via the mobile network, then falls
 * back to the user's location (reverse-geocoded) and finally a default country.
 */
@Single(binds = [CountryManager::class])
internal class CountryManagerImpl(
    private val placesProvider: PlacesProvider,
    private val appRepository: AppRepository,
    private val locationManager: UserLocationManager,
    private val placesManager: PlacesManager,
) : CountryManager {

    override suspend fun detectActualCountry(): Country? {
        val phoneCountry = detectCountryByNetwork()
        if (phoneCountry != null) return phoneCountry

        // request user location (latitude,longitude)
        val location = locationManager.requestLocation() ?: return getDefaultCountry()
        // detect geo address by (latitude,longitude) to get country code
        val myAddress = placesManager.detectAddress(location.latitude, location.longitude)
        // search for country by code
        return getCountry(myAddress?.countryCode) ?: getDefaultCountry()
    }

    override suspend fun detectCountry(): Country? {
        return detectCountryByNetwork()
            ?: appRepository.getUserCountry()
            ?: getDefaultCountry()
    }

    override suspend fun getSavedCountry(): Country? {
        val country = appRepository.getUserCountry() ?: detectCountry()
        AppLog.v(TAG, "getSavedCountry - ${country?.name}")
        return country
    }

    private suspend fun getDefaultCountry(): Country? =
        getCountry(placesProvider.regionIso) ?: getCountry(DEFAULT_COUNTRY_ISO)

    private suspend fun detectCountryByNetwork(): Country? = getCountry(placesProvider.networkIso)

    private suspend fun getCountry(iso: String?): Country? {
        if (iso.isNullOrEmpty()) return null
        return appRepository.getCountryByIso(iso.uppercase())
    }

    companion object {
        private const val TAG = "CountryManager"
        private const val DEFAULT_COUNTRY_ISO = "JO" //jordan code two letters
    }
}
