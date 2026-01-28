package com.khan366kos.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import javax.sound.sampled.*

class AudioRecorder {
    private val audioFormat = AudioFormat(
        16000.0f,  // 16 kHz (стандарт Whisper)
        16,         // 16 bits
        1,          // Mono
        true,       // Signed
        false       // Little-endian
    )

    private var targetLine: TargetDataLine? = null
    private var isRecording = false

    suspend fun recordAudio(maxDurationSeconds: Int): File = withContext(Dispatchers.IO) {
        val info = DataLine.Info(TargetDataLine::class.java, audioFormat)

        if (!AudioSystem.isLineSupported(info)) {
            throw IllegalStateException("Микрофон не поддерживается на этой системе")
        }

        try {
            targetLine = AudioSystem.getLine(info) as TargetDataLine
            targetLine?.open(audioFormat)
            targetLine?.start()

            isRecording = true

            val outputStream = ByteArrayOutputStream()
            val buffer = ByteArray(4096)

            // Calculate maximum number of bytes to read
            val maxBytes = (audioFormat.sampleRate * audioFormat.frameSize * maxDurationSeconds).toInt()
            var totalBytesRead = 0

            while (isRecording && totalBytesRead < maxBytes) {
                val bytesToRead = minOf(buffer.size, maxBytes - totalBytesRead)
                val bytesRead = targetLine?.read(buffer, 0, bytesToRead) ?: 0

                if (bytesRead > 0) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                }
            }

            targetLine?.stop()
            targetLine?.close()

            // Save to temporary WAV file
            val tempFile = File.createTempFile("audio_recording_", ".wav")
            val audioInputStream = AudioInputStream(
                ByteArrayInputStream(outputStream.toByteArray()),
                audioFormat,
                totalBytesRead.toLong() / audioFormat.frameSize
            )

            AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, tempFile)
            tempFile
        } catch (e: LineUnavailableException) {
            throw IllegalStateException("Микрофон недоступен: ${e.message}")
        } finally {
            targetLine?.stop()
            targetLine?.close()
            isRecording = false
        }
    }

    fun stopRecording() {
        isRecording = false
    }
}
