package com.bekubeku.pimpim.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.data.local.entity.TransactionItem
import com.bekubeku.pimpim.data.repository.TransactionRepository
import com.bekubeku.pimpim.utils.PreferencesManager
import com.github.mikephil.charting.data.BarEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val preferencesManager: PreferencesManager,
    private val gson: Gson
) : ViewModel() {

    val userName = preferencesManager.getUserName()

    private val _weeklySalesData = MutableStateFlow<List<BarEntry>>(emptyList())
    val weeklySalesData = _weeklySalesData.asStateFlow()

    private val _topSellingProducts = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val topSellingProducts = _topSellingProducts.asStateFlow()

    val todaySales = transactionRepository.getTodayTransactions()
        .map { transactions -> transactions.sumOf { it.totalAmount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayTransactionCount = transactionRepository.getTodayTransactions()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            transactionRepository.getTransactionsForLast7Days().collect { transactions ->
                processWeeklyData(transactions)
                processTopSellingProducts(transactions)
            }
        }
    }

    private fun processWeeklyData(transactions: List<Transaction>) {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEE", Locale.getDefault())

        // Map to store sales for specific day names (e.g., "Mon" -> 50000.0)
        val salesByDay = mutableMapOf<String, Double>()

        // 1. Initialize the last 7 days with 0.0
        for (i in 0..6) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayName = dateFormat.format(calendar.time)
            salesByDay[dayName] = 0.0
        }

        // 2. Fill in actual sales data
        transactions.forEach { transaction ->
            val dayName = dateFormat.format(Date(transaction.transactionDate))
            if (salesByDay.containsKey(dayName)) {
                salesByDay[dayName] = (salesByDay[dayName] ?: 0.0) + transaction.totalAmount
            }
        }

        // 3. Create Entries for the Chart (Index 0 to 6)
        // We must iterate in the same order as the Chart Labels (6 days ago -> Today)
        val entries = mutableListOf<BarEntry>()
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayName = dateFormat.format(calendar.time)

            // X = index (0,1,2...), Y = Amount
            val xIndex = (6 - i).toFloat()
            val yAmount = salesByDay[dayName]?.toFloat() ?: 0f

            entries.add(BarEntry(xIndex, yAmount))
        }

        _weeklySalesData.value = entries
    }

    private fun processTopSellingProducts(transactions: List<Transaction>) {
        val productQuantities = mutableMapOf<String, Int>()
        val itemType = object : TypeToken<List<TransactionItem>>() {}.type

        transactions.forEach { transaction ->
            try {
                val items: List<TransactionItem> = gson.fromJson(transaction.items, itemType)
                items.forEach { item ->
                    productQuantities[item.productName] = (productQuantities[item.productName] ?: 0) + item.quantity
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        _topSellingProducts.value = productQuantities.toList()
            .sortedByDescending { it.second }
            .take(5)
    }
}