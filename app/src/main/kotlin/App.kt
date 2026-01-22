package com.khan366kos.app

import kotlinx.coroutines.runBlocking

fun main(args: Array<String>): Unit = runBlocking {
    val ollamaClient = OllamaClient(args[0])
    val conversationHistory = mutableListOf<Message>()
    val model = "qwen3:30b"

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

        println()

//        conversationHistory.add(Message("system", content = systemPrompts))

        conversationHistory.add(Message(role = "user", content = userInput))

        val chatRequest = OllamaChatRequest(
            model = model,
            messages = conversationHistory,
            stream = true,
//            options = Options(temperature = 0.2)
        )

        print("Ассистент: ")
        val fullContent = StringBuilder()

        ollamaClient.chatStream(chatRequest).collect { chunk ->
            val content = chunk.message.content
            print(content)
            System.out.flush()
            fullContent.append(content)
        }

        println()
        println()

        conversationHistory.add(Message(role = "assistant", content = fullContent.toString()))
    }
}
