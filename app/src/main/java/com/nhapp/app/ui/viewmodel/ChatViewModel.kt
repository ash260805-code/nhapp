package com.nhapp.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhapp.app.data.repository.ChatRepository
import com.nhapp.app.domain.model.Message
import io.github.jan.supabase.gotrue.Auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository,
    private val auth: Auth
) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    // Fallback user ID for Master OTP bypass (no real Supabase session)
    private val currentUserId: String
        get() = auth.currentUserOrNull()?.id ?: "demo-user"

    fun getUserId(): String = currentUserId

    fun setChatId(chatId: String) {
        // Load cached messages first so they appear instantly
        _messages.value = messageCache[chatId] ?: emptyList()

        viewModelScope.launch {
            // Fetch from Supabase
            try {
                val serverMessages = repository.getMessages(chatId)
                // Merge: server messages + any local-only messages not on server
                val localOnly = (messageCache[chatId] ?: emptyList()).filter { it.id?.startsWith("local-") == true }
                val merged = serverMessages + localOnly
                _messages.value = merged
                messageCache[chatId] = merged
            } catch (e: Exception) {
                Log.w("ChatViewModel", "Failed to fetch messages (expected in demo mode)", e)
                // Keep cached messages visible
            }

            // Observe real-time changes
            try {
                repository.observeMessages(chatId)
                    .catch { e ->
                        Log.w("ChatViewModel", "Realtime error (expected in demo mode)", e)
                    }
                    .collectLatest { updatedMessages ->
                        val localOnly = (messageCache[chatId] ?: emptyList()).filter { it.id?.startsWith("local-") == true }
                        val merged = updatedMessages + localOnly
                        _messages.value = merged
                        messageCache[chatId] = merged
                    }
            } catch (e: Exception) {
                Log.w("ChatViewModel", "Realtime setup failed (expected in demo mode)", e)
            }
        }
    }

    fun sendMessage(chatId: String, content: String) {
        viewModelScope.launch {
            val localMessage = Message(
                id = "local-${System.currentTimeMillis()}",
                chat_id = chatId,
                sender_id = currentUserId,
                content = content,
                created_at = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            )

            // Add locally immediately
            _messages.value = _messages.value + localMessage
            messageCache[chatId] = _messages.value

            // Try to send to Supabase
            try {
                val serverMessage = Message(
                    chat_id = chatId,
                    sender_id = currentUserId,
                    content = content
                )
                repository.sendMessage(serverMessage)
            } catch (e: Exception) {
                Log.w("ChatViewModel", "Failed to send to server (demo mode)", e)
            }
        }
    }

    companion object {
        // Singleton cache that survives ViewModel recreation
        private val messageCache = mutableMapOf<String, List<Message>>()
    }
}
