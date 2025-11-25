package com.bekubeku.pimpim.data.repository

import com.bekubeku.pimpim.data.local.dao.CategoryDao
import com.bekubeku.pimpim.data.local.entity.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()
    suspend fun insertCategory(category: Category) = categoryDao.insertCategory(category)
    suspend fun insertCategories(categories: List<Category>) = categoryDao.insertCategories(categories)
}