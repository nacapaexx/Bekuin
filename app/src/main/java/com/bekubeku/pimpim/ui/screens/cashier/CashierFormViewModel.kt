package com.bekubeku.pimpim.ui.screens.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.User
import com.bekubeku.pimpim.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import javax.inject.Inject

// Menggunakan kembali FormState dari modul product
import com.bekubeku.pimpim.ui.screens.product.FormState

@HiltViewModel
class CashierFormViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState = _formState.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun loadUser(userId: Int) {
        if (userId != 0) {
            viewModelScope.launch {
                val result = userRepository.getUserById(userId)
                _user.value = userRepository.getUserById(userId)
            }
        }
    }

    fun saveUser(id: Int, username: String, password_plain: String, role: String, phoneNumber: String) {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            if (username.isBlank() || role.isBlank()) {
                _formState.value = FormState.Error("Username dan Role tidak boleh kosong")
                return@launch
            }

            // Cek duplikasi username jika membuat user baru
            if (id == 0) {
                // ✅ UPDATED: Check against username column, not fullName
                if (userRepository.getUserByUsername(username) != null) {
                    _formState.value = FormState.Error("Username sudah digunakan")
                    return@launch
                }
                if (password_plain.isBlank()){
                    _formState.value = FormState.Error("Password tidak boleh kosong untuk user baru")
                    return@launch
                }
            }

            val userToSave: User
            if (id == 0) { // User baru
                val hashedPassword = BCrypt.hashpw(password_plain, BCrypt.gensalt())

                // ✅ FIX 1: Added 'username = username'
                userToSave = User(
                    username = username,
                    fullName = username,
                    passwordHash = hashedPassword,
                    role = role,
                    phoneNumber = phoneNumber
                )
                userRepository.insertUser(userToSave)
            } else { // Update user
                val existingUser = userRepository.getUserById(id)
                if (existingUser != null) {
                    val newPassword = if (password_plain.isNotBlank()) {
                        BCrypt.hashpw(password_plain, BCrypt.gensalt())
                    } else {
                        existingUser.passwordHash // Gunakan password lama jika field password kosong
                    }

                    // ✅ FIX 2: Added 'username = username' to the update logic
                    userToSave = existingUser.copy(
                        username = username,
                        fullName = username,
                        passwordHash = newPassword,
                        role = role,
                        phoneNumber = phoneNumber
                    )
                    userRepository.updateUser(userToSave)
                } else {
                    _formState.value = FormState.Error("User tidak ditemukan untuk diupdate")
                    return@launch
                }
            }

            _formState.value = FormState.Success
        }
    }

    fun deleteUser() {
        viewModelScope.launch {
            user.value?.let {
                // Mencegah user menghapus dirinya sendiri
                if (it.role == "ADMIN") {
                    _formState.value = FormState.Error("Tidak bisa menghapus akun Admin")
                    return@launch
                }
                _formState.value = FormState.Loading
                userRepository.deleteUser(it)
                _formState.value = FormState.Success
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormState.Idle
    }
}