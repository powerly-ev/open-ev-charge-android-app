package com.powerly

import android.app.Application
import com.powerly.shared.AppSetup
import org.koin.core.module.Module

open class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppSetup.start(this, testOverrideModules())
    }

    /** Overridden by `TestApp` to replace bindings with fakes for E2E journeys. */
    protected open fun testOverrideModules(): List<Module> = emptyList()
}
