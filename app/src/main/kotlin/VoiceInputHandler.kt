package com.khan366kos.app

import kotlinx.coroutines.*

class VoiceInputHandler(
    private val audioRecorder: AudioRecorder,
    private val transcriber: WhisperTranscriber
) {
    suspend fun captureVoiceInput(): String? {
        return try {
            println("🎤 Запись... (говорите, запись остановится автоматически через 20 секунд)")

            // Record audio (10 seconds max)
            val audioFile = audioRecorder.recordAudio(20)

            println("🔄 Транскрибирование...")

            val text = transcriber.transcribe(audioFile)

            if (text.isNotBlank()) {
                println("✓ Распознано: $text")
                text
            } else {
                println("⚠️ Текст не распознан")
                null
            }
        } catch (e: Exception) {
            println("❌ Ошибка: ${e.message}")
            null
        }
    }
}
