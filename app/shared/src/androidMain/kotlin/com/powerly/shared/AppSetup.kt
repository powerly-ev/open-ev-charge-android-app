package com.powerly.shared

import android.app.Application
import com.powerly.shared.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module

object AppSetup {
    /**
     * Prepares the shared code. Call it from the application's `onCreate`.
     *
     * @param overrides Koin modules that replace definitions of the app.
     */
    fun start(application: Application, overrides: List<Module> = emptyList()) =
        initKoin(overrides) { androidContext(application) }
}
