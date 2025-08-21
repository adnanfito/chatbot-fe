package com.example.chat_fe.network

import com.example.chat_fe.model.*
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*


class AuthApi(private val client: HttpClient) {
    suspend fun signup(b: AuthBody): AuthResult = client.post("/api/auth/signup") { setBody(b) }.body()
    suspend fun login(b: AuthBody): AuthResult = client.post("/api/auth/login") { setBody(b) }.body()
    suspend fun me(): Me = client.get("/api/auth/me").body()
    suspend fun logout() { client.post("/api/auth/logout") }
    suspend fun delete() { client.delete("/api/auth/delete") }
}