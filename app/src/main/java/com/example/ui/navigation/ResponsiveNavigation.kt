package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.viewmodel.StoreViewModel
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandOnPrimary
import com.example.ui.theme.BrandPrimaryContainer
import com.example.ui.theme.BrandOnPrimaryContainer
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandOnSecondary
import com.example.ui.theme.BrandSurface
import com.example.ui.theme.BrandSurfaceVariant
import com.example.ui.theme.BrandOutline

sealed class NavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String
) {
    object Featured : NavDestination("carousel", "Featured", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome, "nav_featured")
    object Store : NavDestination("store", "Shop", Icons.Outlined.Storefront, Icons.Filled.Storefront, "nav_store")
    object Cart : NavDestination("cart", "Bag", Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag, "nav_cart")
    object Profile : NavDestination("profile", "Profile", Icons.Outlined.Person, Icons.Filled.Person, "nav_profile")
}

val destinations = listOf(
    NavDestination.Featured,
    NavDestination.Store,
    NavDestination.Cart,
    NavDestination.Profile
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgedIcon(
    destination: NavDestination,
    isSelected: Boolean,
    cartCount: Int
) {
    val icon = if (isSelected) destination.selectedIcon else destination.icon
    if (destination is NavDestination.Cart && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BrandSecondary,
                    contentColor = BrandOnSecondary,
                    modifier = Modifier.offset(x = 4.dp, y = (-4).dp)
                ) {
                    Text(
                        text = cartCount.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = destination.title,
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = destination.title,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavController,
    currentRoute: String?,
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }

    NavigationBar(
        containerColor = BrandSurface,
        tonalElevation = 8.dp,
        modifier = modifier.testTag("bottom_nav_bar")
    ) {
        destinations.forEach { destination ->
            val isSelected = currentRoute == destination.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != destination.route) {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    BadgedIcon(
                        destination = destination,
                        isSelected = isSelected,
                        cartCount = cartCount
                    )
                },
                label = {
                    Text(
                        text = destination.title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandOnPrimary,
                    unselectedIconColor = Color.LightGray,
                    selectedTextColor = BrandPrimary,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = BrandPrimary
                ),
                modifier = Modifier.testTag(destination.testTag)
            )
        }
    }
}

@Composable
fun NavigationRailComponent(
    navController: NavController,
    currentRoute: String?,
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }

    NavigationRail(
        containerColor = BrandSurface,
        header = {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(BrandPrimaryContainer, CircleShape)
                    .border(1.dp, BrandPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "B",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = BrandOnPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        },
        modifier = modifier.testTag("nav_rail")
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            destinations.forEach { destination ->
                val isSelected = currentRoute == destination.route
                NavigationRailItem(
                    selected = isSelected,
                    onClick = {
                        if (currentRoute != destination.route) {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        BadgedIcon(
                            destination = destination,
                            isSelected = isSelected,
                            cartCount = cartCount
                        )
                    },
                    label = {
                        Text(
                            text = destination.title,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = BrandOnPrimary,
                        unselectedIconColor = Color.LightGray,
                        selectedTextColor = BrandPrimary,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BrandPrimary
                    ),
                    modifier = Modifier.testTag(destination.testTag)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun NavigationDrawerComponent(
    navController: NavController,
    currentRoute: String?,
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }

    PermanentDrawerSheet(
        drawerContainerColor = BrandSurface,
        drawerContentColor = Color.White,
        modifier = modifier
            .testTag("nav_drawer")
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = BrandOutline,
                    start = Offset(size.width - strokeWidth / 2, 0f),
                    end = Offset(size.width - strokeWidth / 2, size.height),
                    strokeWidth = strokeWidth
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(BrandPrimaryContainer, CircleShape)
                        .border(1.dp, BrandPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "B",
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = BrandOnPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "BUDGETBAZAR",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = BrandPrimary
                    )
                    Text(
                        text = "Premium Figures",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                destinations.forEach { destination ->
                    val isSelected = currentRoute == destination.route
                    NavigationDrawerItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != destination.route) {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            BadgedIcon(
                                destination = destination,
                                isSelected = isSelected,
                                cartCount = cartCount
                            )
                        },
                        label = {
                            Text(
                                text = destination.title.uppercase(),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontSize = 12.sp
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedIconColor = BrandOnPrimary,
                            unselectedIconColor = Color.LightGray,
                            selectedTextColor = BrandPrimary,
                            unselectedTextColor = Color.Gray,
                            unselectedContainerColor = Color.Transparent,
                            selectedContainerColor = BrandPrimary
                        ),
                        modifier = Modifier.testTag(destination.testTag)
                    )
                }
            }

            val user by viewModel.currentUser.collectAsState()
            user?.let {
                HorizontalDivider(color = BrandOutline, modifier = Modifier.padding(vertical = 16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(BrandSurfaceVariant, CircleShape)
                            .border(1.dp, BrandSecondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ((it.displayName ?: "Anonymous").firstOrNull() ?: 'U').uppercaseChar().toString(),
                            fontWeight = FontWeight.Bold,
                            color = BrandSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = it.displayName ?: "Anonymous Collector",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (it.uid == "local_guest_user") "Guest Account" else "Premium Member",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandSecondary
                        )
                    }
                }
            }
        }
    }
}
