package com.example.aesthete.ui.cart

import android.content.Context
import androidx.lifecycle.*
import com.example.aesthete.data.local.CartItemEntity
import com.example.aesthete.data.repository.ShopRepository
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {

    private val repo = ShopRepository()

    fun cartItems(context: Context): LiveData<List<CartItemEntity>> {
        return repo.observeCart(context).asLiveData()
    }

    fun plus(context: Context, productId: Int) {
        viewModelScope.launch { repo.increaseQty(context, productId) }
    }

    fun minus(context: Context, productId: Int) {
        viewModelScope.launch { repo.decreaseQty(context, productId) }
    }

    fun remove(context: Context, productId: Int) {
        viewModelScope.launch { repo.removeItem(context, productId) }
    }
}
