package com.powerly.shared

import com.powerly.shared.di.initKoin

object AppSetup {
    /** Prepares the shared code. Call it once, before showing [App]. */
    fun start() = initKoin()
}
