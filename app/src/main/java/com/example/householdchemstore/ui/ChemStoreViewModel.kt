package com.example.householdchemstore.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.householdchemstore.data.CartRepository
import com.example.householdchemstore.data.DeliveryType
import com.example.householdchemstore.data.OrderForm
import com.example.householdchemstore.data.Product
import com.example.householdchemstore.data.ProductRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChemStoreViewModel(
    private val cartRepository: CartRepository
) : ViewModel() {
    var state by mutableStateOf(AppState(products = ProductRepository.products))
        private set

    val categories: List<String> = ProductRepository.categories

    init {
        viewModelScope.launch {
            cartRepository.observeCartItems().collectLatest { cartItems ->
                state = state.copy(cartItems = cartItems)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        state = state.copy(searchQuery = query)
    }

    fun onCategorySelected(category: String) {
        state = state.copy(selectedCategory = category)
    }

    fun selectProduct(product: Product) {
        state = state.copy(selectedProduct = product)
    }

    fun addToCart(product: Product) {
        val currentQuantity = state.cartItems.find { it.product.id == product.id }?.quantity ?: 0
        viewModelScope.launch {
            cartRepository.upsertQuantity(product.id, currentQuantity + 1)
        }
    }

    fun increaseQuantity(productId: Int) {
        val currentQuantity = state.cartItems.find { it.product.id == productId }?.quantity ?: return
        viewModelScope.launch {
            cartRepository.upsertQuantity(productId, currentQuantity + 1)
        }
    }

    fun decreaseQuantity(productId: Int) {
        val currentQuantity = state.cartItems.find { it.product.id == productId }?.quantity ?: return
        viewModelScope.launch {
            cartRepository.upsertQuantity(productId, currentQuantity - 1)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            cartRepository.upsertQuantity(productId, 0)
        }
    }

    fun updateOrderName(value: String) {
        state = state.copy(orderForm = state.orderForm.copy(customerName = value), orderConfirmed = false)
    }

    fun updateOrderPhone(value: String) {
        state = state.copy(orderForm = state.orderForm.copy(phone = value), orderConfirmed = false)
    }

    fun updateOrderAddress(value: String) {
        state = state.copy(orderForm = state.orderForm.copy(address = value), orderConfirmed = false)
    }

    fun updateDeliveryType(type: DeliveryType) {
        state = state.copy(orderForm = state.orderForm.copy(deliveryType = type), orderConfirmed = false)
    }

    fun submitOrder() {
        if (state.orderForm.customerName.isBlank() || state.orderForm.phone.isBlank() || state.cartItems.isEmpty()) {
            return
        }

        viewModelScope.launch {
            cartRepository.clearCart()
            state = state.copy(
                orderForm = OrderForm(deliveryType = DeliveryType.DELIVERY),
                orderConfirmed = true
            )
        }
    }
}

class ChemStoreViewModelFactory(
    private val cartRepository: CartRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChemStoreViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChemStoreViewModel(cartRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
