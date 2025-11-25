package com.bekubeku.pimpim.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bekubeku.pimpim.data.repository.UserRepository
import com.bekubeku.pimpim.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashDestination {
    object Register : SplashDestination()
    object Login : SplashDestination()
    object Dashboard : SplashDestination()
    object Catalog : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination = _destination.asStateFlow()

    init {
        checkInitialDestination()
    }

    private fun checkInitialDestination() {
        viewModelScope.launch {
            delay(2000)

            val userCount = userRepository.getUserCount()
            val userId = preferencesManager.getUserId()
            val userRole = preferencesManager.getUserRole()

            _destination.value = when {
                userCount == 0 -> SplashDestination.Register
                userId == -1 -> SplashDestination.Login
                userRole == "ADMIN" -> SplashDestination.Dashboard
                else -> SplashDestination.Catalog
            }
        }
    }
}