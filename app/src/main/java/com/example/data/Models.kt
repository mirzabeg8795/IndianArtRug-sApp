package com.example.data

import com.example.R

// WooCommerce REST API Product Models
data class WooProduct(
    val id: Int,
    val name: String,
    val slug: String = "",
    val description: String = "",
    val short_description: String = "",
    val price: String,
    val regular_price: String = "",
    val sale_price: String = "",
    val on_sale: Boolean = false,
    val stock_status: String = "instock", // "instock", "outofstock"
    val images: List<WooImage> = emptyList(),
    val categories: List<WooCategory> = emptyList(),
    // Helper local image resource for fallback mock items
    val localImageResId: Int? = null
) {
    val displayPrice: String
        get() = if (price.isNotEmpty()) "$$price" else "$0.00"
    
    val cleanDescription: String
        get() = description.replace(Regex("<[^>]*>"), "") // Basic HTML tag stripper
}

data class WooImage(
    val id: Int = 0,
    val src: String
)

data class WooCategory(
    val id: Int = 0,
    val name: String,
    val slug: String = ""
)

// Local E-commerce Models
data class CartItem(
    val product: WooProduct,
    val quantity: Int
) {
    val totalCost: Double
        get() = (product.price.toDoubleOrNull() ?: 0.0) * quantity
}

data class SyncConfig(
    val siteUrl: String = "",
    val consumerKey: String = "",
    val consumerSecret: String = "",
    val isConnected: Boolean = false
)

data class UserSession(
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val email: String = "",
    val token: String = "",
    val avatarUrl: String = ""
)

data class WooCustomer(
    val id: Int = 0,
    val email: String = "",
    val first_name: String = "",
    val last_name: String = "",
    val username: String = "",
    val avatar_url: String = ""
)

data class WooCustomerRequest(
    val email: String,
    val first_name: String = "",
    val last_name: String = "",
    val username: String = ""
)

// WooCommerce REST API Order Models
data class WooOrderLineItem(
    val product_id: Int,
    val quantity: Int,
    val variation_id: Int? = null
)

data class WooAddress(
    val first_name: String = "",
    val last_name: String = "",
    val address_1: String = "",
    val address_2: String = "",
    val city: String = "",
    val state: String = "",
    val postcode: String = "",
    val country: String = "",
    val email: String = "",
    val phone: String = ""
)

data class WooOrderRequest(
    val payment_method: String = "bacs",
    val payment_method_title: String = "Direct Bank Transfer",
    val set_paid: Boolean = false,
    val billing: WooAddress,
    val shipping: WooAddress,
    val line_items: List<WooOrderLineItem>,
    val customer_note: String = ""
)

data class WooOrderResponse(
    val id: Int,
    val status: String,
    val total: String,
    val order_key: String = ""
)

// Premium Handcrafted Rugs Mock Data (Highly Detailed Fallbacks)
object MockRugData {
    val categories = listOf(
        WooCategory(101, "Persian Rugs", "persian-rugs"),
        WooCategory(102, "Indian Art Rugs", "indian-art-rugs"),
        WooCategory(103, "Modern Wool Rugs", "modern-wool-rugs"),
        WooCategory(104, "Silk Masterpieces", "silk-masterpieces")
    )

    val products = listOf(
        WooProduct(
            id = 1,
            name = "Royal Kashan Silk Masterpiece",
            slug = "royal-kashan-silk-masterpiece",
            description = "This antique-inspired Royal Kashan rug features an intricate floral medallion in rich crimson and imperial gold tones. Hand-knotted over 14 months by master weavers in Kashmir using the finest silk and long-staple New Zealand wool. Its ultra-high knot density provides unmatched clarity and a velvety luster that catches the light beautifully from any angle.",
            short_description = "Hand-knotted Kashmiri silk and wool masterwork featuring classic Royal Kashan medallion.",
            price = "4250.00",
            regular_price = "4800.00",
            sale_price = "4250.00",
            on_sale = true,
            stock_status = "instock",
            images = listOf(WooImage(1, "https://indianartrugs.com/wp-content/uploads/kashan.jpg")),
            categories = listOf(categories[0], categories[3]),
            localImageResId = R.drawable.img_rug_kashan
        ),
        WooProduct(
            id = 2,
            name = "Jaipur Artisan Hand-Woven Wool Rug",
            slug = "jaipur-artisan-hand-woven-wool-rug",
            description = "A stunning contemporary geometric piece featuring a subtle, sophisticated neutral color palette. Loom-woven in Jaipur using hand-carded high-altitude wool, this carpet blends ancient organic weaving textures with modern minimal design. Ideal for luxurious living spaces seeking understated warmth and extreme tactile comfort.",
            short_description = "Modern geometric luxury rug crafted with organic hand-carded wool.",
            price = "1850.00",
            regular_price = "1850.00",
            sale_price = "",
            on_sale = false,
            stock_status = "instock",
            images = listOf(WooImage(2, "https://indianartrugs.com/wp-content/uploads/jaipur.jpg")),
            categories = listOf(categories[1], categories[2]),
            localImageResId = R.drawable.img_rug_jaipur
        ),
        WooProduct(
            id = 3,
            name = "Imperial Isfahan Medallion Wool Carpet",
            slug = "imperial-isfahan-medallion-wool-carpet",
            description = "Woven by second-generation weavers in India, this spectacular Isfahan-style carpet features an intricate navy and cream central pattern, framed by wide borders decorated with fine arabesques. Made from 100% premium wool with natural vegetable-based dyes, ensuring rich color fastness that deepens and softens with age.",
            short_description = "Timeless Navy & Cream Isfahan arabesque wool carpet.",
            price = "2950.00",
            regular_price = "3400.00",
            sale_price = "2950.00",
            on_sale = true,
            stock_status = "instock",
            images = emptyList(),
            categories = listOf(categories[0]),
            localImageResId = R.drawable.img_rug_banner
        ),
        WooProduct(
            id = 4,
            name = "Contemporary Abstract Sand Art Rug",
            slug = "contemporary-abstract-sand-art-rug",
            description = "A striking modern minimalist wool rug inspired by the ripples of desert sand dunes. Hand-tufted with varying pile heights to create a captivating three-dimensional relief texture. Beautifully finished with subtle charcoal and golden accent threads.",
            short_description = "Abstract hand-tufted textured modern rug.",
            price = "1500.00",
            regular_price = "1500.00",
            sale_price = "",
            on_sale = false,
            stock_status = "instock",
            images = emptyList(),
            categories = listOf(categories[2]),
            localImageResId = R.drawable.img_rug_jaipur
        )
    )
}
