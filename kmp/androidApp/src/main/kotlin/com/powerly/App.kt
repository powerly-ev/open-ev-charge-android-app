package com.powerly

import android.app.Application
import com.powerly.shared.AppSetup

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppSetup.start(this)
    }
}
