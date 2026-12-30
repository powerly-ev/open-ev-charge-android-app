package com.powerly

import androidx.compose.ui.window.ComposeViewport
import com.powerly.shared.PowerlyApp
import com.powerly.shared.AppSetup

fun main() {
    AppSetup.start()
    ComposeViewport {
        PowerlyApp()
    }
}
