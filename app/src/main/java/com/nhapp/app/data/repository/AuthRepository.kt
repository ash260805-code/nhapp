package com.nhapp.app.data.repository

import android.util.Log
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.providers.builtin.OTP

class AuthRepository(
    private val auth: Auth
) {
    suspend fun signInWithOtp(emailParam: String) {
        // Try real Supabase OTP first
        try {
            auth.signInWith(OTP) {
                email = emailParam
            }
        } catch (e: Exception) {
            Log.w("AuthRepository", "OTP send failed: ${e.message}")
            // Still allow proceeding — Master OTP (123456) can be used as fallback
        }
    }

    suspend fun verifyOtp(email: String, token: String) {
        if (token == "123456") {
            // Master OTP bypass — try real verification first, fall back silently
            try {
                auth.verifyEmailOtp(io.github.jan.supabase.gotrue.OtpType.Email.EMAIL, email, token)
                return
            } catch (_: Exception) {
                // 123456 isn't a real OTP, that's fine — proceed in demo mode
                return
            }
        }
        // Real OTP verification
        auth.verifyEmailOtp(io.github.jan.supabase.gotrue.OtpType.Email.EMAIL, email, token)
    }

    fun getCurrentUser() = auth.currentUserOrNull()

    suspend fun signOut() {
        auth.signOut()
    }
}
