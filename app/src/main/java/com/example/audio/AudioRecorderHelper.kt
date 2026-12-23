package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

/**
 * Single standardized audio format sent to AI from both Voice AI Studio and HT Keyboard IME.
 * 16 kHz mono AAC (64 kbps) preserves Pa'O tonal clarity while keeping upload sizes compact.
 */
object AudioRecordingSpec {
    const val FILE_PREFIX = "ht_voice_"
    const val FILE_EXTENSION = "m4a"
    const val MIME_TYPE = "audio/mp4"
    const val SAMPLE_RATE_HZ = 16_000
    const val BIT_RATE_BPS = 64_000
    const val CHANNELS = 1
    const val MIN_DURATION_MS = 450L
    const val MIN_FILE_BYTES = 1_024
    const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024 // < 20MB safety margin
    const val MAX_DURATION_MS = 12 * 60 * 1000L // 12 min safety limit
}

enum class AudioValidationError {
    TOO_SHORT,
    TOO_LONG,
    EMPTY,
}

data class RecordedAudio(
    val bytes: ByteArray,
    val mimeType: String = AudioRecordingSpec.MIME_TYPE,
    val durationMs: Long,
    val sampleRateHz: Int = AudioRecordingSpec.SAMPLE_RATE_HZ,
    val channels: Int = AudioRecordingSpec.CHANNELS,
    val bitRateBps: Int = AudioRecordingSpec.BIT_RATE_BPS,
) {
    fun validateForAi(): AudioValidationError? = when {
        bytes.isEmpty() -> AudioValidationError.EMPTY
        durationMs < AudioRecordingSpec.MIN_DURATION_MS || bytes.size < AudioRecordingSpec.MIN_FILE_BYTES ->
            AudioValidationError.TOO_SHORT
        bytes.size > AudioRecordingSpec.MAX_INLINE_AUDIO_BYTES || durationMs > AudioRecordingSpec.MAX_DURATION_MS ->
            AudioValidationError.TOO_LONG
        else -> null
    }
}

class AudioRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    @Volatile
    var isRecording: Boolean = false
        private set

    init {
        cleanupStaleFiles()
    }

    @Synchronized
    fun start(): Boolean {
        if (isRecording) return false
        cleanupStaleFiles()

        // Prefer VOICE_RECOGNITION for cleaner tonal speech capture without aggressive media AGC;
        // fall back to MIC if a device rejects VOICE_RECOGNITION.
        val audioSources = listOf(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.MIC,
        )
        for (source in audioSources) {
            if (tryStartWithSource(source)) {
                return true
            }
            cleanup()
        }
        return false
    }

    private fun tryStartWithSource(audioSource: Int): Boolean {
        return try {
            val file = File(
                context.cacheDir,
                "${AudioRecordingSpec.FILE_PREFIX}${System.currentTimeMillis()}.${AudioRecordingSpec.FILE_EXTENSION}"
            )
            outputFile = file

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(audioSource)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(AudioRecordingSpec.SAMPLE_RATE_HZ)
                setAudioEncodingBitRate(AudioRecordingSpec.BIT_RATE_BPS)
                setAudioChannels(AudioRecordingSpec.CHANNELS)
                setMaxDuration(AudioRecordingSpec.MAX_DURATION_MS.toInt())
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            startTimeMs = System.currentTimeMillis()
            isRecording = true
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start MediaRecorder with source=$audioSource", e)
            false
        }
    }

    @Synchronized
    fun getNormalizedAmplitude(): Float {
        if (!isRecording) return 0f
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp / 22000f).coerceIn(0.06f, 1.0f)
        } catch (_: Exception) {
            0.06f
        }
    }

    @Synchronized
    fun elapsedMs(): Long {
        return if (isRecording) (System.currentTimeMillis() - startTimeMs).coerceAtLeast(0L) else 0L
    }

    @Synchronized
    fun stopAndRead(): RecordedAudio? {
        if (!isRecording) return null
        val duration = elapsedMs()
        val file = outputFile
        val mr = recorder
        recorder = null
        outputFile = null
        isRecording = false
        return try {
            mr?.stop()
            if (file != null && file.exists() && file.length() > 0L) {
                RecordedAudio(
                    bytes = file.readBytes(),
                    mimeType = AudioRecordingSpec.MIME_TYPE,
                    durationMs = duration,
                    sampleRateHz = AudioRecordingSpec.SAMPLE_RATE_HZ,
                    channels = AudioRecordingSpec.CHANNELS,
                    bitRateBps = AudioRecordingSpec.BIT_RATE_BPS,
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop MediaRecorder", e)
            null
        } finally {
            try {
                mr?.release()
            } catch (_: Exception) {
            }
            try {
                file?.delete()
            } catch (_: Exception) {
            }
        }
    }

    @Synchronized
    fun cancel() {
        cleanup()
    }

    private fun cleanup() {
        val mr = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        isRecording = false
        try {
            mr?.stop()
        } catch (_: Exception) {
        }
        try {
            mr?.release()
        } catch (_: Exception) {
        }
        try {
            file?.delete()
        } catch (_: Exception) {
        }
    }

    private fun cleanupStaleFiles() {
        try {
            val now = System.currentTimeMillis()
            context.cacheDir.listFiles { f ->
                f.name.startsWith(AudioRecordingSpec.FILE_PREFIX) &&
                    f.name.endsWith(".${AudioRecordingSpec.FILE_EXTENSION}") &&
                    f != outputFile &&
                    (now - f.lastModified() > STALE_FILE_AGE_MS)
            }?.forEach { stale ->
                stale.delete()
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val TAG = "AudioRecorderHelper"
        private const val STALE_FILE_AGE_MS = 5 * 60 * 1000L
    }
}
