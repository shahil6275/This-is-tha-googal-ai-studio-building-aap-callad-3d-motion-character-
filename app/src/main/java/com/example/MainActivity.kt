package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.auth.AuthScreen
import com.example.ui.carousel.CarouselScreen
import com.example.ui.cart.CartScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.store.DetailScreen
import com.example.ui.store.StoreScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.StoreViewModel
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.ui.navigation.BottomNavigationBar
import com.example.ui.navigation.NavigationRailComponent
import com.example.ui.navigation.NavigationDrawerComponent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF1C1B1F)
                ) {
                    val viewModel: StoreViewModel = viewModel()
                    val navController = rememberNavController()
                    val currentUser by viewModel.currentUser.collectAsState()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    // Determine if we should show the navigation bar/rail/drawer
                    val showNav = currentUser != null && currentRoute in listOf("carousel", "store", "cart", "profile")

                    // Automatically start on Auth screen, then transition to carousel on login
                    val startDestination = if (currentUser == null) "auth" else "carousel"

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val width = maxWidth
                        val isCompact = width < 600.dp
                        val isMedium = width >= 600.dp && width < 840.dp

                        Row(modifier = Modifier.fillMaxSize()) {
                            // Render Sidebar/Rail if authenticated and not compact screen
                            if (showNav && !isCompact) {
                                if (isMedium) {
                                    NavigationRailComponent(
                                        navController = navController,
                                        currentRoute = currentRoute,
                                        viewModel = viewModel
                                    )
                                } else {
                                    // Expanded: Permanent Drawer
                                    NavigationDrawerComponent(
                                        navController = navController,
                                        currentRoute = currentRoute,
                                        viewModel = viewModel,
                                        modifier = Modifier.width(280.dp)
                                    )
                                }
                            }

                            // Main Content Screen Area
                            Scaffold(
                                containerColor = Color(0xFF1C1B1F),
                                bottomBar = {
                                    if (showNav && isCompact) {
                                        BottomNavigationBar(
                                            navController = navController,
                                            currentRoute = currentRoute,
                                            viewModel = viewModel
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { innerPadding ->
                                NavHost(
                                    navController = navController,
                                    startDestination = startDestination,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    // 1. Auth Login Screen
                                    composable("auth") {
                                        AuthScreen(
                                            viewModel = viewModel,
                                            onAuthSuccess = {
                                                navController.navigate("carousel") {
                                                    popUpTo("auth") { inclusive = true }
                                                }
                                            }
                                        )
                                    }

                                    // 2. Animated 3D Figurine Hero Carousel Landing
                                    composable("carousel") {
                                        CarouselScreen(
                                            viewModel = viewModel,
                                            onStartShopping = {
                                                navController.navigate("store")
                                            },
                                            onViewCart = {
                                                navController.navigate("cart")
                                            },
                                            onViewProfile = {
                                                navController.navigate("profile")
                                            },
                                            onViewProductDetail = { productId ->
                                                navController.navigate("detail/$productId")
                                            }
                                        )
                                    }

                                    // 3. Boutique Products Explorer Grid
                                    composable("store") {
                                        StoreScreen(
                                            viewModel = viewModel,
                                            onViewDetail = { productId ->
                                                navController.navigate("detail/$productId")
                                            },
                                            onViewCart = {
                                                navController.navigate("cart")
                                            },
                                            onViewProfile = {
                                                navController.navigate("profile")
                                            },
                                            onBack = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    // 4. Detailed Spec & Review Board for Product
                                    composable(
                                        route = "detail/{productId}",
                                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                                    ) { backStackEntry ->
                                        val productId = backStackEntry.arguments?.getString("productId") ?: ""
                                        DetailScreen(
                                            viewModel = viewModel,
                                            productId = productId,
                                            onBack = {
                                                navController.popBackStack()
                                            },
                                            onViewCart = {
                                                navController.navigate("cart")
                                            }
                                        )
                                    }

                                    // 5. Shopping Bag / Checkout Screen
                                    composable("cart") {
                                        CartScreen(
                                            viewModel = viewModel,
                                            onBack = {
                                                navController.popBackStack()
                                            },
                                            onShopMore = {
                                                navController.navigate("store") {
                                                    popUpTo("carousel") { inclusive = false }
                                                }
                                            }
                                        )
                                    }

                                    // 6. User Account & Security Sync Screen
                                    composable("profile") {
                                        ProfileScreen(
                                            viewModel = viewModel,
                                            onBack = {
                                                navController.popBackStack()
                                            },
                                            onSignOut = {
                                                navController.navigate("auth") {
                                                    popUpTo(0) { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
