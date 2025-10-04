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
import com.example.chat_fe.ui.screens.ChatScreen
import com.example.chat_fe.ui.screens.ConversationListScreen
import com.example.chat_fe.ui.screens.ProfileScreen
import com.example.chat_fe.ui.screens.LoginScreen
import com.example.chat_fe.ui.screens.SignupScreen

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

        // 2) home: chat baru (landing)
        composable("home") {
            ChatScreen(
                conversationId = null,
                title = null,
                onBack = { /* no-op */ },
                onOpenConversations = { nav.navigate("list") }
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
                    nav.navigate(buildChatRoute(id, title))
                },
                onProfile = { nav.navigate("profile") }
            )
        }

        // 6) Route chat dengan argumen query opsional
        composable(
            route = "chat?conversationId={conversationId}&title={title}",
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("title") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId")
            val titleArg = backStackEntry.arguments?.getString("title")
            ChatScreen(
                conversationId = conversationId,
                title = titleArg,
                onBack = { if (!nav.navigateUp()) nav.popBackStack() },
                onOpenConversations = { nav.navigate("list") },
                onOpenProfile = { nav.navigate("profile") }
            )
        }

        // 7) route profile
        composable("profile") {
            ProfileScreen(
                onLoggedOut = { nav.popBackStack() },
                onOpenConversations = { nav.navigate("list") }
            )
        }

        // 8) Profile lama ("me") tetap bisa dipakai jika masih ada pemanggil
        composable("me") {
            ProfileScreen(
                onLoggedOut = {
                    nav.navigate("login") { popUpTo(0) }
                },
                onOpenConversations = { nav.navigate("list") }
            )
        }
    }
}

// Helper: bangun route chat dengan query opsional yang cocok dengan definisi route
private fun buildChatRoute(id: String?, title: String?): String {
    val params = buildList {
        if (!id.isNullOrBlank()) add("conversationId=${Uri.encode(id)}")
        if (!title.isNullOrBlank()) add("title=${Uri.encode(title)}")
    }.joinToString("&")
    return if (params.isEmpty()) "chat" else "chat?$params"
}
