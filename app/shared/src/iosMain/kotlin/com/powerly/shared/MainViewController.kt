package com.powerly.shared

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController(
    configure = {
        // App already makes room for the keyboard
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) { PowerlyApp() }
