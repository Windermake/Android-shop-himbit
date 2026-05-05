package com.example.householdchemstore.ui

import com.example.householdchemstore.data.CartItem
import com.example.householdchemstore.data.OrderForm
import com.example.householdchemstore.data.Product

data class AppState(
    val products: List<Product> = emptyList(),
    val selectedCategory: String = "Все",
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val selectedProduct: Product? = null,
    val orderForm: OrderForm = OrderForm(),
    val orderConfirmed: Boolean = false
) {
    val filteredProducts: List<Product>
        get() = products.filter { product ->
            val categoryMatch = selectedCategory == "Все" || product.category == selectedCategory
            val searchMatch = searchQuery.isBlank() || product.name.contains(searchQuery, ignoreCase = true)
            categoryMatch && searchMatch
        }

    val cartTotal: Double
        get() = cartItems.sumOf { it.product.price * it.quantity }

    val cartCount: Int
        get() = cartItems.sumOf { it.quantity }
}
