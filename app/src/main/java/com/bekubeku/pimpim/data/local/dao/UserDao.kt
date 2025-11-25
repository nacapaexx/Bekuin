package com.bekubeku.pimpim.data.local.dao

import androidx.room.*
import com.bekubeku.pimpim.data.local.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    // ✅ ADD THIS FUNCTION FOR LOGIN
    // 'COLLATE NOCASE' makes it ignore capitalization (e.g. "Habibi" == "habibi")
    @Query("SELECT * FROM users WHERE username = :username COLLATE NOCASE LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE fullName = :name LIMIT 1")
    suspend fun getUserByFullName(name: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Added conflict strategy for safety
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}