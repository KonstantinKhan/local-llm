package com.khan366kos.app

import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {
    val ollamaClient = OllamaClient()
    val response = ollamaClient.response(OllamaRequest(
        model = "qwen3-coder",
        prompt = "Напиши пример data class на Kotlin",
    ))
    println(response)
}
