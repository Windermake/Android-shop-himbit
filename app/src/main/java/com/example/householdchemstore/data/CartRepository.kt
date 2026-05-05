package com.example.householdchemstore.data

import com.example.householdchemstore.data.local.CartDao
import com.example.householdchemstore.data.local.CartItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepository(
    private val cartDao: CartDao
) {
    fun observeCartItems(): Flow<List<CartItem>> {
        return cartDao.observeCartItems().map { entities ->
            entities.mapNotNull { entity ->
                ProductRepository.products
                    .find { it.id == entity.productId }
                    ?.let { product -> CartItem(product = product, quantity = entity.quantity) }
            }
        }
    }

    suspend fun upsertQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteByProductId(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun clearCart() {
        cartDao.clear()
    }
}
