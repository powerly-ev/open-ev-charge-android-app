package com.powerly.location

import com.powerly.core.config.BuildInfo
import org.koin.core.module.Module
import org.koin.dsl.module

actual val locationModule: Module = module {
    single<UserLocationProvider> { IosUserLocationProvider() }
    single<PlacesProvider> { IosPlacesProvider() }
    single<PlacesSearch> { IosPlacesSearch(BuildInfo.PLACES_API_KEY) }
    single<DeviceCountry> { IosDeviceCountry() }
}
