package com.powerly.shared

import com.powerly.google.di.googleModules
import org.koin.core.module.Module

/** The Koin modules of the `iosApp-Google` target: Google Maps and Google Places, when `PLACES_API_KEY` is set. */
internal fun flavorModules(): List<Module> = googleModules()
