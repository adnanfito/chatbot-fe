package com.example.chat_fe.network

import com.example.chat_fe.model.Conversation
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*


class ConversationsApi(private val client: HttpClient) {
    suspend fun create(title: String? = null): Conversation =
        client.post("/api/conversations") { if (title != null) setBody(mapOf("title" to title)) }.body()
    suspend fun list(): List<Conversation> = client.get("/api/conversations").body()
}
