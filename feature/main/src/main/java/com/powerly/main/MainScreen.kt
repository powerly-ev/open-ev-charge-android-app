package com.powerly.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.powerly.logging.AppLog
import com.powerly.navigation.AppRoutes
import com.powerly.navigation.Route
import com.powerly.orders.presentation.SessionsViewModel
import com.powerly.ui.HomeUiState
import com.powerly.ui.screen.CenteredScreen
import com.powerly.ui.screen.WideScreenPreviews
import com.powerly.ui.screen.isMediumWindow
import com.powerly.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun NavigationScreenPreview() {
    AppTheme {
        MainTabs(
            atSide = false,
            navController = rememberNavController(),
            isLoggedIn = { true }
        )
    }
}

@WideScreenPreviews
@Composable
private fun NavigationScreenWidePreview() {
    AppTheme {
        Row {
            MainTabs(
                atSide = true,
                navController = rememberNavController(),
                isLoggedIn = { true }
            )
            CenteredScreen(Modifier.weight(1f)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.White)
                )
            }
        }
    }
}

private const val TAG = "NavigationScreen"

@Composable
fun NavigationScreen(
    uiState: HomeUiState,
    sessionsViewModel: SessionsViewModel,
    homeTab: MutableState<Route?>,
    rootNavController: NavHostController,
) {
    val innerNavController = rememberNavController()
    val tabsAtSide = isMediumWindow()

    LaunchedEffect(Unit) {
        snapshotFlow { homeTab.value }.collect { route ->
            if (route != null) {
                val currentTab = innerNavController.currentBackStackEntry?.asMyRoute()
                AppLog.v(TAG, "new-homeTab = $route, currentTab = $currentTab")
                innerNavController.navigateToTab(route, currentTab)
                // if this value non null, it gonna make repetitive navigation
                // for each time user navigate to home tab
                homeTab.value = null
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (tabsAtSide.not()) MainTabs(
                atSide = false,
                navController = innerNavController,
                isLoggedIn = { uiState.isLoggedIn.value }
            )
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            if (tabsAtSide) MainTabs(
                atSide = true,
                navController = innerNavController,
                isLoggedIn = { uiState.isLoggedIn.value }
            )
            Box(Modifier.weight(1f)) {
                MainGraph(
                    tab = AppRoutes.Navigation.Home,
                    uiState = uiState,
                    sessionsViewModel = sessionsViewModel,
                    rootNavController = rootNavController,
                    innerNavController = innerNavController,
                )
            }
        }
    }
}


/** The tabs, in a bar at the bottom or at the side of the screen. */
@Composable
private fun MainTabs(
    atSide: Boolean,
    isLoggedIn: () -> Boolean,
    navController: NavHostController
) {
    val screens = mutableListOf(
        MainTab.Home,
        MainTab.Scan,
        MainTab.Account
    )
    if (isLoggedIn()) screens.add(2, MainTab.Orders)
    var currentRoute by remember { mutableStateOf(MainTab.Home.route) }

    LaunchedEffect(Unit) {
        navController.currentBackStackEntryFlow.collect { stackEntryState ->
            stackEntryState.asMyRoute()?.let { route ->
                AppLog.v(TAG, "currentRoute = $route")
                currentRoute = route
            }
        }
    }

    val onClick: (MainTab) -> Unit = { tab ->
        navController.navigateToTab(
            destination = tab.route,
            current = currentRoute
        )
    }

    if (atSide) NavigationRail(containerColor = Color.White) {
        Spacer(Modifier.height(8.dp))
        screens.forEach { screen ->
            NavigationRailItem(
                selected = currentRoute.isSelected(screen),
                onClick = { onClick(screen) },
                label = { TabLabel(screen) },
                icon = { TabIcon(screen) },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = Color.White,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.secondary,
                    unselectedTextColor = MaterialTheme.colorScheme.secondary
                )
            )
        }
    } else Box(Modifier.background(color = MaterialTheme.colorScheme.background)) {
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 5.dp,
            modifier = Modifier.clip(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomEnd = 0.dp,
                    bottomStart = 0.dp
                )
            )
        ) {
            screens.forEach { screen ->
                NavigationBarItem(
                    selected = currentRoute.isSelected(screen),
                    onClick = { onClick(screen) },
                    label = { TabLabel(screen) },
                    icon = { TabIcon(screen) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.White,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary
                    )
                )
            }
        }
    }
}

@Composable
private fun TabLabel(tab: MainTab) {
    Text(
        text = stringResource(tab.title),
        style = MaterialTheme.typography.bodySmall,
        fontSize = 11.sp
    )
}

@Composable
private fun TabIcon(tab: MainTab) {
    Icon(
        painter = painterResource(tab.icon),
        contentDescription = null,
        modifier = Modifier
            .padding(top = 4.dp, end = 4.dp)
            .size(24.dp)
    )
}
