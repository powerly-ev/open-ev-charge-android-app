package com.powerly.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.powerly.account.presentation.accountDestinations
import com.powerly.navigation.OrderTabs
import com.powerly.core.domain.model.Message
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.DeepLink
import com.powerly.navigation.Route
import com.powerly.main.NavigationScreen
import com.powerly.orders.presentation.SessionsViewModel
import com.powerly.payment.presentation.paymentDestinations
import com.powerly.powersource.details.presentation.powerSourceDestinations
import com.powerly.splash.presentation.splashDestinations
import com.powerly.ui.dialogs.message.ModalMessageDialog
import com.powerly.user.presentation.userDestinations
import com.powerly.vehicles.presentation.vehiclesDestinations
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun RootGraph(
    modifier: Modifier = Modifier,
    startDestination: Route = AppRoutes.Splash,
    mainViewModel: MainViewModel = koinViewModel(),
    sessionsViewModel: SessionsViewModel = koinViewModel(),
    navController: NavHostController = rememberNavController(),
    onNavigationReady: suspend (NavHostController) -> Unit = {}
) {

    val homeTab = remember { mutableStateOf<Route?>(null) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        dialog<AppRoutes.MessageDialog> {
            val message: Message = it.toRoute<AppRoutes.MessageDialog>().asMessage
            ModalMessageDialog(
                message = message,
                onDismiss = { navController.popBackStack() }
            )
        }

        splashDestinations(
            navController = navController
        )

        composable<AppRoutes.Navigation> {
            NavigationScreen(
                uiState = mainViewModel.uiState,
                rootNavController = navController,
                sessionsViewModel = sessionsViewModel,
                homeTab = homeTab
            )
        }

        userDestinations(
            navController = navController
        )

        powerSourceDestinations(
            navController = navController,
            uiState = mainViewModel.uiState,
            openActiveOrders = {
                homeTab.value = AppRoutes.Navigation.Orders(OrderTabs.ACTIVE)
            },
            openCompletedOrders = {
                sessionsViewModel.refreshCompletedOrders()
                homeTab.value = AppRoutes.Navigation.Orders(OrderTabs.HISTORY)
            }
        )

        paymentDestinations(
            navController = navController
        )

        vehiclesDestinations(
            navController = navController
        )

        accountDestinations(
            navController = navController
        )
    }

    LaunchedEffect(navController) { onNavigationReady(navController) }

    // return to the main screen, which opens the station of a deep link
    LaunchedEffect(Unit) {
        DeepLink.powerSourceId.filterNotNull().collect {
            navController.popBackStack(AppRoutes.Navigation, inclusive = false)
        }
    }
}
