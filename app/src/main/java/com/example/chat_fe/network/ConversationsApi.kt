package com.example.chat_fe.network

import com.example.chat_fe.model.Conversation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders


class ConversationsApi(private val client: HttpClient) {

    suspend fun list(): List<Conversation> =
        client.get("/api/conversations").body()

    suspend fun create(title: String? = null): Conversation =
        client.post("/api/conversations") {
            if (title != null) {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                setBody(mapOf("title" to title))
            }
        }.body()

    // PATCH /api/conversations?id=...
    suspend fun updateTitle(id: String, title: String): Conversation =
        client.patch("/api/conversations") {
            parameter("id", id)
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody(mapOf("title" to title))
        }.body()

    // DELETE /api/conversations?id=...
    suspend fun delete(id: String) {
        client.delete("/api/conversations") {
            parameter("id", id)
        }
    }
}
