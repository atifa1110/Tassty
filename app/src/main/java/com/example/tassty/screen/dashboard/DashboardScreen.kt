package com.example.tassty.screen.dashboard

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tassty.component.BottomLevelDestination
import com.example.tassty.component.NavigationBottomBar
import com.example.tassty.navigation.InternalNavHost
import com.example.tassty.navigation.PaymentType
import com.example.tassty.navigation.TasstyNavigationDestination

object HomeDestination : TasstyNavigationDestination {
    override val route: String = "home_destination"
    override val destination: String = "home_destination"
}

object CartDestination : TasstyNavigationDestination {
    override val route: String = "cart_destination"
    override val destination: String = "cart_destination"
}

object ChatDestination : TasstyNavigationDestination {
    override val route: String = "chat_destination"
    override val destination: String = "chat_destination"
}

object ProfileDestination : TasstyNavigationDestination {
    override val route: String = "profile_route"
    override val destination: String = "profile_destination"
}


@Composable
fun DashboardScreen(
    initialRoute: String?,
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory:(String,String, String) -> Unit,
    onNavigateToRecommended:() -> Unit,
    onNavigateToRecommendedMenu:() -> Unit,
    onNavigateToNearbyRestaurant:() -> Unit,
    onNavigateToCollection:() -> Unit,
    onNavigateToFavorite:() -> Unit,
    onNavigateToDetailRest: (String) -> Unit,
    onNavigateToDetailMenu:(String) -> Unit,
    onNavigateToDetailVoucher:(String) -> Unit,
    onNavigateToVoucher:()-> Unit,
    onNavigateToAddress: () -> Unit,
    onNavigateToCard: ()-> Unit,
    onNavigateToOrder: ()-> Unit,
    onNavigateToPayment: (String, String, PaymentType) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMessage:(String) -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToSubscriptions: () -> Unit,
    onNavigateToTerm: () -> Unit
){
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topLevelDestinations = BottomLevelDestination.entries.toTypedArray()

    val startDestinationRoute = when (initialRoute?.lowercase()) {
        "cart" -> CartDestination.route
        "chat" -> ChatDestination.route
        "profile" -> ProfileDestination.route
        else -> HomeDestination.route
    }

    LaunchedEffect(bottomNavController) {
        if (bottomNavController.currentDestination?.route != startDestinationRoute) {
            bottomNavController.navigate(startDestinationRoute) {
                popUpTo(
                    bottomNavController.graph.findStartDestination().id
                ) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }


    Scaffold (
        bottomBar = {
            NavigationBottomBar(
                items = topLevelDestinations,
                currentDestination = currentDestination,
                navController = bottomNavController,
                badgeFavorite = 0
            )
        }
    ) { padding ->
        InternalNavHost(
            modifier = Modifier.padding(padding),
            navController = bottomNavController,
            onNavigateToSearch = onNavigateToSearch,
            onNavigateToDetailRest = onNavigateToDetailRest,
            onNavigateToCategory = onNavigateToCategory,
            onNavigateToRecommended = onNavigateToRecommended,
            onNavigateToRecommendedMenu = onNavigateToRecommendedMenu,
            onNavigateToNearbyRestaurant = onNavigateToNearbyRestaurant,
            onNavigateToCollection = onNavigateToCollection,
            onNavigateToFavorite = onNavigateToFavorite,
            onNavigateToDetailMenu = onNavigateToDetailMenu,
            onNavigateToDetailVoucher = onNavigateToDetailVoucher,
            onNavigateToVoucher = onNavigateToVoucher,
            onNavigateToAddress = onNavigateToAddress,
            onNavigateToCard = onNavigateToCard,
            onNavigateToOrder = onNavigateToOrder,
            onNavigateToPayment = onNavigateToPayment,
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToMessage = onNavigateToMessage,
            onNavigateToEditProfile = onNavigateToEditProfile,
            onNavigateToTerm = onNavigateToTerm,
            onNavigateToSubscriptions = onNavigateToSubscriptions
        )
    }
}