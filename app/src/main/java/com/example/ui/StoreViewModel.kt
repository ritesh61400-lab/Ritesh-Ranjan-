package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import com.example.data.StoreCatalog
import com.example.data.StoreStorage
import com.example.model.CartTotals
import com.example.model.GroceryOrder
import com.example.model.OfferPromo
import com.example.model.OrderItemSnapshot
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductReview
import com.example.model.RatingSummary
import com.example.model.StorePost
import com.example.model.StoreTab
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class StoreUiState(
    val activeTab: StoreTab = StoreTab.STORE,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val allProducts: List<Product> = StoreCatalog.products,
    val filteredProducts: List<Product> = StoreCatalog.products,
    val offers: List<OfferPromo> = StoreCatalog.activeOffers,
    val cartQuantities: Map<String, Int> = emptyMap(),
    val cartTotals: CartTotals = CartTotals(),
    val orders: List<GroceryOrder> = emptyList(),
    val reviewsByProduct: Map<String, List<ProductReview>> = emptyMap(),
    val ratingSummaries: Map<String, RatingSummary> = emptyMap(),
    val storePosts: List<StorePost> = StoreCatalog.initialPosts,
    val isCartOpen: Boolean = false,
    val isCheckoutOpen: Boolean = false,
    val confirmedOrder: GroceryOrder? = null,
    val selectedProductForDetails: Product? = null,
    val isAdminUnlocked: Boolean = false,
    val adminPinError: String? = null,
    val storageAlertMessage: String? = null
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = StoreStorage(application)
    private var userReviews: List<ProductReview> = emptyList()

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private fun createInitialState(): StoreUiState {
        val savedCart = storage.loadCartQuantities()
        val savedCategory = storage.loadSelectedCategory()
        val savedTab = storage.loadActiveTab()
        val savedOrders = storage.loadOrders()
        userReviews = storage.loadUserReviews()
        val likedPostIds = storage.loadLikedPostIds()

        val products = storage.loadProducts()
        val offers = storage.loadOffers()
        val posts = storage.loadPosts(likedPostIds)
        val filtered = filterProducts(products, "", savedCategory)
        val mergedReviews = mergeReviews(products, userReviews)
        val summaries = computeRatingSummaries(mergedReviews)

        return StoreUiState(
            activeTab = savedTab,
            selectedCategory = savedCategory,
            allProducts = products,
            filteredProducts = filtered,
            offers = offers,
            cartQuantities = savedCart,
            cartTotals = CartTotals.calculate(products, savedCart),
            orders = savedOrders,
            reviewsByProduct = mergedReviews,
            ratingSummaries = summaries,
            storePosts = posts
        )
    }

    fun selectTab(tab: StoreTab) {
        storage.saveActiveTab(tab)
        _uiState.update { it.copy(activeTab = tab, adminPinError = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            val filtered = filterProducts(current.allProducts, query, current.selectedCategory)
            current.copy(
                searchQuery = query,
                filteredProducts = filtered
            )
        }
    }

    fun selectCategory(category: ProductCategory) {
        storage.saveSelectedCategory(category)
        _uiState.update { current ->
            val filtered = filterProducts(current.allProducts, current.searchQuery, category)
            current.copy(
                selectedCategory = category,
                filteredProducts = filtered
            )
        }
    }

    fun resetFilters() {
        storage.saveSelectedCategory(ProductCategory.ALL)
        _uiState.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategory = ProductCategory.ALL,
                filteredProducts = current.allProducts
            )
        }
    }

    fun incrementProduct(productId: String) {
        _uiState.update { current ->
            val product = current.allProducts.firstOrNull { it.id == productId } ?: return@update current
            if (!product.inStock) return@update current
            val mutable = current.cartQuantities.toMutableMap()
            val nextQty = (mutable[productId] ?: 0) + 1
            mutable[productId] = nextQty.coerceAtMost(99)
            val immutableCart = mutable.toMap()
            storage.saveCartQuantities(immutableCart)
            current.copy(
                cartQuantities = immutableCart,
                cartTotals = CartTotals.calculate(current.allProducts, immutableCart)
            )
        }
    }

    fun decrementProduct(productId: String) {
        _uiState.update { current ->
            val mutable = current.cartQuantities.toMutableMap()
            val nextQty = (mutable[productId] ?: 0) - 1
            if (nextQty <= 0) {
                mutable.remove(productId)
            } else {
                mutable[productId] = nextQty
            }
            val immutableCart = mutable.toMap()
            storage.saveCartQuantities(immutableCart)
            current.copy(
                cartQuantities = immutableCart,
                cartTotals = CartTotals.calculate(current.allProducts, immutableCart)
            )
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { current ->
            val mutable = current.cartQuantities.toMutableMap()
            mutable.remove(productId)
            val immutableCart = mutable.toMap()
            storage.saveCartQuantities(immutableCart)
            current.copy(
                cartQuantities = immutableCart,
                cartTotals = CartTotals.calculate(current.allProducts, immutableCart)
            )
        }
    }

    fun clearCart() {
        storage.saveCartQuantities(emptyMap())
        _uiState.update { current ->
            current.copy(
                cartQuantities = emptyMap(),
                cartTotals = CartTotals()
            )
        }
    }

    fun openCart() {
        _uiState.update { it.copy(isCartOpen = true) }
    }

    fun closeCart() {
        _uiState.update { it.copy(isCartOpen = false) }
    }

    fun openCheckout() {
        _uiState.update { current ->
            if (current.cartTotals.totalItems <= 0) current
            else current.copy(isCartOpen = false, isCheckoutOpen = true)
        }
    }

    fun closeCheckout() {
        _uiState.update { it.copy(isCheckoutOpen = false) }
    }

    fun openProductDetails(product: Product) {
        _uiState.update { it.copy(selectedProductForDetails = product) }
    }

    fun closeProductDetails() {
        _uiState.update { it.copy(selectedProductForDetails = null) }
    }

    fun submitReview(
        productId: String,
        reviewerName: String,
        rating: Int,
        comment: String
    ) {
        val cleanName = reviewerName.trim()
        val cleanComment = comment.trim()
        val clampedRating = rating.coerceIn(1, 5)
        if (cleanName.isBlank() || cleanComment.isBlank()) return

        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val newReview = ProductReview(
            id = "usr_${System.currentTimeMillis()}",
            productId = productId,
            reviewerName = cleanName,
            rating = clampedRating,
            comment = cleanComment,
            dateLabel = dateLabel
        )

        userReviews = listOf(newReview) + userReviews
        storage.saveUserReviews(userReviews)

        _uiState.update { current ->
            val merged = mergeReviews(current.allProducts, userReviews)
            val summaries = computeRatingSummaries(merged)
            current.copy(
                reviewsByProduct = merged,
                ratingSummaries = summaries
            )
        }
    }

    fun togglePostLike(postId: String) {
        _uiState.update { current ->
            val updatedPosts = current.storePosts.map { post ->
                if (post.id == postId) post.copy(isLiked = !post.isLiked) else post
            }
            val likedIds = updatedPosts.filter { it.isLiked }.map { it.id }.toSet()
            storage.saveLikedPostIds(likedIds)
            current.copy(storePosts = updatedPosts)
        }
    }

    fun placeOrder(
        customerName: String,
        mobileNumber: String,
        deliveryAddress: String,
        paymentMethod: PaymentMethod
    ) {
        val current = _uiState.value
        val productMap = current.allProducts.associateBy { it.id }
        val snapshots = current.cartQuantities.mapNotNull { (productId, qty) ->
            if (qty <= 0) return@mapNotNull null
            val product = productMap[productId] ?: return@mapNotNull null
            OrderItemSnapshot(
                productId = product.id,
                name = product.name,
                unit = product.unit,
                sellingPriceInr = product.sellingPriceInr,
                quantity = qty
            )
        }
        if (snapshots.isEmpty()) return

        val totals = current.cartTotals
        val orderId = storage.generateNextOrderId()
        val newOrder = GroceryOrder(
            orderId = orderId,
            customerName = customerName.trim(),
            mobileNumber = mobileNumber.trim(),
            deliveryAddress = deliveryAddress.trim(),
            paymentMethod = paymentMethod,
            items = snapshots,
            subtotalInr = totals.subtotal,
            deliveryFeeInr = totals.deliveryFee,
            offerDiscountInr = totals.flatOfferDiscount,
            totalPayableInr = totals.grandTotal,
            status = OrderStatus.PENDING,
            createdAtMillis = System.currentTimeMillis()
        )

        val updatedOrders = listOf(newOrder) + current.orders
        storage.saveOrders(updatedOrders)
        storage.saveCartQuantities(emptyMap())

        _uiState.update {
            it.copy(
                cartQuantities = emptyMap(),
                cartTotals = CartTotals(),
                orders = updatedOrders,
                isCartOpen = false,
                isCheckoutOpen = false,
                confirmedOrder = newOrder
            )
        }
    }

    fun dismissOrderConfirmation(navigateToOrders: Boolean = false) {
        if (navigateToOrders) {
            storage.saveActiveTab(StoreTab.MY_ORDERS)
        }
        _uiState.update {
            it.copy(
                confirmedOrder = null,
                activeTab = if (navigateToOrders) StoreTab.MY_ORDERS else it.activeTab
            )
        }
    }

    // --- Admin Actions ---

    fun unlockAdmin(pinAttempt: String) {
        val expected = storage.loadAdminPin()
        if (pinAttempt.trim() == expected) {
            _uiState.update { it.copy(isAdminUnlocked = true, adminPinError = null) }
        } else {
            _uiState.update { it.copy(adminPinError = "Incorrect PIN. Please try again.") }
        }
    }

    fun lockAdmin() {
        _uiState.update { it.copy(isAdminUnlocked = false, adminPinError = null) }
    }

    fun clearAdminPinError() {
        _uiState.update { it.copy(adminPinError = null) }
    }

    fun showStorageAlert(message: String) {
        _uiState.update { it.copy(storageAlertMessage = message) }
    }

    fun dismissStorageAlert() {
        _uiState.update { it.copy(storageAlertMessage = null) }
    }

    fun saveProduct(
        editingProductId: String?,
        name: String,
        category: ProductCategory,
        unit: String,
        mrpInr: Int,
        sellingPriceInr: Int,
        imageUrl: String?,
        inStock: Boolean
    ): Boolean {
        val current = _uiState.value
        val existing = current.allProducts.firstOrNull { it.id == editingProductId }
        val newProduct = Product(
            id = existing?.id ?: "prod_${System.currentTimeMillis()}",
            name = name.trim(),
            category = category,
            unit = unit.trim(),
            mrpInr = mrpInr,
            sellingPriceInr = sellingPriceInr,
            imageUrl = imageUrl?.trim()?.ifBlank { null },
            fallbackKind = existing?.fallbackKind ?: storage.defaultFallbackForCategory(category),
            inStock = inStock
        )

        val updatedList = if (existing != null) {
            current.allProducts.map { if (it.id == existing.id) newProduct else it }
        } else {
            listOf(newProduct) + current.allProducts
        }

        if (!storage.saveProducts(updatedList)) {
            showStorageAlert("Storage limit reached while saving product. Please use a smaller image or an image URL.")
            return false
        }

        val updatedCart = if (!inStock && current.cartQuantities.containsKey(newProduct.id)) {
            current.cartQuantities.toMutableMap().apply { remove(newProduct.id) }.toMap()
        } else {
            current.cartQuantities
        }
        storage.saveCartQuantities(updatedCart)

        val mergedReviews = mergeReviews(updatedList, userReviews)
        _uiState.update { state ->
            state.copy(
                allProducts = updatedList,
                filteredProducts = filterProducts(updatedList, state.searchQuery, state.selectedCategory),
                cartQuantities = updatedCart,
                cartTotals = CartTotals.calculate(updatedList, updatedCart),
                reviewsByProduct = mergedReviews,
                ratingSummaries = computeRatingSummaries(mergedReviews)
            )
        }
        return true
    }

    fun toggleProductStock(productId: String) {
        val current = _uiState.value
        val updatedList = current.allProducts.map { p ->
            if (p.id == productId) p.copy(inStock = !p.inStock) else p
        }
        if (!storage.saveProducts(updatedList)) {
            showStorageAlert("Could not update stock status due to storage limits.")
            return
        }
        val toggledOutOfStock = updatedList.firstOrNull { it.id == productId }?.inStock == false
        val updatedCart = if (toggledOutOfStock && current.cartQuantities.containsKey(productId)) {
            current.cartQuantities.toMutableMap().apply { remove(productId) }.toMap()
        } else {
            current.cartQuantities
        }
        storage.saveCartQuantities(updatedCart)

        _uiState.update { state ->
            state.copy(
                allProducts = updatedList,
                filteredProducts = filterProducts(updatedList, state.searchQuery, state.selectedCategory),
                cartQuantities = updatedCart,
                cartTotals = CartTotals.calculate(updatedList, updatedCart)
            )
        }
    }

    fun deleteProduct(productId: String) {
        val current = _uiState.value
        val updatedList = current.allProducts.filterNot { it.id == productId }
        storage.saveProducts(updatedList)
        val updatedCart = current.cartQuantities.toMutableMap().apply { remove(productId) }.toMap()
        storage.saveCartQuantities(updatedCart)

        val mergedReviews = mergeReviews(updatedList, userReviews)
        _uiState.update { state ->
            state.copy(
                allProducts = updatedList,
                filteredProducts = filterProducts(updatedList, state.searchQuery, state.selectedCategory),
                cartQuantities = updatedCart,
                cartTotals = CartTotals.calculate(updatedList, updatedCart),
                reviewsByProduct = mergedReviews,
                ratingSummaries = computeRatingSummaries(mergedReviews),
                selectedProductForDetails = if (state.selectedProductForDetails?.id == productId) {
                    null
                } else {
                    state.selectedProductForDetails
                }
            )
        }
    }

    fun saveOffer(
        editingOfferId: String?,
        tag: String,
        title: String,
        subtitle: String,
        highlightAmountInr: Int,
        isActive: Boolean
    ) {
        val current = _uiState.value
        val existing = current.offers.firstOrNull { it.id == editingOfferId }
        val newOffer = OfferPromo(
            id = existing?.id ?: "offer_${System.currentTimeMillis()}",
            tag = tag.trim().uppercase().ifBlank { "OFFER" },
            title = title.trim(),
            subtitle = subtitle.trim(),
            highlightAmountInr = highlightAmountInr.coerceAtLeast(0),
            isActive = isActive
        )
        val updatedOffers = if (existing != null) {
            current.offers.map { if (it.id == existing.id) newOffer else it }
        } else {
            listOf(newOffer) + current.offers
        }
        if (!storage.saveOffers(updatedOffers)) {
            showStorageAlert("Failed to save offer to local storage.")
            return
        }
        _uiState.update { it.copy(offers = updatedOffers) }
    }

    fun toggleOfferActive(offerId: String) {
        val updated = _uiState.value.offers.map { offer ->
            if (offer.id == offerId) offer.copy(isActive = !offer.isActive) else offer
        }
        storage.saveOffers(updated)
        _uiState.update { it.copy(offers = updated) }
    }

    fun deleteOffer(offerId: String) {
        val updated = _uiState.value.offers.filterNot { it.id == offerId }
        storage.saveOffers(updated)
        _uiState.update { it.copy(offers = updated) }
    }

    fun createPost(
        tag: String,
        title: String,
        caption: String,
        imageUrl: String?
    ): Boolean {
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val newPost = StorePost(
            id = "post_${System.currentTimeMillis()}",
            tag = tag.trim().uppercase().ifBlank { "STORE UPDATE" },
            title = title.trim(),
            caption = caption.trim(),
            dateLabel = dateLabel,
            imageUrl = imageUrl?.trim()?.ifBlank { null },
            localDrawableRes = com.example.R.drawable.img_offers_banner,
            baseLikes = 0,
            isLiked = false
        )
        val updated = listOf(newPost) + _uiState.value.storePosts
        if (!storage.savePosts(updated)) {
            showStorageAlert("Storage quota reached while saving post image. Try a smaller photo or image URL.")
            return false
        }
        _uiState.update { it.copy(storePosts = updated) }
        return true
    }

    fun deletePost(postId: String) {
        val updated = _uiState.value.storePosts.filterNot { it.id == postId }
        storage.savePosts(updated)
        val likedIds = updated.filter { it.isLiked }.map { it.id }.toSet()
        storage.saveLikedPostIds(likedIds)
        _uiState.update { it.copy(storePosts = updated) }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        val updatedOrders = _uiState.value.orders.map { order ->
            if (order.orderId == orderId) order.copy(status = newStatus) else order
        }
        storage.saveOrders(updatedOrders)
        _uiState.update { it.copy(orders = updatedOrders) }
    }

    fun changeAdminPin(
        currentPin: String,
        newPin: String,
        confirmPin: String
    ): Result<String> {
        val expected = storage.loadAdminPin()
        if (currentPin.trim() != expected) {
            return Result.failure(IllegalArgumentException("Current PIN does not match."))
        }
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4 || !cleanNew.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("New PIN must be 4 to 8 digits."))
        }
        if (cleanNew != confirmPin.trim()) {
            return Result.failure(IllegalArgumentException("New PIN and confirmation do not match."))
        }
        val saved = storage.saveAdminPin(cleanNew)
        return if (saved) {
            Result.success("Admin PIN updated successfully.")
        } else {
            Result.failure(IllegalStateException("Could not save PIN to local storage."))
        }
    }

    fun resetToDefaultSampleData() {
        storage.resetAllToDefaults()
        userReviews = emptyList()
        val products = StoreCatalog.products
        val offers = StoreCatalog.activeOffers
        val posts = StoreCatalog.initialPosts
        val mergedReviews = mergeReviews(products, emptyList())
        val summaries = computeRatingSummaries(mergedReviews)

        _uiState.update { state ->
            state.copy(
                searchQuery = "",
                selectedCategory = ProductCategory.ALL,
                allProducts = products,
                filteredProducts = products,
                offers = offers,
                cartQuantities = emptyMap(),
                cartTotals = CartTotals(),
                orders = emptyList(),
                reviewsByProduct = mergedReviews,
                ratingSummaries = summaries,
                storePosts = posts,
                selectedProductForDetails = null,
                storageAlertMessage = "Store data has been reset to default sample items, offers, and posts (PIN reset to 1234)."
            )
        }
    }

    private fun mergeReviews(
        products: List<Product>,
        customReviews: List<ProductReview>
    ): Map<String, List<ProductReview>> {
        val groupedCustom = customReviews.groupBy { it.productId }
        return products.associate { product ->
            val userList = groupedCustom[product.id].orEmpty()
            val seedList = StoreCatalog.initialReviewsByProduct[product.id].orEmpty()
            product.id to (userList + seedList)
        }
    }

    private fun computeRatingSummaries(
        reviewsByProduct: Map<String, List<ProductReview>>
    ): Map<String, RatingSummary> {
        return reviewsByProduct.mapValues { (_, list) ->
            if (list.isEmpty()) {
                RatingSummary(averageRating = 0.0, reviewCount = 0)
            } else {
                val avg = list.sumOf { it.rating }.toDouble() / list.size.toDouble()
                RatingSummary(averageRating = avg, reviewCount = list.size)
            }
        }
    }

    private fun filterProducts(
        products: List<Product>,
        query: String,
        category: ProductCategory
    ): List<Product> {
        val trimmed = query.trim().lowercase()
        return products.filter { product ->
            val matchesCategory = category == ProductCategory.ALL || product.category == category
            val matchesQuery = trimmed.isEmpty() ||
                product.name.lowercase().contains(trimmed) ||
                product.category.displayName.lowercase().contains(trimmed) ||
                product.unit.lowercase().contains(trimmed)
            matchesCategory && matchesQuery
        }
    }
}
