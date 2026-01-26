package com.khan366kos.app

import kotlinx.coroutines.runBlocking
import java.io.File

fun loadServerStats(): String? {
    // Try to find the stats file in resources
    val fileName = "server_stats_20260124_075722.txt"
    val classLoader = Thread.currentThread().contextClassLoader
    val resourceStream = classLoader.getResourceAsStream(fileName)

    return if (resourceStream != null) {
        resourceStream.bufferedReader().use { reader ->
            reader.readText()
        }
    } else {
        // If not found in resources, try to read from the file system
        val file = File("src/main/resources/$fileName")
        if (file.exists()) {
            file.readText()
        } else {
            null
        }
    }
}

fun main(args: Array<String>): Unit = runBlocking {
    val ollamaClient = OllamaClient(args[0])
    val conversationHistory = mutableListOf<Message>()
    val model = "qwen3-coder"

    println("=== Ollama Chat ===")
    println("Введите ваш запрос (или 'exit' для выхода, или 'load-stats' для загрузки статистики сервера)")
    println()

    while (true) {
        print("Вы: ")
        val userInput = readlnOrNull()?.trim() ?: break

        if (userInput.isEmpty()) continue
        if (userInput.equals("exit", ignoreCase = true)) {
            println("До свидания!")
            break
        }

        // Check if user wants to load server stats
        if (userInput.equals("load-stats", ignoreCase = true)) {
            println("Загрузка статистики сервера...")
            val statsContent = loadServerStats()

            if (statsContent != null) {
                println("Статистика сервера:")
                println(statsContent)

                // Add the stats as a system message to the conversation
                conversationHistory.add(Message(role = "system", content = "Статистика сервера:\n\n$statsContent"))

                println("Статистика сервера добавлена в историю чата.")
            } else {
                println("Не удалось загрузить файл статистики сервера.")
            }
            println()
            continue
        }

        println()

        conversationHistory.add(Message("system", content = systemPromptBackendDeveloper))

        conversationHistory.add(Message(role = "user", content = userInput))

        val chatRequest = OllamaChatRequest(
            model = model,
            messages = conversationHistory,
            stream = true,
            options = Options(temperature = 1.5)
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
