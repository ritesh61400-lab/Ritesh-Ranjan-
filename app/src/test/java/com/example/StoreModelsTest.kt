package com.example

import com.example.data.StoreCatalog
import com.example.model.CartTotals
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreModelsTest {

    @Test
    fun `empty cart returns zero totals`() {
        val totals = CartTotals.calculate(StoreCatalog.products, emptyMap())
        assertEquals(0, totals.totalItems)
        assertEquals(0, totals.subtotal)
        assertEquals(0, totals.deliveryFee)
        assertEquals(0, totals.grandTotal)
    }

    @Test
    fun `cart below 499 adds 30 delivery fee`() {
        // Tomato is 42 INR (MRP 60) -> 2 * 42 = 84 INR
        val totals = CartTotals.calculate(
            StoreCatalog.products,
            mapOf("fv_desi_tomato" to 2)
        )
        assertEquals(2, totals.totalItems)
        assertEquals(84, totals.subtotal)
        assertEquals(30, totals.deliveryFee)
        assertEquals(0, totals.flatOfferDiscount)
        assertEquals(114, totals.grandTotal)
    }

    @Test
    fun `cart at or above 499 unlocks free delivery`() {
        // Basmati rice 5 kg is 549 INR -> >= 499, < 999
        val totals = CartTotals.calculate(
            StoreCatalog.products,
            mapOf("gs_basmati_rice" to 1)
        )
        assertEquals(549, totals.subtotal)
        assertEquals(0, totals.deliveryFee)
        assertEquals(0, totals.flatOfferDiscount)
        assertEquals(549, totals.grandTotal)
    }

    @Test
    fun `cart at or above 999 applies flat 50 discount and free delivery`() {
        // 2x Basmati rice = 1098 INR -> free delivery + 50 off = 1048 INR
        val totals = CartTotals.calculate(
            StoreCatalog.products,
            mapOf("gs_basmati_rice" to 2)
        )
        assertEquals(1098, totals.subtotal)
        assertEquals(0, totals.deliveryFee)
        assertEquals(50, totals.flatOfferDiscount)
        assertEquals(1048, totals.grandTotal)
    }
}
