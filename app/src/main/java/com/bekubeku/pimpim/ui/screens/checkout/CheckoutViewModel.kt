package com.bekubeku.pimpim.ui.screens.checkout

import android.content.Context
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.R
import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.data.local.entity.TransactionItem
import com.bekubeku.pimpim.data.repository.ProductRepository
import com.bekubeku.pimpim.data.repository.TransactionRepository
import com.bekubeku.pimpim.domain.model.CartItem
import com.bekubeku.pimpim.utils.PreferencesManager
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted


@HiltViewModel
class CheckoutViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val productRepository: ProductRepository,
    private val preferencesManager: PreferencesManager,
    private val gson: Gson
) : ViewModel() {

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()
    val totalAmount = cart
        .map { list -> list.sumOf { it.subtotal } }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            0.0
        )
    private val _paymentMethod = MutableStateFlow("TUNAI")
    val paymentMethod = _paymentMethod.asStateFlow()

    private val _amountPaid = MutableStateFlow("")
    val amountPaid = _amountPaid.asStateFlow()

    private val _transactionCompleted = MutableStateFlow<Long?>(null)
    val transactionCompleted = _transactionCompleted.asStateFlow()

    // FUNGSI PENTING: Terima cart dari CatalogScreen
    fun loadCartFromCatalog(items: List<CartItem>) {
        _cart.value = items
    }

    fun updateQuantity(item: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            _cart.value = _cart.value.filter { it.productId != item.productId }
        } else {
            _cart.value = _cart.value.map {
                if (it.productId == item.productId) it.copy(quantity = newQuantity) else it
            }
        }
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun setAmountPaid(amount: String) {
        _amountPaid.value = amount.replace(Regex("[^\\d]"), "") // hanya angka
    }

    fun getChangeAmount(): Double {
        val total = getTotalAmount()
        val paid = _amountPaid.value.toDoubleOrNull() ?: 0.0
        return (paid - total).coerceAtLeast(0.0)
    }

    fun clearCart() {
        _cart.value = emptyList()
    }
    fun getTotalAmount(): Double {
        return _cart.value.sumOf { it.subtotal }
    }

    fun processPayment(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val total = getTotalAmount()
                val method = _paymentMethod.value
                val paid = if (method == "TUNAI") (_amountPaid.value.toDoubleOrNull() ?: 0.0) else total
                val change = if (method == "TUNAI") getChangeAmount() else 0.0

                // Validasi pembayaran tunai
                if (method == "TUNAI" && paid < total) {
                    return@launch
                }

                // Update stok produk
                _cart.value.forEach { cartItem ->
                    val product = productRepository.getProductById(cartItem.productId)
                    product?.let {
                        val newStock = it.stock - cartItem.quantity
                        if (newStock >= 0) {
                            productRepository.updateProduct(it.copy(stock = newStock))
                        }
                    }
                }

                // Buat list item transaksi
                val transactionItems = _cart.value.map { cartItem ->
                    TransactionItem(
                        transactionId = 0,
                        productId = cartItem.productId,
                        productName = cartItem.productName,
                        quantity = cartItem.quantity,
                        price = cartItem.price,
                        subtotal = cartItem.subtotal
                    )
                }

                // Simpan transaksi ke database
                val transaction = Transaction(
                    // FIX: Added .toString() because getUserId() returns Int but Transaction expects String
                    cashierId = preferencesManager.getUserId().toString(),
                    cashierName = preferencesManager.getUserName(),
                    totalAmount = total,
                    paymentMethod = method,
                    amountPaid = paid,
                    changeAmount = change,
                    transactionDate = System.currentTimeMillis(),
                    items = gson.toJson(transactionItems)
                )

                val transactionId = transactionRepository.insertTransaction(transaction)

                // Mainkan suara cash register
                try {
                    val mediaPlayer = MediaPlayer.create(context, R.raw.cash_register)
                    mediaPlayer?.start()
                    mediaPlayer?.setOnCompletionListener { it.release() }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // Berhasil
                _transactionCompleted.value = transactionId
                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Reset jika ViewModel di-destroy (opsional)
        if (_transactionCompleted.value == null) {
            clearCart()
        }
    }
}