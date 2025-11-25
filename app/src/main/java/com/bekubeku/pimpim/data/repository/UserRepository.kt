package com.bekubeku.pimpim.data.repository

import com.bekubeku.pimpim.data.local.dao.UserDao
import com.bekubeku.pimpim.data.local.entity.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val userDao: UserDao
) {
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    // ✅ ADD THIS: This connects the Repository to the new DAO function
    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)

    // You can keep this, but don't use it for Login
    suspend fun getUserByFullName(name: String): User? = userDao.getUserByFullName(name)

    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    suspend fun getUserCount(): Int = userDao.getUserCount()
}