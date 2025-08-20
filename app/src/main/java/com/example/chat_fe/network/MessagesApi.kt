package com.example.chat_fe.network

import android.annotation.SuppressLint
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MessageDto(
    val id: String,
    @SerialName("conversation_id") val conversationId: String,
    val role: String,
    val content: String? = null,
    @SerialName("created_at") val createdAt: String
)

class MessagesApi(private val client: HttpClient) {
    suspend fun list(conversationId: String, limit: Int = 50): List<MessageDto> =
        client.get("/api/messages") {
            parameter("conversationId", conversationId) // ⬅️ harus sama
            parameter("limit", limit)
        }.body()
}