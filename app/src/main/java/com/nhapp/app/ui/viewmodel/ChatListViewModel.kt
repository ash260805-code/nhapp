package com.nhapp.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhapp.app.data.repository.ChatRepository
import com.nhapp.app.data.repository.UserRepository
import com.nhapp.app.domain.model.Chat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatListViewModel(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats: StateFlow<List<Chat>> = _chats

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            try {
                // In Supabase, we can select chats and filter via RLS.
                // For a more advanced version, we'd query chat_members -> chats
                // But for MVP, let's keep it simple: fetch all chats the user is a member of.
                // This logic depends on the specific Postgres functions or RLS setup.
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
