package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WooProduct
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import com.example.ui.AuthScreen
import com.example.ui.CartScreen
import com.example.ui.HomeScreen
import com.example.ui.ShopScreen
import com.example.ui.LuxuryTopBar
import com.example.ui.ProductDetailScreen
import com.example.ui.StoreViewModel
import com.example.ui.SyncSettingsScreen
import com.example.ui.WishlistScreen
import com.example.ui.theme.LuxuryCharcoal
import com.example.ui.theme.LuxuryCrimson
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryLightGray
import com.example.ui.theme.LuxurySand
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

sealed class AppNavigationRoute {
    object MainHub : AppNavigationRoute()
    data class ProductDetail(val product: WooProduct) : AppNavigationRoute()
    object SyncSettings : AppNavigationRoute()
}

@Composable
fun MainAppScreen() {
    val storeViewModel: StoreViewModel = viewModel()
    
    // Simple state-based routing is highly robust and avoids serialization/deep navigation graph errors.
    var currentRoute by remember { mutableStateOf<AppNavigationRoute>(AppNavigationRoute.MainHub) }
    var activeTab by remember { mutableStateOf("home") }

    val cart = storeViewModel.cart.collectAsState().value
    val cartCount = cart.sumOf { it.quantity }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (val route = currentRoute) {
            is AppNavigationRoute.ProductDetail -> {
                ProductDetailScreen(
                    product = route.product,
                    viewModel = storeViewModel,
                    onBackClick = { currentRoute = AppNavigationRoute.MainHub }
                )
            }
            is AppNavigationRoute.SyncSettings -> {
                SyncSettingsScreen(
                    viewModel = storeViewModel,
                    onBackClick = { currentRoute = AppNavigationRoute.MainHub }
                )
            }
            is AppNavigationRoute.MainHub -> {
                Scaffold(
                    topBar = {
                        val barTitle = when (activeTab) {
                            "home" -> "Indian Art Rugs"
                            "shop" -> "The Showroom"
                            "wishlist" -> "My Curated Book"
                            "cart" -> "Shopping Bag"
                            else -> "My Account"
                        }
                        LuxuryTopBar(
                            title = barTitle,
                            onWishlistClick = if (activeTab != "wishlist") {
                                { activeTab = "wishlist" }
                            } else null,
                            onCartClick = if (activeTab != "cart") {
                                { activeTab = "cart" }
                            } else null,
                            cartItemCount = cartCount
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            // 1. Home Tab
                            NavigationBarItem(
                                selected = activeTab == "home",
                                onClick = { activeTab = "home" },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == "home") Icons.Default.Home else Icons.Outlined.Home,
                                        contentDescription = "Home Tab"
                                    )
                                },
                                label = { Text("Home", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryCharcoal,
                                    selectedTextColor = LuxuryCrimson,
                                    indicatorColor = LuxuryGold,
                                    unselectedIconColor = LuxuryGold.copy(alpha = 0.6f),
                                    unselectedTextColor = LuxuryGold.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_home")
                            )

                            // 2. Shop Tab (New Dedicated Shop Page)
                            NavigationBarItem(
                                selected = activeTab == "shop",
                                onClick = { activeTab = "shop" },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == "shop") Icons.Default.ShoppingBag else Icons.Outlined.ShoppingBag,
                                        contentDescription = "Shop Tab"
                                    )
                                },
                                label = { Text("Shop", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryCharcoal,
                                    selectedTextColor = LuxuryCrimson,
                                    indicatorColor = LuxuryGold,
                                    unselectedIconColor = LuxuryGold.copy(alpha = 0.6f),
                                    unselectedTextColor = LuxuryGold.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_shop")
                            )

                            // 3. Wishlist Tab
                            NavigationBarItem(
                                selected = activeTab == "wishlist",
                                onClick = { activeTab = "wishlist" },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == "wishlist") Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Wishlist Tab"
                                    )
                                },
                                label = { Text("Wishlist", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryCharcoal,
                                    selectedTextColor = LuxuryCrimson,
                                    indicatorColor = LuxuryGold,
                                    unselectedIconColor = LuxuryGold.copy(alpha = 0.6f),
                                    unselectedTextColor = LuxuryGold.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_wishlist")
                            )

                            // 4. Cart Tab
                            NavigationBarItem(
                                selected = activeTab == "cart",
                                onClick = { activeTab = "cart" },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == "cart") Icons.Default.ShoppingCart else Icons.Outlined.ShoppingCart,
                                        contentDescription = "Cart Tab"
                                    )
                                },
                                label = { Text("Bag", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryCharcoal,
                                    selectedTextColor = LuxuryCrimson,
                                    indicatorColor = LuxuryGold,
                                    unselectedIconColor = LuxuryGold.copy(alpha = 0.6f),
                                    unselectedTextColor = LuxuryGold.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_cart")
                            )

                            // 5. Account Tab
                            NavigationBarItem(
                                selected = activeTab == "profile",
                                onClick = { activeTab = "profile" },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == "profile") Icons.Default.AccountCircle else Icons.Outlined.AccountCircle,
                                        contentDescription = "Profile Tab"
                                    )
                                },
                                label = { Text("Profile", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryCharcoal,
                                    selectedTextColor = LuxuryCrimson,
                                    indicatorColor = LuxuryGold,
                                    unselectedIconColor = LuxuryGold.copy(alpha = 0.6f),
                                    unselectedTextColor = LuxuryGold.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_profile")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (activeTab) {
                            "home" -> {
                                HomeScreen(
                                    viewModel = storeViewModel,
                                    onProductClick = { product ->
                                        currentRoute = AppNavigationRoute.ProductDetail(product)
                                    },
                                    onNavigateToSync = {
                                        currentRoute = AppNavigationRoute.SyncSettings
                                    }
                                )
                            }
                            "shop" -> {
                                ShopScreen(
                                    viewModel = storeViewModel,
                                    onProductClick = { product ->
                                        currentRoute = AppNavigationRoute.ProductDetail(product)
                                    },
                                    onNavigateToSync = {
                                        currentRoute = AppNavigationRoute.SyncSettings
                                    }
                                )
                            }
                            "wishlist" -> {
                                WishlistScreen(
                                    viewModel = storeViewModel,
                                    onProductClick = { product ->
                                        currentRoute = AppNavigationRoute.ProductDetail(product)
                                    }
                                )
                            }
                            "cart" -> {
                                CartScreen(
                                    viewModel = storeViewModel,
                                    onNavigateHome = { activeTab = "shop" }
                                )
                            }
                            "profile" -> {
                                AuthScreen(
                                    viewModel = storeViewModel,
                                    onNavigateBack = { activeTab = "shop" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
