package com.powerly.google.di

import com.powerly.core.config.BuildInfo
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Google Maps and Google Places. */
@Module
@ComponentScan("com.powerly.google")
class GoogleModule

/** Replaces the map and the place search with the Google ones. Empty when `PLACES_API_KEY` isn't set. */
fun googleModules(): List<org.koin.core.module.Module> =
    if (BuildInfo.PLACES_API_KEY.isBlank()) emptyList() else listOf(GoogleModule().module())
