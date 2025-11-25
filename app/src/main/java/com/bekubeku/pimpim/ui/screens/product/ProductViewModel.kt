package com.bekubeku.pimpim.ui.screens.product

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.Product
import com.bekubeku.pimpim.data.repository.CategoryRepository
import com.bekubeku.pimpim.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    categoryRepository: CategoryRepository
) : ViewModel() {

    val products = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteProduct(product: Product) {
        viewModelScope.launch { productRepository.deleteProduct(product) }
    }

    fun saveProduct(
        id: Int,
        name: String,
        price: Double,
        stock: Int,
        categoryId: Int,
        imageUri: Uri?
    ) {
        viewModelScope.launch {
            val product = Product(
                id = if (id == 0) 0 else id,
                name = name,
                price = price,
                stock = stock,
                categoryId = categoryId,
                imageUrl = imageUri?.toString()
            )
            if (id == 0) productRepository.insertProduct(product)
            else productRepository.updateProduct(product)
        }
    }

    suspend fun getProductById(id: Int) = productRepository.getProductById(id)
}