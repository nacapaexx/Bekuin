package com.bekubeku.pimpim.data.local.dao

import androidx.room.*
import com.bekubeku.pimpim.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE DATE(transactionDate/1000, 'unixepoch', 'localtime') = DATE('now', 'localtime') ORDER BY transactionDate DESC")
    fun getTodayTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE transactionDate BETWEEN :startDate AND :endDate")
    fun getTransactionsBetweenDates(startDate: Long, endDate: Long): Flow<List<Transaction>>

    @Insert
    suspend fun insertTransaction(transaction: Transaction): Long

    // --- FIX IS HERE ---
    // 1. Changed 'WHERE id' to 'WHERE transactionId'
    // 2. Changed parameter type to Long (to match your Entity)
    @Query("SELECT * FROM transactions WHERE transactionId = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): Transaction?
}