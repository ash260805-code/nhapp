@file:OptIn(io.github.jan.supabase.annotations.SupabaseExperimental::class)
package com.nhapp.app.data.repository

import com.nhapp.app.domain.model.Message
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.*
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresListDataFlow
import io.github.jan.supabase.realtime.PrimaryKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll

class ChatRepository(
    private val postgrest: Postgrest,
    private val realtime: Realtime
) {
    suspend fun getMessages(chatId: String): List<Message> {
        return postgrest["messages"]
            .select {
                filter {
                    eq("chat_id", chatId)
                }
                order("created_at", order = io.github.jan.supabase.postgrest.query.Order.ASCENDING)
            }
            .decodeList<Message>()
    }

    fun observeMessages(chatId: String): Flow<List<Message>> = flow {
        val channel = realtime.channel("chat_$chatId")
        emitAll(
            channel.postgresListDataFlow<Message>(
                schema = "public",
                table = "messages",
                primaryKey = PrimaryKey("id") { it.id!! },
                filter = FilterOperation("chat_id", FilterOperator.EQ, chatId)
            )
        )
    }

    suspend fun sendMessage(message: Message) {
        postgrest["messages"].insert(message)
    }
}
