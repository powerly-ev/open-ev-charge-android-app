package com.powerly.location

import org.koin.core.module.Module

/**
 * Provides [UserLocationProvider], [PlacesProvider], [PlacesSearch] and [DeviceCountry].
 * Needs the `Context` on Android.
 */
expect val locationModule: Module
