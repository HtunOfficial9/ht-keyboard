package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

data class RecordedAudio(
    val bytes: ByteArray,
    val mimeType: String,
    val durationMs: Long,
)

class AudioRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    var isRecording: Boolean = false
        private set

    fun start(): Boolean {
        if (isRecording) return false
        return try {
            val file = File(context.cacheDir, "ht_voice_${System.currentTimeMillis()}.m4a")
            outputFile = file

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(48000)
                setAudioChannels(1)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            startTimeMs = System.currentTimeMillis()
            isRecording = true
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start MediaRecorder", e)
            cleanup()
            false
        }
    }

    fun getNormalizedAmplitude(): Float {
        if (!isRecording) return 0f
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp / 22000f).coerceIn(0.06f, 1.0f)
        } catch (_: Exception) {
            0.06f
        }
    }

    fun elapsedMs(): Long {
        return if (isRecording) (System.currentTimeMillis() - startTimeMs).coerceAtLeast(0L) else 0L
    }

    fun stopAndRead(): RecordedAudio? {
        if (!isRecording) return null
        val duration = elapsedMs()
        val file = outputFile
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            isRecording = false

            if (file != null && file.exists() && file.length() > 0L) {
                val bytes = file.readBytes()
                file.delete()
                outputFile = null
                RecordedAudio(bytes = bytes, mimeType = "audio/mp4", durationMs = duration)
            } else {
                cleanup()
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop MediaRecorder", e)
            cleanup()
            null
        }
    }

    fun cancel() {
        cleanup()
    }

    private fun cleanup() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        isRecording = false
        try {
            outputFile?.delete()
        } catch (_: Exception) {
        }
        outputFile = null
    }

    companion object {
        private const val TAG = "AudioRecorderHelper"
    }
}
