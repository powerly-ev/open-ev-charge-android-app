package com.powerly

import android.app.Application
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.Route
import com.powerly.shared.AppSetup
import org.koin.core.module.Module

open class App : Application() {

    /** The first screen. Overridden by `TestApp` to skip the splash. */
    open val startDestination: Route
        get() = AppRoutes.Splash

    override fun onCreate() {
        super.onCreate()
        AppSetup.start(this, flavorModules() + testOverrideModules())
    }

    /** Overridden by `TestApp` to replace bindings with fakes for E2E journeys. */
    protected open fun testOverrideModules(): List<Module> = emptyList()
}
