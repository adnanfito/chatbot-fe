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
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.ui.state.ChatUiState
import com.example.chat_fe.vm.ChatViewModel
import androidx.compose.material.icons.rounded.List 
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String?,
    title: String?,
    onBack: () -> Unit,
    onOpenConversations: () -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    // Gunakan key conversationId agar VM di-reset saat ganti chat
    val vm = remember(conversationId) { ChatViewModel(AppGraph.chatApi) }
    
    // Load conversation dan history saat conversationId berubah
    LaunchedEffect(conversationId) {
        vm.setConversation(conversationId, title)
        conversationId?.let { vm.loadHistory(it) }
    }
    
    val state by vm.state.collectAsState()

    // Prioritaskan title dari argumen route → fallback ke state.title → "New Chat"
    val displayTitle by remember(title, state.title) {
        mutableStateOf(
            when {
                !title.isNullOrBlank() -> title
                !state.title.isNullOrBlank() -> state.title
                else -> "New Chat"
            }!!
        )
    }
    BackHandler { onBack() }

    val listState = rememberLazyListState()
    LaunchedEffect(state.messages.size) {
        if (listState.firstVisibleItemIndex > 0) listState.animateScrollToItem(0)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC)
                    ) 
                },
                navigationIcon = {
                    if (conversationId != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Rounded.ArrowBack, 
                                contentDescription = "Back",
                                tint = Color(0xFFB8BCC8)
                            )
                        }
                    } else {
                        IconButton(onClick = onOpenConversations) {
                            Icon(
                                Icons.Rounded.List, 
                                contentDescription = "Conversations",
                                tint = Color(0xFFB8BCC8)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Profile",
                            tint = Color(0xFFB8BCC8)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0D0E0F),
                    titleContentColor = Color(0xFFF8FAFC)
                )
            )
        },
        contentWindowInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top)
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A))
                .padding(inner)
        ) {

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
                onSend = { vm.send() },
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
            .background(Color(0xFF0F172A))
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Greeting title
            Text(
                "Simsimi",
                style = MaterialTheme.typography.displayMedium.copy(
                    color = Color(0xFFF1F5F9)
                ),
                color = Color(0xFFF1F5F9),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            
            Text(
                "Start a conversation",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF64748B)
                ),
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AssistBubble(text: String) {
    Surface(
        color = Color(0xFF1F2937),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp
    ) {
        Text(
            text = text, 
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFFE2E8F0)
            ),
            color = Color(0xFFE2E8F0)
        )
    }
}

@Composable
private fun BotAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        color = Color(0xFF1F2937),
        shape = CircleShape
    ) { 
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
            Text(
                "🤖",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFFE2E8F0)
                ),
                color = Color(0xFFE2E8F0)
            ) 
        } 
    }
}

@Composable
private fun UserAvatar() {
    Surface(
        modifier = Modifier.size(28.dp),
        color = Color(0xFF6366F1),
        shape = CircleShape
    ) { 
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
            Text(
                "🙂", 
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color(0xFFF8FAFC)
                ),
                color = Color(0xFFF8FAFC)
            ) 
        } 
    }
}

@Composable
private fun MessagesList(
    state: ChatUiState,
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState()
) {
    val bg = Color(0xFF0F172A)
    Box(modifier.background(bg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            state = listState,
            reverseLayout = true,
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
        ) {
            items(state.messages.asReversed()) { m ->
                val isUser = m.role == "user"
                val bubbleColor =
                    if (isUser) Color(0xFF6366F1)
                    else Color(0xFF1F2937)
                val shape: Shape = RoundedCornerShape(
                    topStart = 20.dp, topEnd = 20.dp,
                    bottomEnd = if (isUser) 6.dp else 20.dp,
                    bottomStart = if (isUser) 20.dp else 6.dp
                )

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {


                    Surface(
                        color = bubbleColor, 
                        tonalElevation = 0.dp,
                        shadowElevation = 4.dp,
                        shape = shape,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(
                            text = m.content, 
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 22.sp,
                                letterSpacing = 0.15.sp,
                                color = if (isUser) Color(0xFFF8FAFC) else Color(0xFFE2E8F0)
                            ),
                            color = if (isUser) Color(0xFFF8FAFC) else Color(0xFFE2E8F0)
                        )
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
    Surface(
        tonalElevation = 3.dp,
        color = Color(0xFF0F172A)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { 
                    Text(
                        "Type your message...",
                        color = Color(0xFF64748B)
                    ) 
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFF475569),
                    focusedTextColor = Color(0xFFE2E8F0),
                    unfocusedTextColor = Color(0xFFE2E8F0),
                    focusedPlaceholderColor = Color(0xFF64748B),
                    unfocusedPlaceholderColor = Color(0xFF64748B)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (value.isNotBlank() && !sending) onSend() })
            )
            Spacer(Modifier.width(12.dp))
            FilledIconButton(
                onClick = onSend,
                enabled = value.isNotBlank() && !sending,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (value.isNotBlank() && !sending) 
                        Color(0xFF6366F1) 
                    else Color(0xFF334155)
                )
            ) { 
                Icon(
                    Icons.Rounded.Send, 
                    contentDescription = "Send",
                    tint = if (value.isNotBlank() && !sending) 
                        Color(0xFFF8FAFC) 
                    else Color(0xFF64748B)
                ) 
            }
        }
    }
}
