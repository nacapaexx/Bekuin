package com.bekubeku.pimpim.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    // ✅ Added this field
    val username: String,

    val fullName: String,
    val phoneNumber: String,
    val passwordHash: String,
    val role: String
)