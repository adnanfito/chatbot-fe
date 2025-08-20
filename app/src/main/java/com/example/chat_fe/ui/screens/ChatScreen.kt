package com.example.chat_fe.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.ui.state.ChatUiState
import com.example.chat_fe.vm.ChatViewModel
import androidx.compose.material.icons.rounded.List // ⬅️ import ikon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String?,
    title: String?,
    onBack: () -> Unit,
    onOpenConversations: () -> Unit   // ✅ baru
) {
    val vm = remember { ChatViewModel(AppGraph.chatApi) }
    LaunchedEffect(conversationId) { vm.setConversation(conversationId, title) }
    LaunchedEffect(conversationId) { conversationId?.let { vm.loadHistory(it) } }
    val state by vm.state.collectAsState()

    BackHandler { onBack() }

    val listState = rememberLazyListState()
    LaunchedEffect(state.messages.size) {
        if (listState.firstVisibleItemIndex > 0) listState.animateScrollToItem(0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title ?: "New chat") },
                navigationIcon = {
                    if (conversationId != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenConversations) {               // ✅ tombol ke Conversations
                        Icon(Icons.Rounded.List, contentDescription = "Conversations")
                    }
                    IconButton(onClick = { /* future: menu */ }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More")
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top)
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {

            if (state.messages.isEmpty()) {
                // Landing / empty state seperti di gambar
                EmptyGreeting(modifier = Modifier.weight(1f))
            } else {
                MessagesList(
                    state = state,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    listState = listState
                )
            }

            Composer(
                value = state.input,
                onValueChange = vm::onInputChange,
                onSend = { vm.send("llama-3.3-70b-versatile") },
                sending = state.isStreaming
            )
        }
    }
}

@Composable
private fun EmptyGreeting(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Avatar besar bot
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(24.dp))
            // Dua gelembung sapaan
            AssistBubble("Hello! 👋")
            Spacer(Modifier.height(8.dp))
            AssistBubble("How can I help?")
        }
    }
}

@Composable
private fun AssistBubble(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
    }
}

@Composable
private fun BotAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = CircleShape
    ) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("🤖") } }
}

@Composable
private fun UserAvatar() {
    Surface(
        modifier = Modifier.size(28.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = CircleShape
    ) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("🙂", textAlign = TextAlign.Center) } }
}

@Composable
private fun MessagesList(
    state: ChatUiState,
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState()
) {
    val bg = MaterialTheme.colorScheme.surface
    Box(modifier.background(bg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            state = listState,
            reverseLayout = true,
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
        ) {
            items(state.messages.asReversed()) { m ->
                val isUser = m.role == "user"
                val bubbleColor =
                    if (isUser) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                val shape: Shape = RoundedCornerShape(
                    topStart = 18.dp, topEnd = 18.dp,
                    bottomEnd = if (isUser) 4.dp else 18.dp,
                    bottomStart = if (isUser) 18.dp else 4.dp
                )

                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!isUser) {
                        BotAvatar()
                        Spacer(Modifier.width(8.dp))
                    }

                    Surface(color = bubbleColor, tonalElevation = 1.dp, shape = shape) {
                        Text(m.content, modifier = Modifier.padding(14.dp))
                    }

                    if (isUser) {
                        Spacer(Modifier.width(8.dp))
                        UserAvatar()
                    }
                }
            }
        }
    }
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    sending: Boolean
) {
    Surface(tonalElevation = 2.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message…") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (value.isNotBlank() && !sending) onSend() })
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(
                onClick = onSend,
                enabled = value.isNotBlank() && !sending
            ) { Icon(Icons.Rounded.Send, contentDescription = "Send") }
        }
    }
}
