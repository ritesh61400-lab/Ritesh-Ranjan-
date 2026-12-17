package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.OrderStatus
import com.example.model.ProductCategory
import com.example.ui.StoreUiState
import com.example.ui.components.AdminOffersTab
import com.example.ui.components.AdminOrdersTab
import com.example.ui.components.AdminPostsTab
import com.example.ui.components.AdminProductsTab
import com.example.ui.components.AdminSettingsTab

enum class AdminSubTab(val label: String) {
    PRODUCTS("Products"),
    OFFERS("Offers"),
    POSTS("Posts"),
    ORDERS("Orders"),
    SETTINGS("Settings")
}

@Composable
fun AdminScreen(
    uiState: StoreUiState,
    onUnlockAdmin: (String) -> Unit,
    onClearPinError: () -> Unit,
    onLockAdmin: () -> Unit,
    onSaveProduct: (
        editingId: String?,
        name: String,
        category: ProductCategory,
        unit: String,
        mrpInr: Int,
        sellingPriceInr: Int,
        imageUrl: String?,
        inStock: Boolean
    ) -> Boolean,
    onToggleProductStock: (String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveOffer: (
        editingOfferId: String?,
        tag: String,
        title: String,
        subtitle: String,
        highlightAmountInr: Int,
        isActive: Boolean
    ) -> Unit,
    onToggleOfferActive: (String) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onCreatePost: (tag: String, title: String, caption: String, imageUrl: String?) -> Boolean,
    onDeletePost: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, newStatus: OrderStatus) -> Unit,
    onChangePin: (currentPin: String, newPin: String, confirmPin: String) -> Result<String>,
    onResetSampleData: () -> Unit,
    onShowStorageAlert: (String) -> Unit,
    onDismissStorageAlert: () -> Unit,
    onReturnToStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onReturnToStore)

    if (!uiState.isAdminUnlocked) {
        AdminPinLockGate(
            pinError = uiState.adminPinError,
            onPinChanged = onClearPinError,
            onUnlock = onUnlockAdmin,
            modifier = modifier
        )
    } else {
        var selectedSubTab by rememberSaveable { mutableStateOf(AdminSubTab.PRODUCTS) }

        Column(
            modifier = modifier
                .fillMaxSize()
                .testTag("admin_console_screen")
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Store Admin Console",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Manage products, offers, posts, orders & PIN",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        TextButton(
                            onClick = onLockAdmin,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Lock")
                        }
                    }

                    ScrollableTabRow(
                        selectedTabIndex = selectedSubTab.ordinal,
                        containerColor = MaterialTheme.colorScheme.surface,
                        edgePadding = 12.dp
                    ) {
                        AdminSubTab.entries.forEach { tab ->
                            Tab(
                                selected = selectedSubTab == tab,
                                onClick = { selectedSubTab = tab },
                                modifier = Modifier.testTag("admin_subtab_${tab.name}"),
                                text = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selectedSubTab == tab) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Medium
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                ) {
                    when (selectedSubTab) {
                        AdminSubTab.PRODUCTS -> AdminProductsTab(
                            products = uiState.allProducts,
                            onSaveProduct = onSaveProduct,
                            onToggleStock = onToggleProductStock,
                            onDeleteProduct = onDeleteProduct,
                            onShowStorageAlert = onShowStorageAlert
                        )
                        AdminSubTab.OFFERS -> AdminOffersTab(
                            offers = uiState.offers,
                            onSaveOffer = onSaveOffer,
                            onToggleOfferActive = onToggleOfferActive,
                            onDeleteOffer = onDeleteOffer
                        )
                        AdminSubTab.POSTS -> AdminPostsTab(
                            posts = uiState.storePosts,
                            onCreatePost = onCreatePost,
                            onDeletePost = onDeletePost,
                            onShowStorageAlert = onShowStorageAlert
                        )
                        AdminSubTab.ORDERS -> AdminOrdersTab(
                            orders = uiState.orders,
                            onUpdateStatus = onUpdateOrderStatus
                        )
                        AdminSubTab.SETTINGS -> AdminSettingsTab(
                            onChangePin = onChangePin,
                            onResetSampleData = onResetSampleData
                        )
                    }
                }
            }
        }
    }

    uiState.storageAlertMessage?.let { alertMsg ->
        AlertDialog(
            onDismissRequest = onDismissStorageAlert,
            title = { Text("Storage Notice") },
            text = { Text(alertMsg) },
            confirmButton = {
                Button(onClick = onDismissStorageAlert) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun AdminPinLockGate(
    pinError: String?,
    onPinChanged: () -> Unit,
    onUnlock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pinInput by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("admin_pin_gate"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Admin Access",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Enter your Admin PIN to manage catalog, offers, posts, and orders (default: 1234).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw ->
                        pinInput = raw.filter { it.isDigit() }.take(8)
                        if (pinError != null) onPinChanged()
                    },
                    label = { Text("Admin PIN") },
                    placeholder = { Text("••••") },
                    isError = pinError != null,
                    supportingText = pinError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onUnlock(pinInput) }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = { onUnlock(pinInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("admin_unlock_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock Admin")
                }
            }
        }
    }
}
