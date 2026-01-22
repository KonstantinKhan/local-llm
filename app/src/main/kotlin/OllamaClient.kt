package com.khan366kos.app

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class OllamaClient(
    val host: String,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val httpClient: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 300000 // 5 минут
            connectTimeoutMillis = 10000
            socketTimeoutMillis = 300000
        }
    }

    suspend fun response(request: OllamaRequest) =
        httpClient.post("$host:11434/api/generate") {
            contentType(ContentType.Application.Json)
            setBody(request)
            accept(ContentType.Application.Json)
        }.body<OllamaResponse>()

    suspend fun chat(request: OllamaChatRequest) =
        httpClient.post("http://localhost:11434/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
            accept(ContentType.Application.Json)
        }.body<ChatResponse>()

    fun chatStream(request: OllamaChatRequest): Flow<ChatResponse> = flow {
        httpClient.preparePost("http://localhost:11434/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
            accept(ContentType("application", "x-ndjson"))
        }.execute { response ->
            val channel = response.bodyAsChannel()
            while (!channel.isClosedForRead) {
                val line = channel.readUTF8Line() ?: break
                if (line.isNotEmpty()) {
                    try {
                        val chatResponse = json.decodeFromString<ChatResponse>(line)
                        emit(chatResponse)
                    } catch (e: Exception) {
                        println("Ошибка парсинга чанка: ${e.message}")
                        println("Сырая строка: $line")
                    }
                }
            }
        }
    }
}