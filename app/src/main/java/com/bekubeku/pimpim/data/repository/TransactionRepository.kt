package com.bekubeku.pimpim.data.repository

import androidx.room.withTransaction
import com.bekubeku.pimpim.data.local.BekuBekuDatabase
import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.data.local.entity.TransactionItem
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val db: BekuBekuDatabase
) {
    // ---------------------------------------------------------
    // ✅ THIS IS THE MISSING LINK FOR YOUR HISTORY SCREEN
    // ---------------------------------------------------------
    fun getAllTransactions(): Flow<List<Transaction>> {
        return db.transactionDao().getAllTransactions()
    }
    // ---------------------------------------------------------

    suspend fun insertTransaction(transaction: Transaction): Long {
        return db.transactionDao().insertTransaction(transaction)
    }

    suspend fun getTransactionById(id: Long): Transaction? {
        return db.transactionDao().getTransactionById(id)
    }

    fun getTodayTransactions(): Flow<List<Transaction>> {
        return db.transactionDao().getTodayTransactions()
    }

    fun getTransactionsForLast7Days(): Flow<List<Transaction>> {
        val calendar = Calendar.getInstance()

        // ✅ FIX: Set 'endDate' to the END of today (23:59:59)
        // This ensures transactions made AFTER the app started are still included.
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endDate = calendar.timeInMillis

        // Go back 7 days
        calendar.add(Calendar.DAY_OF_YEAR, -7)

        // Set 'startDate' to the BEGINNING of that day (00:00:00)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startDate = calendar.timeInMillis

        // Call the DAO function that filters between dates
        return db.transactionDao().getTransactionsBetweenDates(startDate, endDate)
    }

    suspend fun processTransaction(transaction: Transaction, items: List<TransactionItem>): Result<Unit> = runCatching {
        db.withTransaction {
            val transactionDao = db.transactionDao()
            val transactionItemDao = db.transactionItemDao()
            val productDao = db.productDao()

            val transactionId = transactionDao.insertTransaction(transaction)
            val itemsWithTransactionId = items.map { it.copy(transactionId = transactionId) }
            transactionItemDao.insertTransactionItems(itemsWithTransactionId)

            for (item in itemsWithTransactionId) {
                val product = productDao.getProductById(item.productId)
                if (product != null) {
                    if (product.stock >= item.quantity) {
                        val updatedStock = product.stock - item.quantity
                        productDao.updateProduct(product.copy(stock = updatedStock))
                    } else {
                        throw IllegalStateException("Stok untuk produk ${product.name} tidak mencukupi.")
                    }
                } else {
                    throw IllegalStateException("Produk dengan ID ${item.productId} tidak ditemukan.")
                }
            }
        }
    }
}