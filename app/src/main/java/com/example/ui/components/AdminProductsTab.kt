package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ImageCompressionHelper
import com.example.data.ImagePickResult
import com.example.model.Product
import com.example.model.ProductCategory
import kotlinx.coroutines.launch

@Composable
fun AdminProductsTab(
    products: List<Product>,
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
    onToggleStock: (String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onShowStorageAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editingProductId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingProduct = products.firstOrNull { it.id == editingProductId }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDeleteProduct = products.firstOrNull { it.id == pendingDeleteId }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Catalog (${products.size} items)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    editingProductId = null
                    showEditor = true
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_add_product_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Product")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                AdaptiveStoreImage(
                                    imageUrl = product.imageUrl,
                                    contentDescription = product.name,
                                    modifier = Modifier.fillMaxSize(),
                                    fallbackComposable = { ProductFallbackIconView(product = product) }
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.category.displayName} • ${product.unit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "₹${product.sellingPriceInr} (MRP ₹${product.mrpInr})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = {
                                    editingProductId = product.id
                                    showEditor = true
                                },
                                modifier = Modifier.testTag("admin_edit_product_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit ${product.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = { pendingDeleteId = product.id },
                                modifier = Modifier.testTag("admin_delete_product_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${product.name}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (product.inStock) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                }
                            ) {
                                Text(
                                    text = if (product.inStock) "In Stock" else "Out of Stock",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (product.inStock) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (product.inStock) "Available" else "Unavailable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Switch(
                                    checked = product.inStock,
                                    onCheckedChange = { onToggleStock(product.id) },
                                    modifier = Modifier.testTag("admin_stock_switch_${product.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProductEditorDialog(
            existing = editingProduct,
            onDismiss = { showEditor = false },
            onShowStorageAlert = onShowStorageAlert,
            onSave = { name, category, unit, mrp, selling, imageUrl, inStock ->
                val ok = onSaveProduct(
                    editingProduct?.id,
                    name,
                    category,
                    unit,
                    mrp,
                    selling,
                    imageUrl,
                    inStock
                )
                if (ok) {
                    showEditor = false
                }
            }
        )
    }

    if (pendingDeleteProduct != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Delete Product?") },
            text = {
                Text("Remove \"${pendingDeleteProduct.name}\" from the store catalog? This will also remove it from any active basket.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(pendingDeleteProduct.id)
                        pendingDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorDialog(
    existing: Product?,
    onDismiss: () -> Unit,
    onShowStorageAlert: (String) -> Unit,
    onSave: (
        name: String,
        category: ProductCategory,
        unit: String,
        mrpInr: Int,
        sellingPriceInr: Int,
        imageUrl: String?,
        inStock: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val editableCategories = ProductCategory.entries.filter { it != ProductCategory.ALL }

    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var category by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.category ?: ProductCategory.FRUITS_VEGETABLES)
    }
    var categoryMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var unit by rememberSaveable(existing?.id) { mutableStateOf(existing?.unit ?: "") }
    var mrpText by rememberSaveable(existing?.id) { mutableStateOf(existing?.mrpInr?.toString() ?: "") }
    var sellingText by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.sellingPriceInr?.toString() ?: "")
    }
    var imageUrl by rememberSaveable(existing?.id) { mutableStateOf(existing?.imageUrl ?: "") }
    var inStock by rememberSaveable(existing?.id) { mutableStateOf(existing?.inStock ?: true) }
    var uploadStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadStatus = "Compressing photo…"
            scope.launch {
                when (val result = ImageCompressionHelper.compressUriToDataUri(context, uri)) {
                    is ImagePickResult.Success -> {
                        imageUrl = result.dataUri
                        uploadStatus = "Uploaded photo (${result.sizeKb} KB compressed)"
                    }
                    is ImagePickResult.TooLargeOrFailed -> {
                        uploadStatus = null
                        onShowStorageAlert(result.message)
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existing == null) "Add Product" else "Edit Product",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        formError = null
                    },
                    label = { Text("Product Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = categoryMenuExpanded,
                    onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        editableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    category = cat
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = unit,
                    onValueChange = {
                        unit = it
                        formError = null
                    },
                    label = { Text("Unit / Weight (e.g., 1 kg, 500 ml)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = mrpText,
                        onValueChange = { raw ->
                            mrpText = raw.filter { it.isDigit() }
                            formError = null
                        },
                        label = { Text("MRP (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sellingText,
                        onValueChange = { raw ->
                            sellingText = raw.filter { it.isDigit() }
                            formError = null
                        },
                        label = { Text("Selling Price (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = if (imageUrl.startsWith("data:image/")) "(Local uploaded image ready)" else imageUrl,
                    onValueChange = {
                        imageUrl = it
                        uploadStatus = null
                    },
                    label = { Text("Image URL (or upload below)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_upload_product_image"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload Photo")
                    }
                    if (imageUrl.isNotBlank()) {
                        TextButton(
                            onClick = {
                                imageUrl = ""
                                uploadStatus = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Clear Photo")
                        }
                    }
                }

                uploadStatus?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In Stock", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = inStock, onCheckedChange = { inStock = it })
                }

                formError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        val mrp = mrpText.toIntOrNull() ?: 0
                        val selling = sellingText.toIntOrNull() ?: 0
                        when {
                            name.trim().length < 2 -> formError = "Enter a valid product name."
                            unit.trim().isEmpty() -> formError = "Enter product unit/weight."
                            selling <= 0 -> formError = "Selling price must be greater than ₹0."
                            mrp < selling -> formError = "MRP must be greater than or equal to selling price."
                            else -> onSave(name, category, unit, mrp, selling, imageUrl, inStock)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("admin_save_product_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (existing == null) "Create Product" else "Save Changes")
                }
            }
        }
    }
}
