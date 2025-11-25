package com.bekubeku.pimpim.ui.screens.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.local.entity.User
import com.bekubeku.pimpim.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CashierManagementViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // StateFlow untuk menampung daftar kasir secara reaktif
    val cashiers: StateFlow<List<User>> = userRepository.getAllUsers()
        .map { users -> users.filter { it.role == "CASHIER" } } // Hanya tampilkan yang rolenya KASIR
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Fungsi untuk menghapus kasir (jika diperlukan dari sini)
    fun deleteCashier(user: User) {
        viewModelScope.launch {
            // Tambahkan validasi jika perlu, misal tidak bisa hapus diri sendiri
            userRepository.deleteUser(user)
        }
    }
}