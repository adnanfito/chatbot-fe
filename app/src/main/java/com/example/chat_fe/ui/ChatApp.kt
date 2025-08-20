package com.example.chat_fe.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Screens
import com.example.chat_fe.ui.screens.LoginScreen
import com.example.chat_fe.ui.screens.SignupScreen
import com.example.chat_fe.ui.screens.ConversationListScreen
import com.example.chat_fe.ui.screens.ChatScreen
import com.example.chat_fe.ui.screens.ProfileScreen

// DI
import com.example.chat_fe.di.AppGraph

@Composable
fun ChatApp() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "gate") {

        // 1) Gate: loading singkat + cek token → route ke home / login
        composable("gate") {
            LaunchedEffect(Unit) {
                val token = AppGraph.tokenStore.getAccess()
                val loggedIn = token != null && runCatching { AppGraph.authApi.me() }.isSuccess
                nav.navigate(if (loggedIn) "home" else "login") {
                    popUpTo("gate") { inclusive = true }
                }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

// home: chat baru (landing)
        composable("home") {
            ChatScreen(
                conversationId = null,
                title = null,
                onBack = { /* no-op */ },
                onOpenConversations = { nav.navigate("list") }      // ✅
            )
        }

        // 3) Login → setelah sukses, ke home
        composable("login") {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignup = { nav.navigate("signup") }
            )
        }

        // 4) Signup → setelah sukses, ke home
        composable("signup") {
            SignupScreen(
                onSignedIn = {
                    nav.navigate("home") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }

        // 5) List percakapan
        composable("list") {
            ConversationListScreen(
                onOpen = { id, title ->
                    nav.navigate(routeToChat(id, title))
                },
                onProfile = { nav.navigate("me") }
            )
        }

// chat existing
        composable(
            route = "chat/{id}?t={t}",
            arguments = listOf(
                navArgument("id") { type = NavType.StringType; nullable = true },
                navArgument("t")  { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStack ->
            val id = backStack.arguments?.getString("id")?.takeIf { it != "null" }
            val title = backStack.arguments?.getString("t")
            ChatScreen(
                conversationId = id,
                title = title,
                onBack = { nav.popBackStack() },
                onOpenConversations = { nav.navigate("list") }      // ✅
            )
        }

        // 7) Profile → logout kembali ke login
        composable("me") {
            ProfileScreen(onLoggedOut = {
                nav.navigate("login") { popUpTo(0) }
            })
        }
    }
}

// Helper bikin route chat yang aman (judul di-encode)
private fun routeToChat(id: String?, title: String?): String =
    "chat/${id ?: "null"}?t=${Uri.encode(title ?: "")}"
