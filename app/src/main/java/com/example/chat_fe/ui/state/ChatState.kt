package com.example.chat_fe.ui.state

data class MessageUi(val role: String, val content: String)


data class ChatUiState(
    val conversationId: String? = null,
    val title: String? = null,
    val messages: List<MessageUi> = emptyList(),
    val input: String = "",
    val isStreaming: Boolean = false,
    val error: String? = null,
)