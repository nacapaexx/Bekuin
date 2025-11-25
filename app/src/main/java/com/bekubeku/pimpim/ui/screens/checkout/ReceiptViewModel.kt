package com.bekubeku.pimpim.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.data.local.entity.TransactionItem
import com.bekubeku.pimpim.data.repository.TransactionRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReceiptViewModel @Inject constructor(
    private val repository: TransactionRepository,
    private val gson: Gson
) : ViewModel() {

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction

    private val _items = MutableStateFlow<List<TransactionItem>>(emptyList())
    val items: StateFlow<List<TransactionItem>> = _items

    // ✅ CHANGED: 'id' is now Long (was Int)
    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val tx = repository.getTransactionById(id)
            _transaction.value = tx

            // Parse the items JSON string back into a List object
            tx?.let {
                try {
                    if (it.items.isNotEmpty()) {
                        val type = object : TypeToken<List<TransactionItem>>() {}.type
                        val parsedItems: List<TransactionItem> = gson.fromJson(it.items, type)
                        _items.value = parsedItems
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}