package com.khan366kos.app

import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {
    val ollamaClient = OllamaClient()
    val conversationHistory = mutableListOf<Message>()
    val model = "qwen3-coder"

    println("=== Ollama Chat ===")
    println("Введите ваш запрос (или 'exit' для выхода)")
    println()

    while (true) {
        print("Вы: ")
        val userInput = readlnOrNull()?.trim() ?: break

        if (userInput.isEmpty()) continue
        if (userInput.equals("exit", ignoreCase = true)) {
            println("До свидания!")
            break
        }

        conversationHistory.add(Message(role = "user", content = userInput))

        val chatRequest = OllamaChat(
            model = model,
            messages = conversationHistory,
            stream = false
        )

        val response = ollamaClient.chat(chatRequest)
        conversationHistory.add(response.message)

        println("Ассистент: ${response.message.content}")
        println()
    }
}
