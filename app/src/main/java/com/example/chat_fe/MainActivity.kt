package com.example.chat_fe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.compose.material3.MaterialTheme
import com.example.chat_fe.di.AppGraph
import com.example.chat_fe.ui.ChatApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    @Volatile private var isLoading = true

    override fun onCreate(savedInstanceState: Bundle?) {
        // Pasang splash sebelum super.onCreate
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Tahan splash selama init
        splash.setKeepOnScreenCondition { isLoading }

        // Init DI / network / token
        lifecycleScope.launch {
            // Jika AppGraph.init kamu butuh baseUrl, gunakan baris di bawah:
            // AppGraph.init(applicationContext, BuildConfig.BASE_URL)
            AppGraph.init(applicationContext)
            delay(300) // opsional, transisi halus
            isLoading = false
        }

        setContent {
            MaterialTheme {
                // ChatApp akan gate: kalau sudah login → home (chat kosong/landing),
                // jika belum → login.
                ChatApp()
            }
        }
    }
}
