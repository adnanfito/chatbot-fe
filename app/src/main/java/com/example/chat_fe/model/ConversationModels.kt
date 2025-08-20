package com.example.chat_fe.model

import kotlinx.serialization.Serializable

@Serializable data class Conversation(val id: String, val title: String? = null)