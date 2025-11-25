package com.bekubeku.pimpim.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = Transaction::class,
            parentColumns = ["transactionId"], // <--- CHANGE THIS from "id" to "transactionId"
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TransactionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // This is the ID for the item itself
    val transactionId: Long, // This links to the parent Transaction
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val price: Double,
    val subtotal: Double
)