// network/ChatApi.kt
package com.example.chat_fe.network

import com.example.chat_fe.model.ChatEvent
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.*
import io.ktor.client.request.accept
import io.ktor.client.request.parameter
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ChatApi(private val client: HttpClient) {
    data class ChatParams(
        val model: String = "openai/gpt-oss-120b",
        val conversationId: String? = null,
        val prompt: String
    )

    private val json = Json { ignoreUnknownKeys = true }

    fun stream(params: ChatParams): Flow<ChatEvent> = flow {
        // gunakan prepareGet→execute agar response tidak cepat di-GC
        val statement = client.prepareGet("/api/chat") {
            accept(ContentType.Text.EventStream)
            parameter("model", params.model)
            parameter("prompt", params.prompt)
            params.conversationId?.let { parameter("conversationId", it) }
        }

        statement.execute { resp: HttpResponse ->
            if (resp.status != HttpStatusCode.OK) {
                // tampilkan body error bila ada (debug)
                val errTxt = runCatching { resp.body<String>() }.getOrDefault("HTTP ${resp.status.value}")
                emit(ChatEvent.Error("SSE HTTP ${resp.status.value}: $errTxt"))
                return@execute
            }

            val ch = resp.bodyAsChannel()
            var currentEvent: String? = null

            while (currentCoroutineContext().isActive) {
                val line = ch.readUTF8Line(Int.MAX_VALUE) ?: break
                if (line.isBlank()) continue
                if (line.startsWith(":")) continue // komentar SSE

                if (line.startsWith("event:")) {
                    currentEvent = line.removePrefix("event:").trim()
                    if (currentEvent.equals("done", ignoreCase = true)) {
                        emit(ChatEvent.Done)
                    }
                    continue
                }

                if (line.startsWith("data:")) {
                    // ❌ JANGAN .trim() — biar leading space tetap ada
                    val raw = line.removePrefix("data:")
                    // sebagian server menulis "data: <spasi>...", buang SATU spasi opsional
                    val data = if (raw.startsWith(" ")) raw.drop(1) else raw
                    val dataForCheck = data.trim() // hanya untuk cek kontrol, bukan untuk emit

                    when (currentEvent) {
                        "done" -> { currentEvent = null; continue } // abaikan payload [END]
                        "conversation" -> {
                            // payload JSON {id,title}
                            if (data.trimStart().startsWith("{")) {
                                runCatching {
                                    val obj = json.parseToJsonElement(data).jsonObject
                                    val id = obj["id"]?.jsonPrimitive?.contentOrNull
                                    val title = obj["title"]?.jsonPrimitive?.contentOrNull
                                    if (id != null) emit(ChatEvent.ConversationCreated(id, title))
                                }
                                currentEvent = null
                                continue
                            }
                        }
                        "error" -> {
                            emit(ChatEvent.Error(dataForCheck.ifBlank { "stream error" }))
                            currentEvent = null
                            continue
                        }
                    }

                    // ✅ kirim token persis apa adanya (dengan leading space jika ada)
                    if (data.isNotEmpty()) emit(ChatEvent.Token(data))
                    currentEvent = null
                    yield()
                }
            }
        }
    }
}
