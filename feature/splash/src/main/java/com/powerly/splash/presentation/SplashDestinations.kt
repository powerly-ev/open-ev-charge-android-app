package com.powerly.splash.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import com.powerly.navigation.AppRoutes
import com.powerly.splash.presentation.update.UpdateAppDialog
import com.powerly.ui.util.rememberAppActions

fun NavGraphBuilder.splashDestinations(
    navController: NavHostController
) {
    composable<AppRoutes.Splash> {
        val appActions = rememberAppActions()
        SplashScreen(
            openWelcomeScreen = {
                navController.navigate(AppRoutes.User.Welcome) {
                    popUpTo(AppRoutes.Splash) {
                        inclusive = true
                    }
                }
            },
            openHomeScreen = {
                navController.navigate(AppRoutes.Navigation) {
                    popUpTo(AppRoutes.Splash) {
                        inclusive = true
                    }
                }
            },
            openAppUpdate = { navController.navigate(AppRoutes.Splash.UpdateApp) },
            onClose = appActions.close
        )
    }

    dialog<AppRoutes.Splash.UpdateApp> {
        UpdateAppDialog()
    }
}
