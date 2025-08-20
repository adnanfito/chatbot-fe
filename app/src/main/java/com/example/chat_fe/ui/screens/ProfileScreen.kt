package com.example.chat_fe.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chat_fe.di.AppGraph
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onLoggedOut: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showConfirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try { val me = AppGraph.authApi.me(); userId = me.user_id; email = me.email ?: "" }
        catch (e: Exception) { error = e.message }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Profile") }) }) { inner ->
        Column(Modifier.fillMaxSize().padding(inner).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(email, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("User ID: $userId", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    scope.launch {
                        try { AppGraph.authApi.logout() } catch (_: Exception) {}
                        AppGraph.tokenStore.clear(); onLoggedOut()
                    }
                }, modifier = Modifier.weight(1f)) { Text("Logout") }
                OutlinedButton(onClick = { showConfirm = true }, modifier = Modifier.weight(1f)) { Text("Delete account") }
            }
        }
    }

    if (showConfirm) AlertDialog(
        onDismissRequest = { showConfirm = false },
        confirmButton = {
            TextButton(onClick = {
                showConfirm = false
                scope.launch {
                    try { AppGraph.authApi.delete() } catch (_: Exception) {}
                    AppGraph.tokenStore.clear(); onLoggedOut()
                }
            }) { Text("Yes, delete") }
        },
        dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancel") } },
        title = { Text("Delete account?") },
        text = { Text("This action is irreversible.") }
    )
}