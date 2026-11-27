package com.example.productsapp.viewmodels

import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsapp.Product
import com.example.productsapp.repositories.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val products: StateFlow<List<Product>> =
        _searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    repository.allProducts
                } else {
                    repository.searchProducts(query)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun onSearchChanged(query: String) {
        _searchQuery.value = query
    }

    suspend fun addProduct(product: Product) {
        repository.insertProduct(product)
    }


    private val _selectedProduct = MutableStateFlow<Product?>(value=null)
    var selectetProduct : StateFlow<Product?> = _selectedProduct.asStateFlow()

    fun loadProducts(productId: Long)
    {
        viewModelScope.launch {
            repository.getProductsById((productId))
                .collect {
                    product-> _selectedProduct.value = product

                }
        }
    }


    suspend fun editProduct(product: Product) {
        repository.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        repository.deleteProduct(product)
    }
}