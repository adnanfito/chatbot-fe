package com.example.chat_fe.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chat_fe.di.AppGraph
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    onOpenConversations: () -> Unit = {}
) {
    var userId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showConfirm by remember { mutableStateOf(false) }
    var isLoaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val me = AppGraph.authApi.me()
            userId = me.user_id
            email = me.email ?: ""
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoaded = true
        }
    }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        topBar = { 
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onOpenConversations) {
                        Icon(
                            Icons.Rounded.List,
                            contentDescription = "Conversations",
                            tint = Color(0xFFB8BCC8)
                        )
                    }
                },
                title = { 
                    Text(
                        "Profile",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC)
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0D0E0F),
                    titleContentColor = Color(0xFFF8FAFC)
                )
            )
        }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp), 
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Card with Avatar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Avatar
                    Surface(
                        modifier = Modifier.size(80.dp),
                        color = Color(0xFF6366F1),
                        shape = CircleShape
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = "Profile",
                                tint = Color(0xFFF8FAFC),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    
                    // Email (Username)
                    Text(
                        text = when {
                            !isLoaded -> "Loading..."
                            email.isBlank() -> "No email"
                            else -> email
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF8FAFC)
                        ),
                        color = Color(0xFFF8FAFC),
                        textAlign = TextAlign.Center
                    )
                    
                    // User ID
                    Text(
                        text = when {
                            !isLoaded -> "Loading..."
                            userId.isNotEmpty() -> "ID: ${userId.take(8)}..."
                            else -> "ID: —"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF64748B)
                        ),
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            // Error message
            if (error != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF991B1B)
                    )
                ) {
                    Text(
                        text = error!!,
                        color = Color(0xFFFEF2F2),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(Modifier.weight(1f))
            
            // Action Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            try { AppGraph.authApi.logout() } catch (_: Exception) {}
                            AppGraph.tokenStore.clear(); onLoggedOut()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1),
                        contentColor = Color(0xFFF8FAFC)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) { 
                    Text(
                        "Logout",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                
                OutlinedButton(
                    onClick = { showConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFEF4444)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, Color(0xFFEF4444)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) { 
                    Text(
                        "Delete Account",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = Color(0xFF1F2937),
            titleContentColor = Color(0xFFF8FAFC),
            textContentColor = Color(0xFFE2E8F0),
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        scope.launch {
                            try { AppGraph.authApi.delete() } catch (_: Exception) {}
                            AppGraph.tokenStore.clear(); onLoggedOut()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFEF4444)
                    )
                ) { 
                    Text(
                        "Yes, delete",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            },
            dismissButton = { 
                TextButton(
                    onClick = { showConfirm = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF64748B)
                    )
                ) { 
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            title = { 
                Text(
                    "Delete Account?",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF8FAFC)
                    ),
                    color = Color(0xFFF8FAFC)
                )
            },
            text = { 
                Text(
                    "This action cannot be undone. Your account and all data will be permanently deleted.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFE2E8F0)
                    ),
                    color = Color(0xFFE2E8F0)
                )
            }
        )
    }
}