package com.powerly.shared

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.Route
import com.powerly.ui.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

/** The whole app. Needs `AppSetup.start` first. */
@Composable
fun PowerlyApp(startDestination: Route = AppRoutes.Splash) {
    val viewModel: MainViewModel = koinViewModel()
    val language by remember { viewModel.uiState.languageCode }
    AppTheme(language = language) {
        RootGraph(
            modifier = Modifier
                .systemBarsPadding()
                .imePadding(),
            startDestination = startDestination,
            mainViewModel = viewModel
        )
    }
}
