package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RatingSummary
import com.example.model.StoreTab
import com.example.ui.StoreViewModel
import com.example.ui.components.CheckoutModal
import com.example.ui.components.OrderConfirmationDialog
import com.example.ui.components.ProductDetailsModal
import com.example.ui.components.SlideOverCartDrawer
import com.example.ui.components.StoreHeader
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.DevSuperMarketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevSuperMarketTheme {
                DevSuperMarketApp()
            }
        }
    }
}

@Composable
fun DevSuperMarketApp(
    viewModel: StoreViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    StoreHeader(
                        searchQuery = uiState.searchQuery,
                        cartItemCount = uiState.cartTotals.totalItems,
                        showSearchBar = uiState.activeTab == StoreTab.STORE,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onCartClick = viewModel::openCart,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            StoreTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                val ordersBadgeCount = if (tab == StoreTab.MY_ORDERS) uiState.orders.size else 0
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name}"),
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            badgeCount = ordersBadgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            StoreTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                val ordersBadgeCount = if (tab == StoreTab.MY_ORDERS) uiState.orders.size else 0
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_rail_${tab.name}"),
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            badgeCount = ordersBadgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (uiState.activeTab) {
                            StoreTab.STORE -> StorefrontScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectCategory,
                                onProductClick = viewModel::openProductDetails,
                                onIncrementProduct = viewModel::incrementProduct,
                                onDecrementProduct = viewModel::decrementProduct,
                                onResetFilters = viewModel::resetFilters
                            )
                            StoreTab.UPDATES -> UpdatesScreen(
                                posts = uiState.storePosts,
                                onToggleLike = viewModel::togglePostLike,
                                onBackToStore = { viewModel.selectTab(StoreTab.STORE) }
                            )
                            StoreTab.MY_ORDERS -> MyOrdersScreen(
                                orders = uiState.orders,
                                onStartShopping = { viewModel.selectTab(StoreTab.STORE) }
                            )
                            StoreTab.ADMIN -> AdminScreen(
                                uiState = uiState,
                                onUnlockAdmin = viewModel::unlockAdmin,
                                onClearPinError = viewModel::clearAdminPinError,
                                onLockAdmin = viewModel::lockAdmin,
                                onSaveProduct = viewModel::saveProduct,
                                onToggleProductStock = viewModel::toggleProductStock,
                                onDeleteProduct = viewModel::deleteProduct,
                                onSaveOffer = viewModel::saveOffer,
                                onToggleOfferActive = viewModel::toggleOfferActive,
                                onDeleteOffer = viewModel::deleteOffer,
                                onCreatePost = viewModel::createPost,
                                onDeletePost = viewModel::deletePost,
                                onUpdateOrderStatus = viewModel::updateOrderStatus,
                                onChangePin = viewModel::changeAdminPin,
                                onResetSampleData = viewModel::resetToDefaultSampleData,
                                onShowStorageAlert = viewModel::showStorageAlert,
                                onDismissStorageAlert = viewModel::dismissStorageAlert,
                                onReturnToStore = { viewModel.selectTab(StoreTab.STORE) }
                            )
                        }
                    }
                }
            }

            // Product Details & Reviews Modal
            uiState.selectedProductForDetails?.let { selectedProduct ->
                val summary = uiState.ratingSummaries[selectedProduct.id] ?: RatingSummary(0.0, 0)
                val productReviews = uiState.reviewsByProduct[selectedProduct.id].orEmpty()
                val qty = uiState.cartQuantities[selectedProduct.id] ?: 0
                ProductDetailsModal(
                    product = selectedProduct,
                    quantity = qty,
                    ratingSummary = summary,
                    reviews = productReviews,
                    onIncrement = { viewModel.incrementProduct(selectedProduct.id) },
                    onDecrement = { viewModel.decrementProduct(selectedProduct.id) },
                    onSubmitReview = { name, rating, comment ->
                        viewModel.submitReview(selectedProduct.id, name, rating, comment)
                    },
                    onDismiss = viewModel::closeProductDetails
                )
            }

            // Slide-over Cart Drawer
            SlideOverCartDrawer(
                visible = uiState.isCartOpen,
                products = uiState.allProducts,
                cartQuantities = uiState.cartQuantities,
                cartTotals = uiState.cartTotals,
                onIncrement = viewModel::incrementProduct,
                onDecrement = viewModel::decrementProduct,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = viewModel::clearCart,
                onProceedToCheckout = viewModel::openCheckout,
                onDismiss = viewModel::closeCart
            )

            // Checkout Modal
            if (uiState.isCheckoutOpen) {
                CheckoutModal(
                    cartTotals = uiState.cartTotals,
                    onDismiss = viewModel::closeCheckout,
                    onSubmitOrder = viewModel::placeOrder
                )
            }

            // Order Confirmation Summary
            uiState.confirmedOrder?.let { order ->
                OrderConfirmationDialog(
                    order = order,
                    onViewOrders = { viewModel.dismissOrderConfirmation(navigateToOrders = true) },
                    onContinueShopping = { viewModel.dismissOrderConfirmation(navigateToOrders = false) }
                )
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: StoreTab,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = tabIcon(tab, selected)
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}

private fun tabIcon(tab: StoreTab, selected: Boolean): ImageVector = when (tab) {
    StoreTab.STORE -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
    StoreTab.UPDATES -> if (selected) Icons.Rounded.Campaign else Icons.Outlined.Campaign
    StoreTab.MY_ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    StoreTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}
