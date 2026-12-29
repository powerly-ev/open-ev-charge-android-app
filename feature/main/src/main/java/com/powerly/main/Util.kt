package com.powerly.main

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import com.powerly.logging.AppLog
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.Route
import com.powerly.resources.Res
import com.powerly.resources.account
import com.powerly.resources.cart
import com.powerly.resources.home
import com.powerly.resources.orders
import com.powerly.resources.scan
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal sealed class MainTab(
    val route: Route,
    val title: StringResource,
    val icon: DrawableResource,
) {
    data object Home : MainTab(
        AppRoutes.Navigation.Home,
        Res.string.home,
        Res.drawable.home
    )

    data object Scan : MainTab(
        AppRoutes.Navigation.Scan,
        Res.string.scan,
        Res.drawable.scan
    )

    data object Orders : MainTab(
        AppRoutes.Navigation.Orders(),
        Res.string.orders,
        Res.drawable.cart
    )

    data object Account : MainTab(
        AppRoutes.Navigation.Account,
        Res.string.account,
        Res.drawable.account
    )
}

internal fun Route.isSelected(screen: MainTab): Boolean {
    return this == screen.route || (screen.route == AppRoutes.Navigation.Home
            && this == AppRoutes.Navigation.Home.Map)
}

internal fun NavBackStackEntry?.asMyRoute(): Route? {
    val route = this?.destination?.route.orEmpty()
    return when {
        route.contains("Home.Map") -> AppRoutes.Navigation.Home.Map
        route.contains("Home") -> AppRoutes.Navigation.Home
        route.contains("Scan") -> AppRoutes.Navigation.Scan
        route.contains("Orders") -> this?.toRoute<AppRoutes.Navigation.Orders>()
        route.contains("Account") -> AppRoutes.Navigation.Account
        else -> null
    }
}

internal fun NavHostController.navigateToTab(
    destination: Route,
    current: Route? = null
) {
    AppLog.i("NavigationScreen", "navigateToTab: $destination")
    // don't do anything if the destination is the same
    if (destination == current) return
    // if user at Map screen and tabbed on Home icon, just pop back stack
    else if (destination == AppRoutes.Navigation.Home &&
        current == AppRoutes.Navigation.Home.Map
    ) {
        this.popBackStack()
    } else this.navigate(destination) {
        // Pop up to the start destination of the graph to
        // avoid building up a large stack of destinations
        // on the back stack as users select items
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        // Avoid multiple copies of the same destination when
        // re-selecting the same item
        launchSingleTop = true
        // Restore state when re-selecting a previously selected item
        //restoreState = true
    }
}
