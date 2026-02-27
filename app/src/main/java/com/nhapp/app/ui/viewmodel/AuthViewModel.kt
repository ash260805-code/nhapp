package com.nhapp.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhapp.app.data.repository.UserRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.nhapp.app.data.repository.AuthRepository
import android.util.Log

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object OtpSent : AuthState()
    object Authenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun sendOtp(email: String) {
        Log.d("AuthViewModel", "sendOtp called for: $email")
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                authRepository.signInWithOtp(email)
                Log.d("AuthViewModel", "OtpSent success")
                _state.value = AuthState.OtpSent
            } catch (e: Exception) {
                Log.e("AuthViewModel", "sendOtp error", e)
                _state.value = AuthState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        Log.d("AuthViewModel", "verifyOtp called for: $email with: $otp")
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                authRepository.verifyOtp(email, otp)
                Log.d("AuthViewModel", "Authenticated success")
                
                // Get FCM token and update Supabase
                try {
                    val token = FirebaseMessaging.getInstance().token.await()
                    Log.d("AuthViewModel", "FCM Token: $token")
                    userRepository.updateFcmToken(token)
                } catch (e: Exception) {
                    Log.w("AuthViewModel", "FCM update failed", e)
                }

                _state.value = AuthState.Authenticated
            } catch (e: Exception) {
                Log.e("AuthViewModel", "verifyOtp error", e)
                _state.value = AuthState.Error(e.message ?: "Invalid OTP")
            }
        }
    }
}
