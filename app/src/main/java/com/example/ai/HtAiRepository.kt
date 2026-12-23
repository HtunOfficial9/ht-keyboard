package com.example.ai

import android.util.Log
import com.example.audio.AudioRecordingSpec
import com.example.data.MyanmarEncoding
import com.example.data.PaoDialect
import com.example.keyboard.MyanmarEncodingConverter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HtAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class VoiceAiLanguageMode(
    val id: String,
    val labelMy: String,
    val labelEn: String,
    val shortBadge: String,
    val subtitleMy: String,
    val subtitleEn: String,
) {
    PAO(
        "pao",
        "ပအိုဝ်း · ပအိုဝ်း",
        "Pa'O (ပအိုဝ်း)",
        "Pa'O",
        "ကိုယ်ပိုင်စကား ပြောရန် သို့မဟုတ် စာကြောင်း ဖတ်ရန်",
        "Speak freely or read a Pa'O sentence aloud"
    ),
    MYANMAR(
        "my",
        "မြန်မာ",
        "Burmese (မြန်မာ)",
        "MM",
        "ကိုယ်ပိုင်စကား ပြောရန် သို့မဟုတ် စာကြောင်း ဖတ်ရန်",
        "Natural Burmese Unicode transcription"
    ),
    SHAN(
        "shn",
        "လိၵ်ႈတႆး · ရှမ်း",
        "Shan (ရှမ်း)",
        "SHN",
        "ပြောဆိုသံကို ရှမ်းယူနီကုဒ်သို့ ပြောင်းပေးမည်",
        "Shan Unicode speech-to-text"
    ),
    MON(
        "mnw",
        "ဘာသာမန် · မွန်",
        "Mon (မွန်)",
        "MNW",
        "ပြောဆိုသံကို မွန်ယူနီကုဒ်သို့ ပြောင်းပေးမည်",
        "Mon Unicode speech-to-text"
    ),
    KAREN(
        "ksw",
        "ကညီ · စကောကရင်",
        "Sgaw Karen (ကရင်)",
        "KSW",
        "ပြောဆိုသံကို စကောကရင် ယူနီကုဒ်သို့ ပြောင်းပေးမည်",
        "Sgaw Karen Unicode speech-to-text"
    ),
    RAKHINE(
        "rki",
        "ရခိုင်",
        "Rakhine (ရခိုင်)",
        "RKI",
        "ပြောဆိုသံကို ရခိုင်စာသားသို့ ပြောင်းပေးမည်",
        "Rakhine speech-to-text"
    ),
    ENGLISH(
        "en",
        "English",
        "English",
        "EN",
        "Speak clearly in English",
        "English speech-to-text with punctuation"
    ),
    AUTO(
        "auto",
        "အလိုအလျောက်",
        "Auto Detect",
        "AUTO",
        "ဘာသာစကား အလိုအလျောက် ခွဲခြားပေးမည်",
        "Automatically detects spoken language"
    );
}

sealed interface VoiceStreamState {
    data object Loading : VoiceStreamState
    data class Streaming(val partialText: String) : VoiceStreamState
    data class Success(
        val transcript: String,
        val translation: String?,
        val detectedLanguage: String,
    ) : VoiceStreamState
    data class Error(val message: String) : VoiceStreamState
}

data class ProofreadIssue(
    val original: String,
    val suggestion: String,
    val reason: String,
)

data class ProofreadResult(
    val correctedText: String,
    val hasChanges: Boolean,
    val summary: String,
    val issues: List<ProofreadIssue>,
)

class HtAiRepository {

    private val transcribeSystemInstruction by lazy {
        content {
            text(PaoVoiceStandards.buildTranscribeSystemInstruction())
        }
    }

    private val primaryTranscribeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = transcribeSystemInstruction,
        )
    }

    private val fallbackTranscribeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = transcribeSystemInstruction,
        )
    }

    private val proofreadSchema = Schema.obj(
        properties = mapOf(
            "correctedText" to Schema.string(description = "The corrected full text with proper spelling, grammar, and Unicode ordering."),
            "hasChanges" to Schema.boolean(description = "True if any spelling, grammar, or Unicode ordering fix was made."),
            "summary" to Schema.string(description = "Short 1-sentence summary of the review."),
            "issues" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "original" to Schema.string(description = "Original misspelled or awkward word/phrase."),
                        "suggestion" to Schema.string(description = "Corrected word/phrase."),
                        "reason" to Schema.string(description = "Brief reason for the fix."),
                    )
                ),
                description = "List of individual spelling or grammar corrections."
            ),
        ),
    )

    private fun proofreadConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = proofreadSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryProofreadModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = proofreadConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackProofreadModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = proofreadConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun transcribeAudio(
        audioBytes: ByteArray,
        mimeType: String = AudioRecordingSpec.MIME_TYPE,
        mode: VoiceAiLanguageMode,
        includeBurmeseMeaning: Boolean,
        outputEncoding: MyanmarEncoding,
        paoDialect: PaoDialect = PaoDialect.HKAM_KAUNG,
        referenceText: String = "",
        autoPunctuation: Boolean = true,
    ): Flow<VoiceStreamState> = flow {
        if (audioBytes.isEmpty()) {
            emit(VoiceStreamState.Error("Recorded audio is empty. Please try speaking again."))
            return@flow
        }
        if (audioBytes.size > AudioRecordingSpec.MAX_INLINE_AUDIO_BYTES) {
            emit(VoiceStreamState.Error("Recording is too long. Please keep clips under 12 minutes."))
            return@flow
        }

        emit(VoiceStreamState.Loading)

        val languagePrompt = PaoVoiceStandards.buildTranscriptionPrompt(
            mode = mode,
            dialect = paoDialect,
            includeBurmeseMeaning = includeBurmeseMeaning,
            referenceText = referenceText,
            autoPunctuation = autoPunctuation,
        )

        val inputContent = content {
            inlineData(audioBytes, mimeType)
            text(languagePrompt)
        }

        try {
            val rawText = runWithFallback(primaryTranscribeModel, fallbackTranscribeModel) { model ->
                val acc = StringBuilder()
                model.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        val partial = PaoVoiceStandards.splitTranscriptAndMeaning(
                            raw = acc.toString(),
                            isStreaming = true,
                        ).transcript
                        if (partial.isNotEmpty()) {
                            emit(VoiceStreamState.Streaming(partial))
                        }
                    }
                }
                acc.toString()
            }.trim()

            if (rawText.isBlank()) {
                emit(VoiceStreamState.Error("No speech could be transcribed. Please speak clearly near the microphone."))
                return@flow
            }

            val parsed = PaoVoiceStandards.splitTranscriptAndMeaning(
                raw = rawText,
                isStreaming = false,
            )
            var mainText = parsed.transcript
            val meaning = parsed.translation

            if (mainText.isBlank()) {
                emit(VoiceStreamState.Error("No speech could be transcribed. Please speak clearly near the microphone."))
                return@flow
            }

            // Pa'O always outputs authentic Pa'O Unicode; only Burmese-only mode converts to Zawgyi.
            if (outputEncoding == MyanmarEncoding.ZAWGYI && mode == VoiceAiLanguageMode.MYANMAR) {
                mainText = MyanmarEncodingConverter.unicodeToZawgyi(mainText)
            }

            emit(
                VoiceStreamState.Success(
                    transcript = mainText,
                    translation = meaning,
                    detectedLanguage = mode.labelEn,
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Audio transcription timed out", e)
            emit(VoiceStreamState.Error("Transcription timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Audio transcription failed", e)
            emit(VoiceStreamState.Error(e.localizedMessage ?: "Failed to transcribe audio."))
        }
    }

    suspend fun proofreadText(
        text: String,
        sourceEncoding: MyanmarEncoding,
        uiInMyanmar: Boolean,
        paoDialect: PaoDialect = PaoDialect.HKAM_KAUNG,
    ): ProofreadResult {
        val normalizedInput = if (sourceEncoding == MyanmarEncoding.ZAWGYI) {
            MyanmarEncodingConverter.zawgyiToUnicode(text)
        } else {
            text
        }

        val prompt = PaoVoiceStandards.buildProofreadPrompt(
            normalizedInput = normalizedInput,
            dialect = paoDialect,
            uiInMyanmar = uiInMyanmar,
        )

        val jsonStr = runWithFallback(primaryProofreadModel, fallbackProofreadModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        if (jsonStr.isBlank()) {
            throw IllegalStateException("AI returned an empty spell-check response.")
        }

        val obj = JSONObject(jsonStr)
        var corrected = PaoVoiceStandards.normalizeTranscript(
            obj.optString("correctedText", normalizedInput)
        )
        if (sourceEncoding == MyanmarEncoding.ZAWGYI) {
            corrected = MyanmarEncodingConverter.unicodeToZawgyi(corrected)
        }
        val hasChanges = obj.optBoolean("hasChanges", corrected != text)
        val summary = obj.optString("summary", "")
        val issuesArr = obj.optJSONArray("issues")
        val issues = buildList {
            if (issuesArr != null) {
                for (i in 0 until issuesArr.length()) {
                    val item = issuesArr.optJSONObject(i) ?: continue
                    add(
                        ProofreadIssue(
                            original = item.optString("original", ""),
                            suggestion = item.optString("suggestion", ""),
                            reason = item.optString("reason", ""),
                        )
                    )
                }
            }
        }
        return ProofreadResult(
            correctedText = corrected,
            hasChanges = hasChanges,
            summary = summary,
            issues = issues,
        )
    }
}
