package com.example.aesthete.data.repository

import android.content.Context
import com.example.aesthete.data.local.AppDatabase
import com.example.aesthete.data.local.CartItemEntity
import com.example.aesthete.data.remote.ProductDto
import com.example.aesthete.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

class ShopRepository {

    // --- Networking ---
    suspend fun getProducts(): List<ProductDto> =
        RetrofitClient.api.getProducts()

    suspend fun getProductById(id: Int): ProductDto =
        RetrofitClient.api.getProductById(id)

    // --- Room Cart ---
    private fun dao(context: Context) = AppDatabase.get(context).cartDao()

    fun observeCart(context: Context): Flow<List<CartItemEntity>> =
        dao(context).observeCartItems()

    suspend fun addToCart(context: Context, product: ProductDto) {
        val existing = dao(context).getItem(product.id)
        if (existing == null) {
            dao(context).upsert(
                CartItemEntity(
                    productId = product.id,
                    title = product.title,
                    imageUrl = product.imageUrl,
                    price = product.price,
                    quantity = 1
                )
            )
        } else {
            dao(context).update(existing.copy(quantity = existing.quantity + 1))
        }
    }

    suspend fun increaseQty(context: Context, productId: Int) {
        val item = dao(context).getItem(productId) ?: return
        dao(context).update(item.copy(quantity = item.quantity + 1))
    }

    suspend fun decreaseQty(context: Context, productId: Int) {
        val item = dao(context).getItem(productId) ?: return
        val newQty = item.quantity - 1
        if (newQty <= 0) dao(context).deleteById(productId)
        else dao(context).update(item.copy(quantity = newQty))
    }

    suspend fun removeItem(context: Context, productId: Int) {
        dao(context).deleteById(productId)
    }
}
