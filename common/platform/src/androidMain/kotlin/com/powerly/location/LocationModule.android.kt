package com.powerly.location

import android.content.Context
import com.powerly.core.config.BuildInfo
import org.koin.core.module.Module
import org.koin.dsl.module

actual val locationModule: Module = module {
    single<UserLocationProvider> { AndroidUserLocationProvider(get<Context>()) }
    single<PlacesProvider> { AndroidPlacesProvider(get<Context>()) }
    single<PlacesSearch> { AndroidPlacesSearch(get<Context>(), BuildInfo.PLACES_API_KEY) }
    single<DeviceCountry> { AndroidDeviceCountry(get<Context>()) }
}
