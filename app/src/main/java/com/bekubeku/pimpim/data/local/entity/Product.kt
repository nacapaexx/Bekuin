package com.bekubeku.pimpim.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val stock: Int,
    val categoryId: Int,
    val imageUrl: String? = null,
    val imagePath: String? = null
)