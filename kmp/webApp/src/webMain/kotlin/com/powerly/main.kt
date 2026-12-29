package com.powerly

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.powerly.shared.App
import com.powerly.shared.AppSetup

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    AppSetup.start()
    ComposeViewport {
        App()
    }
}
