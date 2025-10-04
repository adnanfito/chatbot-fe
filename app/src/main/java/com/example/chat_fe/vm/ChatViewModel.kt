package com.example.chat_fe.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.model.ChatEvent
import com.example.chat_fe.network.ChatApi
import com.example.chat_fe.ui.state.ChatUiState
import com.example.chat_fe.ui.state.MessageUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update


class ChatViewModel(private val chatApi: ChatApi): ViewModel() {
    private val _state = MutableStateFlow(ChatUiState())
    val state = _state.asStateFlow()

    private companion object {
        const val DEFAULT_MODEL = "openai/gpt-oss-120b"
    }

    fun loadHistory(conversationId: String) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isStreaming = false, error = null) }
                val list = AppGraph.messagesApi.list(conversationId)
                val ui = list.map { MessageUi(role = it.role, content = it.content.orEmpty()) }
                _state.update { it.copy(messages = ui) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun setConversation(id: String?, title: String?) { _state.value = _state.value.copy(conversationId = id, title = title) }


    fun onInputChange(t: String) { _state.value = _state.value.copy(input = t) }


    fun send(model: String = DEFAULT_MODEL) {
        val prompt = _state.value.input.trim()
        if (prompt.isEmpty()) return
        val currentId = _state.value.conversationId


// Add user message immediately
        _state.value = _state.value.copy(
            messages = _state.value.messages + com.example.chat_fe.ui.state.MessageUi("user", prompt),
            input = "",
            isStreaming = true,
            error = null
        )


        viewModelScope.launch {
            chatApi.stream(ChatApi.ChatParams(model = model, conversationId = currentId, prompt = prompt)).collect { ev ->
                when (ev) {
                    is ChatEvent.ConversationCreated -> {
                        _state.value = _state.value.copy(conversationId = ev.id, title = ev.title)
                    }
                    is ChatEvent.Token -> {
                        val msgs = _state.value.messages
                        if (msgs.isNotEmpty() && msgs.last().role == "assistant") {
// append to last assistant msg
                            val last = msgs.last().copy(content = msgs.last().content + ev.text)
                            _state.value = _state.value.copy(messages = msgs.dropLast(1) + last)
                        } else {
                            _state.value = _state.value.copy(messages = msgs + com.example.chat_fe.ui.state.MessageUi("assistant", ev.text))
                        }
                    }
                    is ChatEvent.Done -> {
                        _state.value = _state.value.copy(isStreaming = false)
                    }
                    is ChatEvent.Error -> {
                        _state.value = _state.value.copy(isStreaming = false, error = ev.message)
                    }
                }
            }
        }
    }
}