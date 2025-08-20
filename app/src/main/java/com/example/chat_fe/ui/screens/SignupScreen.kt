package com.example.chat_fe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.model.AuthBody
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun SignupScreen(onSignedIn: () -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(24.dp).widthIn(min = 320.dp)) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) { Text("🤖") }

                Spacer(Modifier.height(12.dp))
                Text("Create account", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (optional)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                if (error != null) { Spacer(Modifier.height(8.dp)); Text(error!!, color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val res = AppGraph.authApi.signup(AuthBody(email, pass, name.ifBlank { null }))
                                val at = res.access_token; val rt = res.refresh_token
                                if (at != null) { AppGraph.tokenStore.save(at, rt ?: ""); onSignedIn() } else {
                                    val login = AppGraph.authApi.login(AuthBody(email, pass))
                                    val lat = login.access_token
                                    if (lat != null) { AppGraph.tokenStore.save(lat, login.refresh_token ?: ""); onSignedIn() }
                                    else error = "Signup ok. Please verify email or login."
                                }
                            } catch (e: Exception) { error = e.message }
                        }
                    },
                    enabled = email.isNotBlank() && pass.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Sign up") }
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.End)) { Text("Back") }
            }
        }
    }
}