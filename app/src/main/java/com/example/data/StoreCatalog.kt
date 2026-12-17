package com.example.data

import com.example.R
import com.example.model.OfferPromo
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFallbackKind
import com.example.model.ProductReview
import com.example.model.StorePost

object StoreCatalog {

    val activeOffers: List<OfferPromo> = listOf(
        OfferPromo(
            id = "offer_free_delivery",
            tag = "DELIVERY",
            title = "Free Delivery above ₹499",
            subtitle = "Zero delivery charges on everyday grocery baskets ₹499+",
            highlightAmountInr = 499
        ),
        OfferPromo(
            id = "offer_flat_50",
            tag = "SUPER SAVER",
            title = "Flat ₹50 OFF above ₹999",
            subtitle = "Extra ₹50 instant savings automatically applied in basket",
            highlightAmountInr = 999
        )
    )

    val products: List<Product> = listOf(
        // Fruits & Vegetables
        Product(
            id = "fv_alphonso_mango",
            name = "Ratnagiri Alphonso Mangoes",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg",
            mrpInr = 260,
            sellingPriceInr = 199,
            imageUrl = "https://images.unsplash.com/photo-1553279768-865429fa0078?w=400&q=80",
            fallbackKind = ProductFallbackKind.FRUIT
        ),
        Product(
            id = "fv_desi_tomato",
            name = "Farm Fresh Desi Tomatoes",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg",
            mrpInr = 60,
            sellingPriceInr = 42,
            imageUrl = "https://images.unsplash.com/photo-1546470427-e26264be0b11?w=400&q=80",
            fallbackKind = ProductFallbackKind.VEGETABLE
        ),
        Product(
            id = "fv_red_onion",
            name = "Nashik Red Onions",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg",
            mrpInr = 58,
            sellingPriceInr = 44,
            imageUrl = "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?w=400&q=80",
            fallbackKind = ProductFallbackKind.VEGETABLE
        ),
        Product(
            id = "fv_robusta_banana",
            name = "Fresh Robusta Bananas",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "6 pcs",
            mrpInr = 48,
            sellingPriceInr = 36,
            imageUrl = "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=400&q=80",
            fallbackKind = ProductFallbackKind.FRUIT
        ),

        // Dairy & Bakery
        Product(
            id = "db_amul_taaza_milk",
            name = "Amul Taaza Toned Milk",
            category = ProductCategory.DAIRY_BAKERY,
            unit = "1 L",
            mrpInr = 74,
            sellingPriceInr = 68,
            imageUrl = "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=400&q=80",
            fallbackKind = ProductFallbackKind.MILK
        ),
        Product(
            id = "db_amul_butter",
            name = "Amul Pasteurised Butter",
            category = ProductCategory.DAIRY_BAKERY,
            unit = "100 g",
            mrpInr = 60,
            sellingPriceInr = 56,
            imageUrl = "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=400&q=80",
            fallbackKind = ProductFallbackKind.BUTTER_PANEER
        ),
        Product(
            id = "db_brown_bread",
            name = "Whole Wheat Brown Bread",
            category = ProductCategory.DAIRY_BAKERY,
            unit = "400 g",
            mrpInr = 55,
            sellingPriceInr = 48,
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400&q=80",
            fallbackKind = ProductFallbackKind.BREAD
        ),
        Product(
            id = "db_fresh_paneer",
            name = "Malai Fresh Paneer Block",
            category = ProductCategory.DAIRY_BAKERY,
            unit = "200 g",
            mrpInr = 110,
            sellingPriceInr = 92,
            imageUrl = "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=400&q=80",
            fallbackKind = ProductFallbackKind.BUTTER_PANEER
        ),

        // Grains & Staples
        Product(
            id = "gs_basmati_rice",
            name = "India Gate Classic Basmati Rice",
            category = ProductCategory.GRAINS_STAPLES,
            unit = "5 kg",
            mrpInr = 675,
            sellingPriceInr = 549,
            imageUrl = "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80",
            fallbackKind = ProductFallbackKind.RICE_GRAIN
        ),
        Product(
            id = "gs_aashirvaad_atta",
            name = "Aashirvaad Shudh Chakki Atta",
            category = ProductCategory.GRAINS_STAPLES,
            unit = "5 kg",
            mrpInr = 295,
            sellingPriceInr = 249,
            imageUrl = "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?w=400&q=80",
            fallbackKind = ProductFallbackKind.ATTA_FLOUR
        ),
        Product(
            id = "gs_toor_dal",
            name = "Tata Sampann Unpolished Toor Dal",
            category = ProductCategory.GRAINS_STAPLES,
            unit = "1 kg",
            mrpInr = 198,
            sellingPriceInr = 165,
            imageUrl = "https://images.unsplash.com/photo-1585996469168-d1f35020454e?w=400&q=80",
            fallbackKind = ProductFallbackKind.DAL_LENTIL
        ),
        Product(
            id = "gs_sunflower_oil",
            name = "Fortune Sunlite Sunflower Oil",
            category = ProductCategory.GRAINS_STAPLES,
            unit = "1 L",
            mrpInr = 165,
            sellingPriceInr = 139,
            imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400&q=80",
            fallbackKind = ProductFallbackKind.OIL
        ),

        // Snacks & Beverages
        Product(
            id = "sb_tata_tea_gold",
            name = "Tata Tea Gold Assam Blend",
            category = ProductCategory.SNACKS_BEVERAGES,
            unit = "500 g",
            mrpInr = 315,
            sellingPriceInr = 265,
            imageUrl = "https://images.unsplash.com/photo-1594631252845-29fc4cc8cde9?w=400&q=80",
            fallbackKind = ProductFallbackKind.TEA_COFFEE
        ),
        Product(
            id = "sb_parle_g_gold",
            name = "Parle-G Gold Glucose Biscuits",
            category = ProductCategory.SNACKS_BEVERAGES,
            unit = "1 kg",
            mrpInr = 140,
            sellingPriceInr = 118,
            imageUrl = "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&q=80",
            fallbackKind = ProductFallbackKind.SNACKS_BISCUITS
        ),
        Product(
            id = "sb_haldiram_bhujia",
            name = "Haldiram's Classic Aloo Bhujia",
            category = ProductCategory.SNACKS_BEVERAGES,
            unit = "400 g",
            mrpInr = 115,
            sellingPriceInr = 95,
            imageUrl = "https://images.unsplash.com/photo-1599490659213-e2b9527bd087?w=400&q=80",
            fallbackKind = ProductFallbackKind.SNACKS_BISCUITS
        ),
        Product(
            id = "sb_bru_coffee",
            name = "Bru Instant Roast Coffee",
            category = ProductCategory.SNACKS_BEVERAGES,
            unit = "100 g",
            mrpInr = 240,
            sellingPriceInr = 198,
            imageUrl = "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=400&q=80",
            fallbackKind = ProductFallbackKind.TEA_COFFEE
        ),

        // Household Essentials
        Product(
            id = "he_surf_excel",
            name = "Surf Excel Easy Wash Powder",
            category = ProductCategory.HOUSEHOLD_ESSENTIALS,
            unit = "1.5 kg",
            mrpInr = 250,
            sellingPriceInr = 210,
            imageUrl = "https://images.unsplash.com/photo-1610557892470-55d9e80c0bce?w=400&q=80",
            fallbackKind = ProductFallbackKind.DETERGENT
        ),
        Product(
            id = "he_vim_gel",
            name = "Vim Lemon Dishwash Liquid Gel",
            category = ProductCategory.HOUSEHOLD_ESSENTIALS,
            unit = "750 ml",
            mrpInr = 175,
            sellingPriceInr = 145,
            imageUrl = "https://images.unsplash.com/photo-1585421514738-01798e348b17?w=400&q=80",
            fallbackKind = ProductFallbackKind.CLEANING
        ),
        Product(
            id = "he_dettol_liquid",
            name = "Dettol Antiseptic Disinfectant",
            category = ProductCategory.HOUSEHOLD_ESSENTIALS,
            unit = "550 ml",
            mrpInr = 245,
            sellingPriceInr = 215,
            imageUrl = "https://images.unsplash.com/photo-1584744982491-665216d95f8b?w=400&q=80",
            fallbackKind = ProductFallbackKind.CLEANING
        )
    )

    val initialPosts: List<StorePost> = listOf(
        StorePost(
            id = "post_fresh_harvest",
            tag = "FRESH STOCK",
            title = "Morning Ratnagiri Alphonso & Farm Greens Arrived!",
            caption = "Handpicked Grade-A Ratnagiri Alphonso mangoes, vine-ripened desi tomatoes, and crisp morning greens are now stocked fresh on our shelves. Order before 6 PM for same-day doorstep delivery.",
            dateLabel = "16 Dec 2026",
            imageUrl = null,
            localDrawableRes = R.drawable.img_post_fresh_harvest,
            baseLikes = 48
        ),
        StorePost(
            id = "post_pantry_combo",
            tag = "COMBO OFFER",
            title = "Monthly Family Staples Combo — Extra Savings!",
            caption = "Stock up on India Gate Basmati Rice (5 kg), Aashirvaad Chakki Atta (5 kg), Sunflower Oil, and Tata Tea Gold together. Cross ₹999 to unlock automatic Flat ₹50 OFF + Free Delivery!",
            dateLabel = "14 Dec 2026",
            imageUrl = null,
            localDrawableRes = R.drawable.img_post_festival_combo,
            baseLikes = 36
        ),
        StorePost(
            id = "post_festival_deals",
            tag = "SUPER DEALS",
            title = "Winter Kitchen & Dairy Super Saver Week",
            caption = "Enjoy up to 24% OFF on daily dairy, bakery loaves, snacks, and household essentials. Zero delivery fee on every basket ₹499 and above!",
            dateLabel = "11 Dec 2026",
            imageUrl = null,
            localDrawableRes = R.drawable.img_offers_banner,
            baseLikes = 29
        )
    )

    val initialReviewsByProduct: Map<String, List<ProductReview>> = mapOf(
        "fv_alphonso_mango" to listOf(
            ProductReview("r1", "fv_alphonso_mango", "Ananya Sharma", 5, "Sweet, aromatic, and naturally ripened! Worth every rupee.", "15 Dec 2026"),
            ProductReview("r2", "fv_alphonso_mango", "Rohit Kulkarni", 5, "Authentic Ratnagiri taste. Packed carefully without bruising.", "12 Dec 2026")
        ),
        "fv_desi_tomato" to listOf(
            ProductReview("r3", "fv_desi_tomato", "Meena Iyer", 5, "Firm and tangy desi tomatoes, great for dal tadka and curries.", "14 Dec 2026"),
            ProductReview("r4", "fv_desi_tomato", "Vikram Joshi", 4, "Fresh stock and clean sorting.", "10 Dec 2026")
        ),
        "fv_red_onion" to listOf(
            ProductReview("r5", "fv_red_onion", "Suresh Patel", 5, "Dry, medium-sized Nashik onions with zero spoilage.", "13 Dec 2026")
        ),
        "fv_robusta_banana" to listOf(
            ProductReview("r6", "fv_robusta_banana", "Pooja Nair", 4, "Good ripeness, lasted 4 days easily.", "14 Dec 2026")
        ),
        "db_amul_taaza_milk" to listOf(
            ProductReview("r7", "db_amul_taaza_milk", "Karan Malhotra", 5, "Always fresh date and chilled delivery.", "16 Dec 2026"),
            ProductReview("r8", "db_amul_taaza_milk", "Divya Menon", 5, "Consistent quality for morning chai.", "11 Dec 2026")
        ),
        "db_amul_butter" to listOf(
            ProductReview("r9", "db_amul_butter", "Neha Verma", 5, "Classic Amul taste, delivered well chilled.", "15 Dec 2026")
        ),
        "db_brown_bread" to listOf(
            ProductReview("r10", "db_brown_bread", "Arjun Reddy", 4, "Soft slices and baked the same morning.", "14 Dec 2026")
        ),
        "db_fresh_paneer" to listOf(
            ProductReview("r11", "db_fresh_paneer", "Priya Kapoor", 5, "Super soft malai paneer, didn't crumble while grilling.", "15 Dec 2026"),
            ProductReview("r12", "db_fresh_paneer", "Manish Tiwari", 4, "Very fresh and milky texture.", "09 Dec 2026")
        ),
        "gs_basmati_rice" to listOf(
            ProductReview("r13", "gs_basmati_rice", "Farhan Khan", 5, "Long slender grains and lovely aroma for biryani.", "14 Dec 2026"),
            ProductReview("r14", "gs_basmati_rice", "Sunita Rao", 5, "Great price with the ₹50 OFF offer.", "12 Dec 2026")
        ),
        "gs_aashirvaad_atta" to listOf(
            ProductReview("r15", "gs_aashirvaad_atta", "Deepak Bansal", 5, "Rotis stay soft for hours.", "15 Dec 2026")
        ),
        "gs_toor_dal" to listOf(
            ProductReview("r16", "gs_toor_dal", "Lakshmi Pillai", 5, "Cooks evenly in 3 whistles, very clean unpolished dal.", "13 Dec 2026")
        ),
        "gs_sunflower_oil" to listOf(
            ProductReview("r17", "gs_sunflower_oil", "Gaurav Mehta", 4, "Light oil for daily cooking, sealed leak-free bottle.", "11 Dec 2026")
        ),
        "sb_tata_tea_gold" to listOf(
            ProductReview("r18", "sb_tata_tea_gold", "Ritu Chatterjee", 5, "Rich kadak aroma and brisk flavour.", "15 Dec 2026")
        ),
        "sb_parle_g_gold" to listOf(
            ProductReview("r19", "sb_parle_g_gold", "Nikhil Jain", 5, "Family pack stays crisp and great value.", "12 Dec 2026")
        ),
        "sb_haldiram_bhujia" to listOf(
            ProductReview("r20", "sb_haldiram_bhujia", "Shreya Deshmukh", 5, "Fresh crunch and perfect evening snack with tea.", "14 Dec 2026")
        ),
        "sb_bru_coffee" to listOf(
            ProductReview("r21", "sb_bru_coffee", "Aditya Sen", 4, "Smooth filter-style blend.", "10 Dec 2026")
        ),
        "he_surf_excel" to listOf(
            ProductReview("r22", "he_surf_excel", "Kavita Yadav", 5, "Removes tough stains easily and smells fresh.", "13 Dec 2026")
        ),
        "he_vim_gel" to listOf(
            ProductReview("r23", "he_vim_gel", "Ramesh Gupta", 4, "Thick lemon gel, a few drops clean a whole sink.", "12 Dec 2026")
        ),
        "he_dettol_liquid" to listOf(
            ProductReview("r24", "he_dettol_liquid", "Sneha Bose", 5, "Essential home hygiene staple at a good discount.", "15 Dec 2026")
        )
    )
}
