package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EggAlt
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFallbackKind
import com.example.model.RatingSummary
import java.util.Locale

@Composable
fun ProductCard(
    product: Product,
    quantity: Int,
    ratingSummary: RatingSummary,
    onCardClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Product photo with clean fallback icon and discount / stock badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.18f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(categoryBackdropColor(product.category))
            ) {
                AdaptiveStoreImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    fallbackComposable = { ProductFallbackIconView(product = product) }
                )

                if (!product.inStock) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = "Out of Stock",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else if (product.discountPercent > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .testTag("discount_badge_${product.id}"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Unit / weight pill + Star rating badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = product.unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.testTag("product_rating_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (ratingSummary.reviewCount > 0) {
                            String.format(Locale.US, "%.1f", ratingSummary.averageRating)
                        } else {
                            "New"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    if (ratingSummary.reviewCount > 0) {
                        Text(
                            text = "(${ratingSummary.reviewCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Product title
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Pricing row (Selling Price + Strikethrough MRP)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "₹${product.sellingPriceInr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (product.mrpInr > product.sellingPriceInr) {
                    Text(
                        text = "₹${product.mrpInr}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = TextDecoration.LineThrough
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Add button -> (- / qty / +) Stepper
            if (!product.inStock) {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("out_of_stock_button_${product.id}"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Out of Stock",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                AnimatedContent(
                    targetState = quantity > 0,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "add_stepper_transition"
                ) { inCart ->
                    if (!inCart) {
                        OutlinedButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("add_button_${product.id}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.add_to_cart),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("quantity_stepper_${product.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier.testTag("decrement_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.decrease_qty),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("qty_text_${product.id}")
                            )

                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.testTag("increment_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.increase_qty),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductFallbackIconView(
    product: Product,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(product.category)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(categoryBackdropColor(product.category)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIconFor(product.fallbackKind),
                contentDescription = product.name,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun categoryBackdropColor(category: ProductCategory): Color = when (category) {
    ProductCategory.FRUITS_VEGETABLES -> Color(0xFFE7F6EC)
    ProductCategory.DAIRY_BAKERY -> Color(0xFFFFF4E3)
    ProductCategory.GRAINS_STAPLES -> Color(0xFFF3EFE6)
    ProductCategory.SNACKS_BEVERAGES -> Color(0xFFFFECE3)
    ProductCategory.HOUSEHOLD_ESSENTIALS -> Color(0xFFE6F2FA)
    ProductCategory.ALL -> MaterialTheme.colorScheme.surfaceVariant
}

private fun categoryAccentColor(category: ProductCategory): Color = when (category) {
    ProductCategory.FRUITS_VEGETABLES -> Color(0xFF06804D)
    ProductCategory.DAIRY_BAKERY -> Color(0xFFD97706)
    ProductCategory.GRAINS_STAPLES -> Color(0xFF8D5B26)
    ProductCategory.SNACKS_BEVERAGES -> Color(0xFFE06410)
    ProductCategory.HOUSEHOLD_ESSENTIALS -> Color(0xFF1D6FA5)
    ProductCategory.ALL -> Color(0xFF06804D)
}

private fun fallbackIconFor(kind: ProductFallbackKind): ImageVector = when (kind) {
    ProductFallbackKind.FRUIT -> Icons.Rounded.Spa
    ProductFallbackKind.VEGETABLE -> Icons.Rounded.Eco
    ProductFallbackKind.MILK -> Icons.Rounded.LocalDrink
    ProductFallbackKind.BUTTER_PANEER -> Icons.Rounded.EggAlt
    ProductFallbackKind.BREAD -> Icons.Rounded.BakeryDining
    ProductFallbackKind.RICE_GRAIN -> Icons.Rounded.RiceBowl
    ProductFallbackKind.ATTA_FLOUR -> Icons.Rounded.Grain
    ProductFallbackKind.DAL_LENTIL -> Icons.Rounded.Grain
    ProductFallbackKind.OIL -> Icons.Rounded.WaterDrop
    ProductFallbackKind.TEA_COFFEE -> Icons.Rounded.Coffee
    ProductFallbackKind.SNACKS_BISCUITS -> Icons.Rounded.Cookie
    ProductFallbackKind.DETERGENT -> Icons.Rounded.CleaningServices
    ProductFallbackKind.CLEANING -> Icons.Rounded.Sanitizer
    else -> Icons.Rounded.LocalGroceryStore
}
