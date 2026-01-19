package com.khan366kos.app

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class OllamaClient {
    private val httpClient: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
    }

    suspend fun response(request: OllamaRequest) =
        httpClient.post("http://localhost:11434/api/generate") {
            contentType(ContentType.Application.Json)
            setBody(request)
            accept(ContentType.Application.Json)
        }.body<OllamaResponse>()

    suspend fun chat(request: OllamaChat) =
        httpClient.post("http://localhost:11434/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
            accept(ContentType.Application.Json)
        }.body<ChatResponse>()
}