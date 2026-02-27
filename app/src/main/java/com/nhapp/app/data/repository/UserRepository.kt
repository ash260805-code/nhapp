package com.nhapp.app.data.repository

import com.nhapp.app.domain.model.User
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.*
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.user.UserInfo

class UserRepository(
    private val postgrest: Postgrest,
    private val auth: Auth
) {
    suspend fun getCurrentUser(): User? {
        val session = auth.currentSessionOrNull() ?: return null
        val userId = session.user?.id ?: return null
        
        return postgrest["users"]
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingleOrNull<User>()
    }

    suspend fun updateProfile(name: String, avatarUrl: String? = null) {
        val userId = auth.currentUserOrNull()?.id ?: return
        postgrest["users"].update(
            {
                this.set("name", name)
                if (avatarUrl != null) this.set("avatar_url", avatarUrl)
            }
        ) {
            filter {
                eq("id", userId)
            }
        }
    }

    suspend fun updateFcmToken(token: String) {
        val userId = auth.currentUserOrNull()?.id ?: return
        postgrest["users"].update(
            {
                this.set("fcm_token", token)
            }
        ) {
            filter {
                eq("id", userId)
            }
        }
    }

    suspend fun getAllUsers(): List<User> {
        return postgrest["users"].select().decodeList<User>()
    }
}
