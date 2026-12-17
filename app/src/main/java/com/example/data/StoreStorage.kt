package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.GroceryOrder
import com.example.model.OfferPromo
import com.example.model.OrderItemSnapshot
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFallbackKind
import com.example.model.ProductReview
import com.example.model.StorePost
import com.example.model.StoreTab
import org.json.JSONArray
import org.json.JSONObject

/**
 * Safe local persistence wrapper modeled after localStorage with defensive try/catch guards
 * and quota size checks so corrupted entries or oversized payloads never crash the app.
 */
class StoreStorage(context: Context) {

    private val prefs: SharedPreferences? = try {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } catch (_: Exception) {
        null
    }

    fun loadCartQuantities(): Map<String, Int> {
        return try {
            val raw = prefs?.getString(KEY_CART_JSON, null) ?: return emptyMap()
            if (raw.isBlank()) return emptyMap()
            val json = JSONObject(raw)
            val result = linkedMapOf<String, Int>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val qty = json.optInt(key, 0)
                if (qty > 0) {
                    result[key] = qty
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveCartQuantities(cart: Map<String, Int>) {
        try {
            val json = JSONObject()
            for ((productId, qty) in cart) {
                if (qty > 0) {
                    json.put(productId, qty)
                }
            }
            prefs?.edit()?.putString(KEY_CART_JSON, json.toString())?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadSelectedCategory(): ProductCategory {
        return try {
            val raw = prefs?.getString(KEY_SELECTED_CATEGORY, null) ?: return ProductCategory.ALL
            ProductCategory.entries.firstOrNull { it.name == raw } ?: ProductCategory.ALL
        } catch (_: Exception) {
            ProductCategory.ALL
        }
    }

    fun saveSelectedCategory(category: ProductCategory) {
        try {
            prefs?.edit()?.putString(KEY_SELECTED_CATEGORY, category.name)?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadActiveTab(): StoreTab {
        return try {
            val raw = prefs?.getString(KEY_ACTIVE_TAB, null) ?: return StoreTab.STORE
            StoreTab.entries.firstOrNull { it.name == raw } ?: StoreTab.STORE
        } catch (_: Exception) {
            StoreTab.STORE
        }
    }

    fun saveActiveTab(tab: StoreTab) {
        try {
            prefs?.edit()?.putString(KEY_ACTIVE_TAB, tab.name)?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadProducts(): List<Product> {
        return try {
            val raw = prefs?.getString(KEY_PRODUCTS_JSON, null) ?: return StoreCatalog.products
            if (raw.isBlank()) return StoreCatalog.products
            val array = JSONArray(raw)
            val result = mutableListOf<Product>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val name = obj.optString("name", "")
                if (id.isBlank() || name.isBlank()) continue
                val catName = obj.optString("category", ProductCategory.FRUITS_VEGETABLES.name)
                val category = ProductCategory.entries.firstOrNull { it.name == catName }
                    ?: ProductCategory.FRUITS_VEGETABLES
                val kindName = obj.optString("fallbackKind", ProductFallbackKind.FRUIT.name)
                val fallbackKind = ProductFallbackKind.entries.firstOrNull { it.name == kindName }
                    ?: defaultFallbackForCategory(category)
                val imageUrl = obj.optString("imageUrl", "").ifBlank { null }
                result.add(
                    Product(
                        id = id,
                        name = name,
                        category = category,
                        unit = obj.optString("unit", "1 pc"),
                        mrpInr = obj.optInt("mrpInr", 0),
                        sellingPriceInr = obj.optInt("sellingPriceInr", 0),
                        imageUrl = imageUrl,
                        fallbackKind = fallbackKind,
                        inStock = obj.optBoolean("inStock", true)
                    )
                )
            }
            result
        } catch (_: Exception) {
            StoreCatalog.products
        }
    }

    fun saveProducts(products: List<Product>): Boolean {
        return try {
            val array = JSONArray()
            for (p in products) {
                array.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("category", p.category.name)
                        put("unit", p.unit)
                        put("mrpInr", p.mrpInr)
                        put("sellingPriceInr", p.sellingPriceInr)
                        put("imageUrl", p.imageUrl ?: "")
                        put("fallbackKind", p.fallbackKind.name)
                        put("inStock", p.inStock)
                    }
                )
            }
            val payload = array.toString()
            if (payload.length > MAX_STORAGE_PAYLOAD_CHARS) return false
            prefs?.edit()?.putString(KEY_PRODUCTS_JSON, payload)?.commit() ?: false
        } catch (_: Exception) {
            false
        } catch (_: OutOfMemoryError) {
            false
        }
    }

    fun loadOffers(): List<OfferPromo> {
        return try {
            val raw = prefs?.getString(KEY_OFFERS_JSON, null) ?: return StoreCatalog.activeOffers
            if (raw.isBlank()) return StoreCatalog.activeOffers
            val array = JSONArray(raw)
            val result = mutableListOf<OfferPromo>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val title = obj.optString("title", "")
                if (id.isBlank() || title.isBlank()) continue
                result.add(
                    OfferPromo(
                        id = id,
                        tag = obj.optString("tag", "OFFER"),
                        title = title,
                        subtitle = obj.optString("subtitle", ""),
                        highlightAmountInr = obj.optInt("highlightAmountInr", 0),
                        isActive = obj.optBoolean("isActive", true)
                    )
                )
            }
            result
        } catch (_: Exception) {
            StoreCatalog.activeOffers
        }
    }

    fun saveOffers(offers: List<OfferPromo>): Boolean {
        return try {
            val array = JSONArray()
            for (offer in offers) {
                array.put(
                    JSONObject().apply {
                        put("id", offer.id)
                        put("tag", offer.tag)
                        put("title", offer.title)
                        put("subtitle", offer.subtitle)
                        put("highlightAmountInr", offer.highlightAmountInr)
                        put("isActive", offer.isActive)
                    }
                )
            }
            prefs?.edit()?.putString(KEY_OFFERS_JSON, array.toString())?.commit() ?: false
        } catch (_: Exception) {
            false
        }
    }

    fun loadPosts(likedIds: Set<String>): List<StorePost> {
        return try {
            val raw = prefs?.getString(KEY_POSTS_JSON, null)
                ?: return StoreCatalog.initialPosts.map { it.copy(isLiked = it.id in likedIds) }
            if (raw.isBlank()) {
                return StoreCatalog.initialPosts.map { it.copy(isLiked = it.id in likedIds) }
            }
            val array = JSONArray(raw)
            val seedDrawables = StoreCatalog.initialPosts.associate { it.id to it.localDrawableRes }
            val result = mutableListOf<StorePost>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val title = obj.optString("title", "")
                if (id.isBlank() || title.isBlank()) continue
                val imageUrl = obj.optString("imageUrl", "").ifBlank { null }
                val storedRes = obj.optInt("localDrawableRes", 0).takeIf { it != 0 }
                    ?: seedDrawables[id]
                result.add(
                    StorePost(
                        id = id,
                        tag = obj.optString("tag", "STORE UPDATE"),
                        title = title,
                        caption = obj.optString("caption", ""),
                        dateLabel = obj.optString("dateLabel", ""),
                        imageUrl = imageUrl,
                        localDrawableRes = storedRes,
                        baseLikes = obj.optInt("baseLikes", 0),
                        isLiked = id in likedIds
                    )
                )
            }
            result
        } catch (_: Exception) {
            StoreCatalog.initialPosts.map { it.copy(isLiked = it.id in likedIds) }
        }
    }

    fun savePosts(posts: List<StorePost>): Boolean {
        return try {
            val array = JSONArray()
            for (post in posts) {
                array.put(
                    JSONObject().apply {
                        put("id", post.id)
                        put("tag", post.tag)
                        put("title", post.title)
                        put("caption", post.caption)
                        put("dateLabel", post.dateLabel)
                        put("imageUrl", post.imageUrl ?: "")
                        put("localDrawableRes", post.localDrawableRes ?: 0)
                        put("baseLikes", post.baseLikes)
                    }
                )
            }
            val payload = array.toString()
            if (payload.length > MAX_STORAGE_PAYLOAD_CHARS) return false
            prefs?.edit()?.putString(KEY_POSTS_JSON, payload)?.commit() ?: false
        } catch (_: Exception) {
            false
        } catch (_: OutOfMemoryError) {
            false
        }
    }

    fun generateNextOrderId(): String {
        return try {
            val currentCounter = prefs?.getInt(KEY_ORDER_COUNTER, INITIAL_ORDER_NUMBER - 1)
                ?: (INITIAL_ORDER_NUMBER - 1)
            val nextNumber = (currentCounter + 1).coerceAtLeast(INITIAL_ORDER_NUMBER)
            prefs?.edit()?.putInt(KEY_ORDER_COUNTER, nextNumber)?.apply()
            "DSM-$nextNumber"
        } catch (_: Exception) {
            "DSM-${System.currentTimeMillis() % 10000}"
        }
    }

    fun loadOrders(): List<GroceryOrder> {
        return try {
            val raw = prefs?.getString(KEY_ORDERS_JSON, null) ?: return emptyList()
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            val orders = mutableListOf<GroceryOrder>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val itemsArray = obj.optJSONArray("items") ?: JSONArray()
                val items = mutableListOf<OrderItemSnapshot>()
                for (j in 0 until itemsArray.length()) {
                    val itemObj = itemsArray.optJSONObject(j) ?: continue
                    val qty = itemObj.optInt("quantity", 0)
                    if (qty <= 0) continue
                    items.add(
                        OrderItemSnapshot(
                            productId = itemObj.optString("productId", ""),
                            name = itemObj.optString("name", "Grocery Item"),
                            unit = itemObj.optString("unit", ""),
                            sellingPriceInr = itemObj.optInt("sellingPriceInr", 0),
                            quantity = qty
                        )
                    )
                }
                val orderId = obj.optString("orderId", "")
                if (orderId.isBlank()) continue
                val paymentName = obj.optString("paymentMethod", PaymentMethod.CASH_ON_DELIVERY.name)
                val statusName = obj.optString("status", OrderStatus.PENDING.name)
                orders.add(
                    GroceryOrder(
                        orderId = orderId,
                        customerName = obj.optString("customerName", ""),
                        mobileNumber = obj.optString("mobileNumber", ""),
                        deliveryAddress = obj.optString("deliveryAddress", ""),
                        paymentMethod = PaymentMethod.entries.firstOrNull { it.name == paymentName }
                            ?: PaymentMethod.CASH_ON_DELIVERY,
                        items = items,
                        subtotalInr = obj.optInt("subtotalInr", 0),
                        deliveryFeeInr = obj.optInt("deliveryFeeInr", 0),
                        offerDiscountInr = obj.optInt("offerDiscountInr", 0),
                        totalPayableInr = obj.optInt("totalPayableInr", 0),
                        status = OrderStatus.entries.firstOrNull { it.name == statusName }
                            ?: OrderStatus.PENDING,
                        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
            orders
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveOrders(orders: List<GroceryOrder>) {
        try {
            val array = JSONArray()
            for (order in orders) {
                val itemsArray = JSONArray()
                for (item in order.items) {
                    itemsArray.put(
                        JSONObject().apply {
                            put("productId", item.productId)
                            put("name", item.name)
                            put("unit", item.unit)
                            put("sellingPriceInr", item.sellingPriceInr)
                            put("quantity", item.quantity)
                        }
                    )
                }
                array.put(
                    JSONObject().apply {
                        put("orderId", order.orderId)
                        put("customerName", order.customerName)
                        put("mobileNumber", order.mobileNumber)
                        put("deliveryAddress", order.deliveryAddress)
                        put("paymentMethod", order.paymentMethod.name)
                        put("items", itemsArray)
                        put("subtotalInr", order.subtotalInr)
                        put("deliveryFeeInr", order.deliveryFeeInr)
                        put("offerDiscountInr", order.offerDiscountInr)
                        put("totalPayableInr", order.totalPayableInr)
                        put("status", order.status.name)
                        put("createdAtMillis", order.createdAtMillis)
                    }
                )
            }
            prefs?.edit()?.putString(KEY_ORDERS_JSON, array.toString())?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadUserReviews(): List<ProductReview> {
        return try {
            val raw = prefs?.getString(KEY_REVIEWS_JSON, null) ?: return emptyList()
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            val result = mutableListOf<ProductReview>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val productId = obj.optString("productId", "")
                val name = obj.optString("reviewerName", "")
                val rating = obj.optInt("rating", 0)
                val comment = obj.optString("comment", "")
                val dateLabel = obj.optString("dateLabel", "")
                if (id.isNotBlank() && productId.isNotBlank() && name.isNotBlank() && rating in 1..5) {
                    result.add(ProductReview(id, productId, name, rating, comment, dateLabel))
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveUserReviews(reviews: List<ProductReview>) {
        try {
            val array = JSONArray()
            for (review in reviews) {
                array.put(
                    JSONObject().apply {
                        put("id", review.id)
                        put("productId", review.productId)
                        put("reviewerName", review.reviewerName)
                        put("rating", review.rating)
                        put("comment", review.comment)
                        put("dateLabel", review.dateLabel)
                    }
                )
            }
            prefs?.edit()?.putString(KEY_REVIEWS_JSON, array.toString())?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadLikedPostIds(): Set<String> {
        return try {
            val raw = prefs?.getString(KEY_LIKED_POSTS_JSON, null) ?: return emptySet()
            if (raw.isBlank()) return emptySet()
            val array = JSONArray(raw)
            val set = linkedSetOf<String>()
            for (i in 0 until array.length()) {
                val id = array.optString(i, "")
                if (id.isNotBlank()) set.add(id)
            }
            set
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun saveLikedPostIds(likedIds: Set<String>) {
        try {
            val array = JSONArray()
            for (id in likedIds) {
                array.put(id)
            }
            prefs?.edit()?.putString(KEY_LIKED_POSTS_JSON, array.toString())?.apply()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun loadAdminPin(): String {
        return try {
            val stored = prefs?.getString(KEY_ADMIN_PIN, null)
            if (stored.isNullOrBlank()) DEFAULT_ADMIN_PIN else stored
        } catch (_: Exception) {
            DEFAULT_ADMIN_PIN
        }
    }

    fun saveAdminPin(pin: String): Boolean {
        return try {
            prefs?.edit()?.putString(KEY_ADMIN_PIN, pin)?.commit() ?: false
        } catch (_: Exception) {
            false
        }
    }

    fun resetAllToDefaults() {
        try {
            prefs?.edit()
                ?.remove(KEY_PRODUCTS_JSON)
                ?.remove(KEY_OFFERS_JSON)
                ?.remove(KEY_POSTS_JSON)
                ?.remove(KEY_REVIEWS_JSON)
                ?.remove(KEY_LIKED_POSTS_JSON)
                ?.remove(KEY_CART_JSON)
                ?.remove(KEY_ORDERS_JSON)
                ?.remove(KEY_ORDER_COUNTER)
                ?.remove(KEY_SELECTED_CATEGORY)
                ?.putString(KEY_ADMIN_PIN, DEFAULT_ADMIN_PIN)
                ?.commit()
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    fun defaultFallbackForCategory(category: ProductCategory): ProductFallbackKind = when (category) {
        ProductCategory.FRUITS_VEGETABLES -> ProductFallbackKind.FRUIT
        ProductCategory.DAIRY_BAKERY -> ProductFallbackKind.MILK
        ProductCategory.GRAINS_STAPLES -> ProductFallbackKind.RICE_GRAIN
        ProductCategory.SNACKS_BEVERAGES -> ProductFallbackKind.SNACKS_BISCUITS
        ProductCategory.HOUSEHOLD_ESSENTIALS -> ProductFallbackKind.CLEANING
        ProductCategory.ALL -> ProductFallbackKind.FRUIT
    }

    private companion object {
        const val PREFS_NAME = "dev_super_market_storage"
        const val KEY_CART_JSON = "cart_quantities_v1"
        const val KEY_SELECTED_CATEGORY = "selected_category_v1"
        const val KEY_ACTIVE_TAB = "active_tab_v1"
        const val KEY_PRODUCTS_JSON = "catalog_products_v1"
        const val KEY_OFFERS_JSON = "store_offers_v1"
        const val KEY_POSTS_JSON = "store_posts_v1"
        const val KEY_ORDERS_JSON = "orders_history_v1"
        const val KEY_ORDER_COUNTER = "order_counter_v1"
        const val KEY_REVIEWS_JSON = "product_reviews_v1"
        const val KEY_LIKED_POSTS_JSON = "liked_posts_v1"
        const val KEY_ADMIN_PIN = "admin_pin_v1"
        const val DEFAULT_ADMIN_PIN = "1234"
        const val INITIAL_ORDER_NUMBER = 1001
        const val MAX_STORAGE_PAYLOAD_CHARS = 1_500_000
    }
}
