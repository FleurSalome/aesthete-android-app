package com.example.aesthete.ui.shop

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aesthete.data.remote.ProductDto
import com.example.aesthete.data.repository.ShopRepository
import kotlinx.coroutines.launch

class ShopViewModel : ViewModel() {

    private val repo = ShopRepository()

    private val _products = MutableLiveData<List<ProductDto>>()
    val products: LiveData<List<ProductDto>> = _products

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadProducts() {
        if (_products.value != null) return

        _loading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                _products.value = repo.getProducts()
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }
}
