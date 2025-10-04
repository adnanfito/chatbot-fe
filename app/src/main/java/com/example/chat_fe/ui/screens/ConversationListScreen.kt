package com.example.chat_fe.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import kotlin.math.roundToInt
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.model.Conversation
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    onOpen: (String?, String?) -> Unit,
    onProfile: () -> Unit,
    onBack: () -> Unit = {}
) {
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedConversation by remember { mutableStateOf<Conversation?>(null) }
    var editTitle by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try { conversations = AppGraph.convApi.list() } catch (e: Exception) { error = e.message }
        }
    }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Conversations",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC)
                    )
                },
                actions = {
                    IconButton(onClick = onProfile) {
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
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { 
                    Text(
                        "New Chat",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC)
                    )
                },
                icon = { 
                    Icon(
                        Icons.Rounded.Add, 
                        contentDescription = null,
                        tint = Color(0xFFF8FAFC)
                    ) 
                },
                onClick = { onOpen(null, null) },
                containerColor = Color(0xFF6366F1),
                contentColor = Color(0xFFF8FAFC)
            )
        }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            if (error != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF991B1B)
                    )
                ) {
                    Text(
                        text = error!!,
                        color = Color(0xFFFEF2F2),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            if (conversations.isEmpty() && error == null) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "No conversations yet",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color(0xFFF1F5F9)
                        ),
                        color = Color(0xFFF1F5F9),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Start a new chat to begin",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color(0xFF64748B)
                        ),
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(conversations) { c ->
                        SwipeableConversationCard(
                            conversation = c,
                            onOpen = { onOpen(c.id, c.title) },
                            onSwipeRight = {
                                selectedConversation = c
                                editTitle = c.title ?: ""
                                showEditDialog = true
                            },
                            onSwipeLeft = {
                                selectedConversation = c
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Edit Title Dialog
    if (showEditDialog && selectedConversation != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = Color(0xFF1F2937),
            titleContentColor = Color(0xFFF8FAFC),
            textContentColor = Color(0xFFE2E8F0),
            title = {
                Text(
                    "Edit Conversation Title",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF8FAFC)
                    ),
                    color = Color(0xFFF8FAFC)
                )
            },
            text = {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { 
                        Text(
                            "Title",
                            color = Color(0xFF64748B)
                        ) 
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFF475569),
                        focusedTextColor = Color(0xFFE2E8F0),
                        unfocusedTextColor = Color(0xFFE2E8F0),
                        focusedLabelColor = Color(0xFF6366F1),
                        unfocusedLabelColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                val conv = selectedConversation ?: return@launch
                                // Simpan ke BE dan refresh list
                                AppGraph.convApi.updateTitle(conv.id, editTitle)
                                conversations = AppGraph.convApi.list()
                                showEditDialog = false
                                selectedConversation = null
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF6366F1)
                    )
                ) {
                    Text(
                        "Save",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF64748B)
                    )
                ) {
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedConversation != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF1F2937),
            titleContentColor = Color(0xFFF8FAFC),
            textContentColor = Color(0xFFE2E8F0),
            title = {
                Text(
                    "Delete Conversation?",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF8FAFC)
                    ),
                    color = Color(0xFFF8FAFC)
                )
            },
            text = {
                Text(
                    "This will permanently delete \"${selectedConversation!!.title ?: "Untitled Chat"}\" and all its messages. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFE2E8F0)
                    ),
                    color = Color(0xFFE2E8F0)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                val conv = selectedConversation ?: return@launch
                                // Hapus di BE dan refresh list
                                AppGraph.convApi.delete(conv.id)
                                conversations = AppGraph.convApi.list()
                                showDeleteDialog = false
                                selectedConversation = null
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFEF4444)
                    )
                ) {
                    Text(
                        "Delete",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF64748B)
                    )
                ) {
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}

@Composable
private fun SwipeableConversationCard(
    conversation: com.example.chat_fe.model.Conversation,
    onOpen: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current
    val thresholdPx = with(density) { 96.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
    ) {
        // Background reveal based on swipe direction
        val bgColor = when {
            offsetX.value > 0f -> Color(0xFF059669) // Edit
            offsetX.value < 0f -> Color(0xFFEF4444) // Delete
            else -> Color.Transparent
        }
        val icon = when {
            offsetX.value > 0f -> Icons.Rounded.Edit
            offsetX.value < 0f -> Icons.Rounded.Delete
            else -> null
        }

        Surface(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 16.dp),
            color = Color.Transparent
        ) {
            if (bgColor != Color.Transparent && icon != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = if (offsetX.value > 0f) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Surface(
                        color = bgColor,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }

        // Foreground card that drags
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offsetX.snapTo(offsetX.value + delta)
                        }
                    },
                    onDragStopped = {
                        val target = when {
                            offsetX.value > thresholdPx -> {
                                onSwipeRight(); 0f
                            }
                            offsetX.value < -thresholdPx -> {
                                onSwipeLeft(); 0f
                            }
                            else -> 0f
                        }
                        scope.launch { offsetX.animateTo(target, animationSpec = tween(180)) }
                    }
                )
                .clickable { onOpen() },
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1F2937)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = conversation.title ?: "Untitled Chat",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC)
                    )
                },
                supportingContent = {
                    Text(
                        text = "ID: ${conversation.id.take(8)}...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF64748B)
                        ),
                        color = Color(0xFF64748B)
                    )
                },
                trailingContent = {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFF64748B)
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
}