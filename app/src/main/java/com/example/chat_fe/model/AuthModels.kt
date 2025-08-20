package com.example.chat_fe.model

import kotlinx.serialization.Serializable

@Serializable data class AuthBody(val email: String, val password: String, val name: String? = null)
@Serializable data class AuthResult(val access_token: String? = null, val refresh_token: String? = null, val user_id: String, val email: String)
@Serializable data class Me(val user_id: String, val email: String? = null)