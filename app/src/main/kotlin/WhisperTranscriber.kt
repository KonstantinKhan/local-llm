package com.khan366kos.app

import io.github.givimad.whisperjni.WhisperJNI
import io.github.givimad.whisperjni.WhisperContext
import io.github.givimad.whisperjni.WhisperFullParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem

class WhisperTranscriber(
    private val modelPath: String = "models/ggml-base.bin"
) {
    private lateinit var whisper: WhisperJNI
    private lateinit var ctx: WhisperContext

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val modelFile = File(modelPath)
        if (!modelFile.exists()) {
            throw IllegalStateException(
                "Модель Whisper не найдена: $modelPath\n" +
                "Скачайте модель:\n" +
                "mkdir -p models\n" +
                "curl -L https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin -o models/ggml-base.bin"
            )
        }

        try {
            // Явная загрузка нативной библиотеки
            WhisperJNI.loadLibrary()

            whisper = WhisperJNI()
            ctx = whisper.init(modelFile.toPath())
        } catch (e: Exception) {
            throw IllegalStateException("Не удалось инициализировать Whisper: ${e.message}", e)
        }
    }

    suspend fun transcribe(audioFile: File): String = withContext(Dispatchers.IO) {
        try {
            // Read WAV file and convert to float samples
            val samples = readAudioSamples(audioFile)

            // Create transcription parameters
            val params = WhisperFullParams()
            params.language = "auto"  // Auto-detect language
            params.translate = false
            params.printProgress = false
            params.printRealtime = false

            // Perform transcription
            val result = whisper.full(ctx, params, samples, samples.size)

            if (result != 0) {
                throw IllegalStateException("Ошибка транскрибации, код: $result")
            }

            // Extract text from segments
            val numSegments = whisper.fullNSegments(ctx)
            val transcription = StringBuilder()

            for (i in 0 until numSegments) {
                val text = whisper.fullGetSegmentText(ctx, i)
                transcription.append(text)
            }

            transcription.toString().trim()
        } finally {
            // Clean up temporary file
            try {
                audioFile.delete()
            } catch (e: Exception) {
                // Ignore cleanup errors
            }
        }
    }

    private fun readAudioSamples(file: File): FloatArray {
        val audioInputStream: AudioInputStream = AudioSystem.getAudioInputStream(file)
        val format = audioInputStream.format

        // Read all bytes
        val audioBytes = audioInputStream.readAllBytes()

        // Convert bytes to float samples
        val samples = FloatArray(audioBytes.size / 2)  // 16-bit = 2 bytes per sample
        val buffer = ByteBuffer.wrap(audioBytes).order(ByteOrder.LITTLE_ENDIAN)

        for (i in samples.indices) {
            // Read 16-bit sample and normalize to [-1.0, 1.0]
            val sample = buffer.getShort().toInt()
            samples[i] = sample / 32768.0f
        }

        return samples
    }

    fun close() {
        try {
            if (::ctx.isInitialized) {
                ctx.close()
            }
        } catch (e: Exception) {
            // Ignore cleanup errors
        }
    }
}
