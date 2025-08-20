package com.example.chat_fe.network
import android.util.Log
import com.example.chat_fe.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.*
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import io.ktor.http.takeFrom   // ⬅️ tambahkan ini


/**
 * tokenProvider() akan dipanggil SETIAP request.
 * Jika token ada, header Authorization otomatis terpasang.
 */
fun createHttpClient(tokenProvider: () -> String?): HttpClient = HttpClient(OkHttp) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    install(Logging) {
        level = LogLevel.INFO
        logger = object : Logger { override fun log(message: String) { Log.d("KTOR", message) } }
    }


    install(DefaultRequest) {
// Base URL ke backend kamu
        url { takeFrom(BuildConfig.BASE_URL) }


// Jangan paksa Content-Type di GET/SSE; hanya set jika belum ada
        if (headers[HttpHeaders.ContentType] == null) {
            headers.append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
        }
// Accept juga hanya jika belum diset (SSE akan set text/event-stream sendiri)
        if (headers[HttpHeaders.Accept] == null) {
            headers.append(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }


// ⬇️ Inject Authorization terbaru dari TokenStore setiap request
        headers.remove(HttpHeaders.Authorization)
        val token = tokenProvider()?.takeIf { !it.isNullOrBlank() }
        if (token != null) headers.append(HttpHeaders.Authorization, "Bearer $token")
    }
}