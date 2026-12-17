package com.example.model

import androidx.compose.runtime.Immutable

enum class StoreTab(val label: String) {
    STORE("Store"),
    UPDATES("Updates"),
    MY_ORDERS("My Orders"),
    ADMIN("Admin")
}

enum class ProductCategory(val displayName: String) {
    ALL("All"),
    FRUITS_VEGETABLES("Fruits & Vegetables"),
    DAIRY_BAKERY("Dairy & Bakery"),
    GRAINS_STAPLES("Grains & Staples"),
    SNACKS_BEVERAGES("Snacks & Beverages"),
    HOUSEHOLD_ESSENTIALS("Household Essentials")
}

enum class ProductFallbackKind {
    FRUIT,
    VEGETABLE,
    MILK,
    BUTTER_PANEER,
    BREAD,
    RICE_GRAIN,
    ATTA_FLOUR,
    DAL_LENTIL,
    OIL,
    TEA_COFFEE,
    SNACKS_BISCUITS,
    DETERGENT,
    CLEANING
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    CASH_ON_DELIVERY("Cash on Delivery", "Pay in cash or UPI at your doorstep"),
    UPI("UPI", "Pay via GPay, PhonePe, Paytm, or BHIM")
}

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

@Immutable
data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val unit: String,
    val mrpInr: Int,
    val sellingPriceInr: Int,
    val imageUrl: String?,
    val fallbackKind: ProductFallbackKind,
    val inStock: Boolean = true
) {
    val discountPercent: Int
        get() = if (mrpInr > sellingPriceInr && mrpInr > 0) {
            (((mrpInr - sellingPriceInr) * 100.0) / mrpInr).toInt().coerceAtLeast(1)
        } else {
            0
        }
}

@Immutable
data class OfferPromo(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val highlightAmountInr: Int,
    val isActive: Boolean = true
)

@Immutable
data class OrderItemSnapshot(
    val productId: String,
    val name: String,
    val unit: String,
    val sellingPriceInr: Int,
    val quantity: Int
)

@Immutable
data class GroceryOrder(
    val orderId: String,
    val customerName: String,
    val mobileNumber: String,
    val deliveryAddress: String,
    val paymentMethod: PaymentMethod,
    val items: List<OrderItemSnapshot>,
    val subtotalInr: Int,
    val deliveryFeeInr: Int,
    val offerDiscountInr: Int,
    val totalPayableInr: Int,
    val status: OrderStatus,
    val createdAtMillis: Long
)

@Immutable
data class ProductReview(
    val id: String,
    val productId: String,
    val reviewerName: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)

@Immutable
data class RatingSummary(
    val averageRating: Double,
    val reviewCount: Int
)

@Immutable
data class StorePost(
    val id: String,
    val tag: String,
    val title: String,
    val caption: String,
    val dateLabel: String,
    val imageUrl: String?,
    val localDrawableRes: Int? = null,
    val baseLikes: Int,
    val isLiked: Boolean = false
) {
    val displayLikes: Int
        get() = baseLikes + if (isLiked) 1 else 0
}

@Immutable
data class CartTotals(
    val totalItems: Int = 0,
    val mrpTotal: Int = 0,
    val subtotal: Int = 0,
    val productSavings: Int = 0,
    val flatOfferDiscount: Int = 0,
    val deliveryFee: Int = 0,
    val grandTotal: Int = 0,
    val amountToFreeDelivery: Int = FREE_DELIVERY_THRESHOLD,
    val amountToFlatDiscount: Int = FLAT_DISCOUNT_THRESHOLD
) {
    companion object {
        const val FREE_DELIVERY_THRESHOLD = 499
        const val FLAT_DISCOUNT_THRESHOLD = 999
        const val FLAT_DISCOUNT_AMOUNT = 50
        const val STANDARD_DELIVERY_FEE = 30

        fun calculate(products: List<Product>, cartQuantities: Map<String, Int>): CartTotals {
            if (cartQuantities.isEmpty()) return CartTotals()
            val productMap = products.associateBy { it.id }
            var count = 0
            var mrpSum = 0
            var sellingSum = 0
            for ((productId, qty) in cartQuantities) {
                if (qty <= 0) continue
                val product = productMap[productId] ?: continue
                count += qty
                mrpSum += product.mrpInr * qty
                sellingSum += product.sellingPriceInr * qty
            }
            if (count == 0) return CartTotals()

            val savings = (mrpSum - sellingSum).coerceAtLeast(0)
            val flatDiscount = if (sellingSum >= FLAT_DISCOUNT_THRESHOLD) FLAT_DISCOUNT_AMOUNT else 0
            val delivery = if (sellingSum >= FREE_DELIVERY_THRESHOLD) 0 else STANDARD_DELIVERY_FEE
            val grand = (sellingSum - flatDiscount + delivery).coerceAtLeast(0)

            return CartTotals(
                totalItems = count,
                mrpTotal = mrpSum,
                subtotal = sellingSum,
                productSavings = savings,
                flatOfferDiscount = flatDiscount,
                deliveryFee = delivery,
                grandTotal = grand,
                amountToFreeDelivery = (FREE_DELIVERY_THRESHOLD - sellingSum).coerceAtLeast(0),
                amountToFlatDiscount = (FLAT_DISCOUNT_THRESHOLD - sellingSum).coerceAtLeast(0)
            )
        }
    }
}
