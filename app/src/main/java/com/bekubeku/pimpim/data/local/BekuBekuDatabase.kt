package com.bekubeku.pimpim.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bekubeku.pimpim.data.local.dao.*
import com.bekubeku.pimpim.data.local.entity.*

@Database(
    entities = [User::class, Category::class, Product::class, Transaction::class, TransactionItem::class],
    // ✅ CHANGE THIS FROM 1 TO 2
    version = 2,
    exportSchema = false
)
abstract class BekuBekuDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionItemDao(): TransactionItemDao
}