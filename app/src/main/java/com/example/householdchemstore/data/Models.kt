package com.example.householdchemstore.data

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    val volume: String,
    val inStock: Boolean,
    val imageEmoji: String
)

data class CartItem(
    val product: Product,
    val quantity: Int
)

data class OrderForm(
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    val deliveryType: DeliveryType = DeliveryType.DELIVERY
)

enum class DeliveryType(val title: String) {
    DELIVERY("Доставка"),
    PICKUP("Самовывоз")
}
