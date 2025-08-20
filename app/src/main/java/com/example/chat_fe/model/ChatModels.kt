package com.example.chat_fe.model

sealed interface ChatEvent {
    data class ConversationCreated(val id: String, val title: String?) : ChatEvent
    data class Token(val text: String) : ChatEvent
    data object Done : ChatEvent
    data class Error(val message: String) : ChatEvent
}