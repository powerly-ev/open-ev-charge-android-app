package com.powerly

import com.powerly.google.di.googleModules
import org.koin.core.module.Module

/** The Koin modules of the flavor: Google Maps and Google Places, when `PLACES_API_KEY` is set. */
internal fun flavorModules(): List<Module> = googleModules()
