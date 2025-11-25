package com.bekubeku.pimpim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import com.bekubeku.pimpim.data.local.entity.TransactionItem

@Dao
interface TransactionItemDao {
    @Insert
    suspend fun insertTransactionItems(items: List<TransactionItem>)
}