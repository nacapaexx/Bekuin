package com.bekubeku.pimpim.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.Category
import com.bekubeku.pimpim.data.local.entity.Product
import com.bekubeku.pimpim.data.repository.CategoryRepository
import com.bekubeku.pimpim.data.repository.ProductRepository
import com.bekubeku.pimpim.domain.model.CartItem
import com.bekubeku.pimpim.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart = _cart.asStateFlow()

    val filteredProducts = combine(products, selectedCategoryId, searchQuery) { prods, catId, query ->
        prods.filter { product ->
            val matchesCategory = catId == null || product.categoryId == catId
            val matchesSearch = query.isBlank() || product.name.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItemCount = cart.map { it.sumOf { item -> item.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userName = preferencesManager.getUserName()
    val userRole = preferencesManager.getUserRole()

    init {
        viewModelScope.launch {
            productRepository.getAllProducts().collect { _products.value = it }
        }
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { _categories.value = it }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    // ✅ FIXED: Use .copy() to ensure StateFlow detects the update
    fun addToCart(product: Product): Boolean {
        val currentCart = _cart.value.toMutableList()

        // Find the INDEX of the item
        val index = currentCart.indexOfFirst { it.productId == product.id }

        if (index != -1) {
            // Item exists
            val existingItem = currentCart[index]
            if (existingItem.quantity < existingItem.maxStock) {
                // ✅ CRITICAL FIX: Replace the item with a COPY
                // This forces Compose to realize the item has changed
                currentCart[index] = existingItem.copy(quantity = existingItem.quantity + 1)
                _cart.value = currentCart
                return true
            } else {
                return false // Max stock reached
            }
        } else {
            // New Item
            if (product.stock > 0) {
                currentCart.add(
                    CartItem(
                        productId = product.id,
                        productName = product.name,
                        price = product.price,
                        quantity = 1,
                        maxStock = product.stock
                    )
                )
                _cart.value = currentCart
                return true
            }
        }
        return false
    }

    fun updateCartItemQuantity(productId: Int, newQuantity: Int) {
        val currentCart = _cart.value.toMutableList()
        val index = currentCart.indexOfFirst { it.productId == productId }

        if (index != -1) {
            val item = currentCart[index]
            if (newQuantity <= 0) {
                currentCart.removeAt(index)
            } else if (newQuantity <= item.maxStock) {
                // ✅ Apply the same fix here (Use .copy)
                currentCart[index] = item.copy(quantity = newQuantity)
            }
        }
        _cart.value = currentCart
    }

    fun getCart() = _cart.value

    fun clearCart() {
        _cart.value = emptyList()
    }
}