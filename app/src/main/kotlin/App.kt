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

    // Initialize voice input components
    val audioRecorder = AudioRecorder()
    val whisperModelPath = args.getOrNull(1) ?: "models/ggml-base.bin"
    val whisperTranscriber = WhisperTranscriber(whisperModelPath)

    var whisperAvailable = false
    println("Инициализация Whisper модели...")
    try {
        whisperTranscriber.initialize()
        println("✓ Whisper готов к использованию")
        whisperAvailable = true
    } catch (e: Exception) {
        println("⚠️ Whisper не доступен: ${e.message}")
        println("Голосовой ввод будет отключен")
    }

    val voiceInputHandler = VoiceInputHandler(audioRecorder, whisperTranscriber)

    val conversationHistory = mutableListOf<Message>()
    val model = "qwen3-coder"

    println("=== Ollama Chat ===")
    if (whisperAvailable) {
        println("Введите ваш запрос (или 'exit' для выхода, 'voice' для голосового ввода, или 'load-stats' для загрузки статистики сервера)")
    } else {
        println("Введите ваш запрос (или 'exit' для выхода, или 'load-stats' для загрузки статистики сервера)")
    }
    println()

    while (true) {
        print("Вы (или 'voice' для голосового ввода, 'exit' для выхода): ")
        var userInput = readlnOrNull()?.trim() ?: break

        if (userInput.isEmpty()) continue

        if (userInput.equals("exit", ignoreCase = true)) {
            whisperTranscriber.close()
            println("До свидания!")
            break
        }

        // Handle voice input command
        if (userInput.equals("voice", ignoreCase = true)) {
            if (!whisperAvailable) {
                println("⚠️ Голосовой ввод недоступен. Whisper модель не загружена.")
                println("Используйте текстовый ввод")
                continue
            }

            val voiceText = try {
                voiceInputHandler.captureVoiceInput()
            } catch (e: Exception) {
                println("❌ Ошибка голосового ввода: ${e.message}")
                println("Используйте текстовый ввод")
                null
            }

            if (voiceText.isNullOrBlank()) {
                println("Голосовой ввод не распознан, попробуйте снова")
                continue
            }

            userInput = voiceText
            println()
            println("Вы: $userInput")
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
