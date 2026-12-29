package com.powerly

import android.content.Intent
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.Route

/** The screen the app starts at, passed in the intent of [MainActivity]. */
object MainScreen {
    private const val MAIN_DESTINATION = "main_destination"

    /** The screen set in the intent, or the splash when none is set. */
    fun Intent.getMainDestination(): Route {
        val extra = getStringExtra(MAIN_DESTINATION)
        removeExtra(MAIN_DESTINATION)
        return when (extra) {
            Destination.HOME.name -> AppRoutes.Navigation
            Destination.WELCOME.name -> AppRoutes.User
            else -> AppRoutes.Splash
        }
    }

    fun Intent.setMainScreenHome() {
        putExtra(MAIN_DESTINATION, Destination.HOME.name)
    }

    fun Intent.setMainScreenWelcome() {
        putExtra(MAIN_DESTINATION, Destination.WELCOME.name)
    }

    private enum class Destination {
        HOME,
        WELCOME
    }
}
