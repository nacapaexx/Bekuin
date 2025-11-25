package com.bekubeku.pimpim.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.User
import com.bekubeku.pimpim.data.repository.UserRepository
import com.bekubeku.pimpim.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import javax.inject.Inject

sealed class AuthResult {
    data class Success(val role: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
    object Loading : AuthResult()
    object Idle : AuthResult()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _authResult = MutableStateFlow<AuthResult>(AuthResult.Idle)
    val authResult = _authResult.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authResult.value = AuthResult.Loading
            if (username.isBlank() || password.isBlank()) {
                _authResult.value = AuthResult.Error("Username dan password tidak boleh kosong")
                return@launch
            }

            // ✅ FIX 1: Use getUserByUsername instead of getUserByFullName
            val user = userRepository.getUserByUsername(username)

            if (user == null) {
                _authResult.value = AuthResult.Error("Username tidak ditemukan")
            } else if (BCrypt.checkpw(password, user.passwordHash)) {
                // Note: We save the actual fullName to preferences, but login with username
                preferencesManager.saveUserSession(user.id, user.fullName, user.role)
                _authResult.value = AuthResult.Success(user.role)
            } else {
                _authResult.value = AuthResult.Error("Password salah")
            }
        }
    }

    fun register(username: String, password: String, role: String) {
        viewModelScope.launch {
            _authResult.value = AuthResult.Loading
            if (username.isBlank() || password.isBlank() || role.isBlank()) {
                _authResult.value = AuthResult.Error("Semua field harus diisi")
                return@launch
            }

            // ✅ FIX 2: Check if USERNAME exists, not full name
            if (userRepository.getUserByUsername(username) != null) {
                _authResult.value = AuthResult.Error("Username sudah digunakan")
                return@launch
            }

            val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt())

            // ✅ FIX 3: Save the username into BOTH username and fullName fields
            // (Assuming your User entity has a 'username' field. If not, let me know!)
            val newUser = User(
                username = username, // <--- IMPORTANT: Save to username column
                fullName = username,
                passwordHash = hashedPassword,
                role = role,
                phoneNumber = ""
            )

            userRepository.insertUser(newUser)
            _authResult.value = AuthResult.Success(role)
        }
    }

    fun resetAuthState() {
        _authResult.value = AuthResult.Idle
    }
}