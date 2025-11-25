package com.bekubeku.pimpim.data.local.dao

import androidx.room.*
import com.bekubeku.pimpim.data.local.entity.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Insert
    suspend fun insertCategory(category: Category)

    @Insert
    suspend fun insertCategories(categories: List<Category>)
}