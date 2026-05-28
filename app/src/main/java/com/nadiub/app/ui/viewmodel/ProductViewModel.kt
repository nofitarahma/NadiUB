package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.model.Product
import com.nadiub.app.data.repository.ProductRepository
import com.nadiub.app.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _productListState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productListState: StateFlow<Resource<List<Product>>> = _productListState

    private val _insertState = MutableStateFlow<Resource<Unit>?>(null)
    val insertState: StateFlow<Resource<Unit>?> = _insertState

    fun getProductsByUmkmId(umkmId: String) {
        viewModelScope.launch {
            repository.getProductsByUmkmId(umkmId).collect { result ->
                _productListState.value = result
            }
        }
    }

    fun insertProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product).collect { result ->
                _insertState.value = result
            }
        }
    }

    fun resetInsertState() {
        _insertState.value = null
    }
}