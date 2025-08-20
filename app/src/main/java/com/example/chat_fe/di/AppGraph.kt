package com.example.chat_fe.di

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.chat_fe.data.TokenStore
import com.example.chat_fe.network.*
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking   // ⬅️ tambah ini

object AppGraph {
    lateinit var tokenStore: TokenStore
    @Volatile var latestToken: String? = null

    lateinit var httpClient: HttpClient
    lateinit var authApi: AuthApi
    lateinit var convApi: ConversationsApi
    lateinit var chatApi: ChatApi
    lateinit var messagesApi: MessagesApi

    fun init(context: Context) {
        tokenStore = TokenStore(context)

        // 1) Ambil token awal SECARA SINKRON agar siap dipakai segera
        runBlocking { latestToken = tokenStore.accessToken.first() } // ✅

        // 2) Lanjut observe perubahan token sepanjang hidup aplikasi
        val appScope = ProcessLifecycleOwner.get().lifecycleScope
        appScope.launch {
            tokenStore.accessToken.collect { latestToken = it }
        }

        // 3) Buat HttpClient yang injeksi BASE_URL + Authorization header dinamis
        httpClient = createHttpClient( // ✅ pastikan pakai BASE_URL
            tokenProvider = { latestToken }         // ✅ header Authorization
        )

        // 4) Init API
        authApi = AuthApi(httpClient)
        convApi = ConversationsApi(httpClient)
        chatApi = ChatApi(httpClient)
        messagesApi = MessagesApi(httpClient)
    }
}
