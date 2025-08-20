package com.example.chat_fe.repo

import com.example.chat_fe.data.TokenStore
import com.example.chat_fe.model.AuthBody
import com.example.chat_fe.network.AuthApi


class AuthRepository(private val api: AuthApi, private val store: TokenStore) {
    suspend fun login(email: String, pass: String): Boolean {
        val res = api.login(AuthBody(email, pass))
        val at = res.access_token ?: return false
        val rt = res.refresh_token ?: ""
        store.save(at, rt)
        return true
    }
    suspend fun signup(email: String, pass: String, name: String?): Boolean {
        val res = api.signup(AuthBody(email, pass, name))
        val at = res.access_token
        if (at != null) store.save(at, res.refresh_token ?: "")
        return at != null
    }
    suspend fun me() = api.me()
    suspend fun logout() { api.logout(); store.clear() }
    suspend fun delete() { api.delete(); store.clear() }
}