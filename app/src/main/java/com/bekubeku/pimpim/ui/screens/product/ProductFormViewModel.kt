package com.bekubeku.pimpim.ui.screens.product

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.Category
import com.bekubeku.pimpim.data.local.entity.Product
import com.bekubeku.pimpim.data.repository.CategoryRepository
import com.bekubeku.pimpim.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    object Success : FormState()
    data class Error(val message: String) : FormState()
}

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState = _formState.asStateFlow()

    private val _product = MutableStateFlow<Product?>(null)
    val product = _product.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    init {
        viewModelScope.launch {
            // Load categories once
            _categories.value = categoryRepository.getAllCategories().first()
        }
    }

    fun loadProduct(productId: Int) {
        if (productId != 0) {
            viewModelScope.launch {
                _product.value = productRepository.getProductById(productId)
            }
        }
    }

    fun saveProduct(id: Int, name: String, categoryId: Int, price: String, stock: String, imageUri: Uri?) {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            val priceDouble = price.toDoubleOrNull()
            val stockInt = stock.toIntOrNull()

            if (name.isBlank() || categoryId == 0 || priceDouble == null || stockInt == null) {
                _formState.value = FormState.Error("Semua field harus diisi dengan benar")
                return@launch
            }

            if (stockInt < 0) {
                _formState.value = FormState.Error("Stok tidak boleh negatif")
                return@launch
            }

            // ✅ FIX: Logic to ensure we save a valid Local File Path
            var finalImagePath: String? = null

            // Check if we have a URI (either new or existing)
            if (imageUri != null) {
                // Case 1: It's a "content://" URI (New image from Gallery/Camera)
                if (imageUri.scheme == "content") {
                    val savedFile = copyUriToInternalStorage(imageUri)
                    if (savedFile != null) {
                        // Save the absolute path: "/data/user/0/.../files/img_123.jpg"
                        finalImagePath = savedFile.absolutePath
                    }
                }
                // Case 2: It's a "file://" URI (Existing image being re-saved)
                else if (imageUri.scheme == "file") {
                    finalImagePath = imageUri.path
                }
                // Case 3: It's already a path string, just ensure it's not null
                else {
                    finalImagePath = imageUri.path ?: imageUri.toString()
                }
            } else {
                // If imageUri is null, check if we are editing an existing product and keep its old image
                if (id != 0 && _product.value != null) {
                    finalImagePath = _product.value?.imagePath
                }
            }

            val productToSave = Product(
                id = id,
                name = name,
                categoryId = categoryId,
                price = priceDouble,
                stock = stockInt,
                imagePath = finalImagePath // This is now a clean file path
            )

            if (id == 0) {
                productRepository.insertProduct(productToSave)
            } else {
                productRepository.updateProduct(productToSave)
            }
            _formState.value = FormState.Success
        }
    }

    // ✅ Helper function to copy image to app's private storage
    private fun copyUriToInternalStorage(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null

            // Create a unique file name so we don't overwrite previous images
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)

            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteProduct() {
        viewModelScope.launch {
            product.value?.let {
                _formState.value = FormState.Loading
                productRepository.deleteProduct(it)
                _formState.value = FormState.Success
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormState.Idle
    }
}