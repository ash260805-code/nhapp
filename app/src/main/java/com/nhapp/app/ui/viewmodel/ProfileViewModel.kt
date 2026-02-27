package com.nhapp.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhapp.app.data.repository.UserRepository
import com.nhapp.app.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                val serverUser = userRepository.getCurrentUser()
                _user.value = serverUser ?: demoUser
            } catch (e: Exception) {
                Log.w("ProfileViewModel", "Failed to load profile (expected in demo mode)", e)
                _user.value = demoUser
            }
        }
    }

    fun updateProfile(name: String, avatarUrl: String? = null) {
        viewModelScope.launch {
            try {
                userRepository.updateProfile(name, avatarUrl)
                loadProfile()
            } catch (e: Exception) {
                Log.w("ProfileViewModel", "Failed to update profile (demo mode)", e)
                // Update locally
                _user.value = _user.value?.copy(name = name) ?: demoUser.copy(name = name)
            }
        }
    }

    companion object {
        private val demoUser = User(
            id = "demo-user",
            name = "NHAPP User"
        )
    }
}
