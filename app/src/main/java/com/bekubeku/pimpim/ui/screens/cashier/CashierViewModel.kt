package com.bekubeku.pimpim.ui.screens.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.User
import com.bekubeku.pimpim.data.repository.UserRepository
import com.bekubeku.pimpim.utils.PasswordHasher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CashierViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    val cashiers = userRepository.getAllUsers()
        .map { users -> users.filter { it.role == "KASIR" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteCashier(user: User) {
        viewModelScope.launch {
            userRepository.deleteUser(user)
        }
    }

    fun saveCashier(
        id: Int,
        fullName: String,
        phoneNumber: String,
        password: String?
    ) {
        viewModelScope.launch {
            if (id == 0) {
                val passwordHash = PasswordHasher.hash(password ?: "12345")
                userRepository.insertUser(
                    User(
                        username = fullName,
                        fullName = fullName,
                        phoneNumber = phoneNumber,
                        passwordHash = passwordHash,
                        role = "KASIR"
                    )
                )
            } else {
                val existingUser = userRepository.getAllUsers().first().find { it.id == id }
                existingUser?.let { user ->
                    val updatedUser = user.copy(
                        username = fullName,
                        fullName = fullName,
                        phoneNumber = phoneNumber,
                        passwordHash = if (password.isNullOrBlank()) user.passwordHash else PasswordHasher.hash(password)
                    )
                    userRepository.updateUser(updatedUser)
                }
            }
        }
    }

    suspend fun getCashierById(id: Int): User? {
        return userRepository.getAllUsers().first().find { it.id == id }
    }
}