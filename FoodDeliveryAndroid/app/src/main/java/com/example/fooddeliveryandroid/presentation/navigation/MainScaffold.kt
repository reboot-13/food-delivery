package com.example.fooddeliveryandroid.presentation.navigation

import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fooddeliveryandroid.domain.model.AddressMapSelection
import com.example.fooddeliveryandroid.presentation.address.LocalAddAddressNavigation
import com.example.fooddeliveryandroid.presentation.address.LocalChangeAddressNavigation
import com.example.fooddeliveryandroid.presentation.address.addAddress.AddAddressScreen
import com.example.fooddeliveryandroid.presentation.address.addressForm.AddressFormScreen
import com.example.fooddeliveryandroid.presentation.cart.CartScreen
import com.example.fooddeliveryandroid.presentation.catalog.CatalogScreen
import com.example.fooddeliveryandroid.presentation.navigation.bottomBar.BottomBar
import com.example.fooddeliveryandroid.presentation.navigation.connectionIndicator.ConnectionIndicator
import com.example.fooddeliveryandroid.presentation.order.orderDetails.OrderDetailsScreen
import com.example.fooddeliveryandroid.presentation.order.orders.OrderScreen
import com.example.fooddeliveryandroid.presentation.profile.ProfileScreen


private const val ADDRESS_MAP_SELECTION_KEY = "address_map_selection"
@Composable
fun MainScaffold(
    modifier: Modifier,
    viewModel: MainScaffoldViewModel = hiltViewModel()
) {
    val mainNavController = rememberNavController()
    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val exceptBottomBarScreenRoutes = listOf("order/", "addAddress", "addressForm")

    val showBottomBar = exceptBottomBarScreenRoutes.none { destination ->
        currentRoute?.startsWith(destination) == true
    }

    val connectionStatus by viewModel.connectionState.collectAsStateWithLifecycle()


    Box(modifier = Modifier.fillMaxSize()) {

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomBar(
                        currentRoute = currentRoute,
                        onRouteChange = { route ->
                            mainNavController.navigate(route)
                        }
                    )
                }
            }
        ) { innerPadding ->


//        Нужно для навигации на экран без кучи колбэков при нажатии на кнопку добавление адреса
            CompositionLocalProvider(
                LocalAddAddressNavigation provides {
                    mainNavController.navigate(Screen.AddAddress.route)
                },
                LocalChangeAddressNavigation provides { addressId ->
                    mainNavController.navigate("${Screen.AddressForm.route}/updateAddress/$addressId")
                }
            ) {

                NavHost(
                    navController = mainNavController,
                    startDestination = Screen.Catalog.route,

                    modifier = modifier.padding(
                        start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                        end = innerPadding.calculateEndPadding(LocalLayoutDirection.current)
                    ),
                    //Код для анимации перехода между экранами заказ/корзина/профиль
//                    enterTransition = {
//                        val from = getTabIndex(initialState.destination.route)
//                        val to = getTabIndex(targetState.destination.route)
//                        Log.d("destinations" ,  "from: ${initialState.destination.route}, to: $to")
//                        Log.d("destinations" ,  "from: $from, to: $to")
//                        when {
//                            from == null || to == null -> fadeIn(animationSpec = tween(700))
//                            from == to -> EnterTransition.None
//
//                            to > from -> slideIntoContainer(
//                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
//                                animationSpec = tween(500)
//                            )
//                            else -> slideIntoContainer(
//                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
//                                animationSpec = tween(500)
//                            )
//                        }
//                    },
//                    exitTransition = {
//                        val from = getTabIndex(initialState.destination.route)
//                        val to = getTabIndex(targetState.destination.route)
//                        when {
//                            from == null || to == null -> fadeOut(animationSpec = tween(700))
//                            from == to -> ExitTransition.None
//
//                            to > from -> slideOutOfContainer(
//                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
//                                animationSpec = tween(500)
//                            )
//                            else -> slideOutOfContainer(
//                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
//                                animationSpec = tween(500)
//                            )
//                        }
//                    },
//                    popEnterTransition = {
//                        val from = getTabIndex(initialState.destination.route)
//                        val to = getTabIndex(targetState.destination.route)
//
//                        when {
//                            from == null || to == null ->
//                                fadeIn(animationSpec = tween(700))
//
//                            from == to -> EnterTransition.None
//                            to > from ->
//                                slideIntoContainer(
//                                    AnimatedContentTransitionScope.SlideDirection.Left,
//                                    tween(500)
//                                )
//
//                            else ->
//                                slideIntoContainer(
//                                    AnimatedContentTransitionScope.SlideDirection.Right,
//                                    tween(500)
//                                )
//                        }
//                    },
//
//                    popExitTransition = {
//                        val from = getTabIndex(initialState.destination.route)
//                        val to = getTabIndex(targetState.destination.route)
//
//                        when {
//                            from == null || to == null ->
//                                fadeOut(animationSpec = tween(700))
//
//                            from == to -> ExitTransition.None
//
//                            to > from ->
//                                slideOutOfContainer(
//                                    AnimatedContentTransitionScope.SlideDirection.Left,
//                                    tween(300)
//                                )
//
//                            else ->
//                                slideOutOfContainer(
//                                    AnimatedContentTransitionScope.SlideDirection.Right,
//                                    tween(300)
//                                )
//                        }
//                    }
                ) {
                    composable(Screen.Catalog.route) {
                        CatalogScreen(
                            onNavigateToAuthScreen = {
                                mainNavController.navigate(Screen.Profile.route)
                            }
                        )
                    }
                    composable (Screen.Profile.route) {
                        ProfileScreen(
                            onShowOrders = {
                                mainNavController.navigate(Screen.Orders.route)

                            }
                        )
                    }
                    composable ( Screen.Cart.route ) {
                        CartScreen(
                            onGoToAuthScreen = {
                                mainNavController.navigate(Screen.Profile.route)
                            },
                            onGoToCatalog = {
                                mainNavController.navigate(Screen.Catalog.route)
                            },
                            onShowOrder = { orderId ->
                                mainNavController.navigate(Screen.Order.createRoute(orderId))
                            }
                        )
                    }
                    composable ( Screen.Orders.route ) {
                        OrderScreen(
                            onGoToCatalog = {
                                mainNavController.navigate(Screen.Catalog.route)
                            },
                            onGoBack = {
                                mainNavController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = Screen.Order.route,
                        arguments = listOf(
                            navArgument("orderId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->

                        val orderId =
                            backStackEntry.arguments?.getLong("orderId")
                                ?: return@composable

                        OrderDetailsScreen(
                            orderId = orderId,
                            onGoBack = {
                                mainNavController.popBackStack()
                            }
                        )
                    }

                    composable( route = Screen.AddAddress.route ) { navBackStackEntry ->
                        AddAddressScreen(
                            onEnterManually = {
                                navBackStackEntry.savedStateHandle
                                    .remove<AddressMapSelection>(ADDRESS_MAP_SELECTION_KEY)

                                mainNavController.navigate(route = "${Screen.AddressForm.route}/addAddress")
                            },
                            onContinueToForm = { selection ->
                                navBackStackEntry.savedStateHandle[
                                    ADDRESS_MAP_SELECTION_KEY
                                ] = selection

                                mainNavController.navigate(route = "${Screen.AddressForm.route}/addAddress")
                            }
                        )
                    }

                    composable ( route = "${Screen.AddressForm.route}/addAddress") { navBackStackEntry ->
                        val mapSelection = remember(navBackStackEntry) {
                            mainNavController
                                .previousBackStackEntry
                                ?.savedStateHandle
                                ?.get<AddressMapSelection>(ADDRESS_MAP_SELECTION_KEY)

                        }
                        AddressFormScreen(
                            selection = mapSelection,
                            onBack = {
                                mainNavController.popBackStack()
                            },
                            onAddressSaved = { address->
                                mainNavController.navigate(Screen.Catalog.route)
                            },
                            addressId = null
                        )
                    }

                    composable (route = "${Screen.AddressForm.route}/updateAddress/{addressId}" ) {
                        val addressId = it.arguments
                            ?.getString("addressId")
                            ?.toLongOrNull()
                        AddressFormScreen(
                            addressId = addressId,
                            selection = null,
                            onBack = {
                                mainNavController.popBackStack()
                            },
                            onAddressSaved = { address ->
                                mainNavController.navigate(Screen.Catalog.route)
                            }
                        )
                    }
                }
            }
        }
        ConnectionIndicator(
            isConnected = connectionStatus,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 44.dp)
                .zIndex(1f)
        )
    }
}

//private fun getTabIndex(route: String?): Int? {
//    return when (route) {
//        Screen.Catalog.route -> 0
//        Screen.Cart.route -> 1
//        Screen.Profile.route -> 2
//        else -> null
//    }
//}

