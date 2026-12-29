package com.powerly.splash.presentation.update

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import com.powerly.resources.Res
import com.powerly.resources.app_name
import com.powerly.splash.presentation.SplashViewModel
import com.powerly.ui.dialogs.MyScreenBottomSheet
import com.powerly.ui.util.BackHandler
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun UpdateAppDialog(
    viewModel: SplashViewModel = koinViewModel()
) {
    val uriHandler = LocalUriHandler.current
    // The app version string
    val appVersion = stringResource(Res.string.app_name) + " " + viewModel.appVersion

    BackHandler { }

    /**
     * Function to open the app link in app store
     */
    fun updateApp() {
        val appLink = viewModel.appLink
        uriHandler.openUri(appLink)
    }


    MyScreenBottomSheet(
        dismissOnBackPress = false,
        onDismiss = { }
    ) {
        UpdateAppScreenContent(
            appVersion = appVersion,
            onUpdate = ::updateApp
        )
    }
}
