package com.powerly

import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.bindToBrowserNavigation
import com.powerly.shared.PowerlyApp
import com.powerly.shared.AppSetup
import kotlinx.coroutines.flow.first

fun main() {
    AppSetup.start()
    ComposeViewport {
        PowerlyApp(onNavigationReady = { it.showInBrowser() })
    }
}

/** Shows the current screen in the browser's address, and connects the Back and Forward buttons. */
@OptIn(ExperimentalBrowserHistoryApi::class)
private suspend fun NavController.showInBrowser() {
    // starts after the splash, so Back doesn't return to it
    currentBackStackEntryFlow.first { it.screenName().startsWith("splash").not() }
    bindToBrowserNavigation { "#" + it.screenName() }
}

/** The name of a screen without its arguments, ex: `powersource/details`. */
private fun NavBackStackEntry.screenName(): String = destination.route.orEmpty()
    .substringBefore('/')
    .substringBefore('?')
    .substringAfter("AppRoutes.")
    .replace('.', '/')
    .lowercase()
