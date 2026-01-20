package com.example.aesthete.ui.details

import android.content.Context
import androidx.lifecycle.*
import com.example.aesthete.data.remote.ProductDto
import com.example.aesthete.data.repository.ShopRepository
import kotlinx.coroutines.launch

class ProductDetailsViewModel : ViewModel() {

    private val repo = ShopRepository()

    private val _product = MutableLiveData<ProductDto?>()
    val product: LiveData<ProductDto?> = _product

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadProduct(productId: Int) {
        if (productId <= 0) {
            _error.value = "Invalid product id"
            return
        }
        _loading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                _product.value = repo.getProductById(productId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load product"
            } finally {
                _loading.value = false
            }
        }
    }

    fun addCurrentProductToCart(context: Context) {
        val p = _product.value ?: return
        viewModelScope.launch {
            repo.addToCart(context, p)
        }
    }
}
