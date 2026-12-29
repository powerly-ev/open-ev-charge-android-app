package com.powerly.shared

import android.app.Application
import com.powerly.shared.di.initKoin
import org.koin.android.ext.koin.androidContext

object AppSetup {
    /** Prepares the shared code. Call it from the application's `onCreate`. */
    fun start(application: Application) = initKoin { androidContext(application) }
}
