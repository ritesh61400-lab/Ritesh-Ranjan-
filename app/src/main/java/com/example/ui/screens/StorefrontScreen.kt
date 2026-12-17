package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ProductCategory
import com.example.ui.StoreUiState
import com.example.ui.components.CategoryPillsRow
import com.example.ui.components.OffersBannerSection
import com.example.ui.components.ProductCard

@Composable
fun StorefrontScreen(
    uiState: StoreUiState,
    onSelectCategory: (ProductCategory) -> Unit,
    onProductClick: (com.example.model.Product) -> Unit,
    onIncrementProduct: (String) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier
                .fillMaxSize()
                .testTag("storefront_product_grid"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(
                key = "offers_banner",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                OffersBannerSection(
                    offers = uiState.offers,
                    cartTotals = uiState.cartTotals
                )
            }

            item(
                key = "category_pills",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Spacer(modifier = Modifier.height(2.dp))
                    CategoryPillsRow(
                        selectedCategory = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.selectedCategory == ProductCategory.ALL) {
                                "Fresh Supermarket Picks"
                            } else {
                                uiState.selectedCategory.displayName
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${uiState.filteredProducts.size} items",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.filteredProducts.isEmpty()) {
                item(
                    key = "empty_search_state",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = stringResource(R.string.no_products_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.no_products_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onResetFilters,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_filters_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(text = stringResource(R.string.reset_filters))
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredProducts,
                    key = { it.id }
                ) { product ->
                    val qty = uiState.cartQuantities[product.id] ?: 0
                    val ratingSummary = uiState.ratingSummaries[product.id]
                        ?: com.example.model.RatingSummary(0.0, 0)
                    ProductCard(
                        product = product,
                        quantity = qty,
                        ratingSummary = ratingSummary,
                        onCardClick = { onProductClick(product) },
                        onIncrement = { onIncrementProduct(product.id) },
                        onDecrement = { onDecrementProduct(product.id) }
                    )
                }
            }
        }
    }
}
