package com.bekubeku.pimpim.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val transactionId: Long = 0, // <--- MUST BE NAMED THIS

    val cashierId: String,
    val cashierName: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val amountPaid: Double,
    val changeAmount: Double,
    val transactionDate: Long,
    val items: String // JSON string
)