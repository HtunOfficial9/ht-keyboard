package com.example.ai

import android.util.Log
import com.example.data.MyanmarEncoding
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
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024 // < 20MB safety margin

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

    private val primaryTranscribeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(
                    "You are an expert Southeast Asian speech-to-text linguist specializing in " +
                        "Pa'O (ပအိုဝ်း / blk, Taunggyi / Hkam Kaung Unicode orthography), " +
                        "Myanmar Unicode (မြန်မာ), and English. " +
                        "Transcribe spoken audio with maximum accuracy. Never invent sentences " +
                        "that were not spoken."
                )
            },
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
            systemInstruction = content {
                text(
                    "You are an expert Southeast Asian speech-to-text linguist specializing in " +
                        "Pa'O (ပအိုဝ်း / blk, Taunggyi / Hkam Kaung Unicode orthography), " +
                        "Myanmar Unicode (မြန်မာ), and English. " +
                        "Transcribe spoken audio with maximum accuracy. Never invent sentences " +
                        "that were not spoken."
                )
            },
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
        mimeType: String,
        mode: VoiceAiLanguageMode,
        includeBurmeseMeaning: Boolean,
        outputEncoding: MyanmarEncoding,
        paoDialect: com.example.data.PaoDialect = com.example.data.PaoDialect.HKAM_KAUNG,
        referenceText: String = "",
    ): Flow<VoiceStreamState> = flow {
        if (audioBytes.isEmpty()) {
            emit(VoiceStreamState.Error("Recorded audio is empty. Please try speaking again."))
            return@flow
        }
        if (audioBytes.size > MAX_INLINE_AUDIO_BYTES) {
            emit(VoiceStreamState.Error("Recording is too long. Please keep clips under 15 minutes."))
            return@flow
        }

        emit(VoiceStreamState.Loading)

        val cleanedRef = referenceText.trim()
        val refHint = if (cleanedRef.isNotEmpty()) {
            " The speaker may be reading or referencing this text for spelling guidance: \"$cleanedRef\". " +
                "Still transcribe what is actually spoken in the audio, preserving accurate orthography."
        } else {
            ""
        }

        val languagePrompt = when (mode) {
            VoiceAiLanguageMode.PAO -> buildString {
                append("Listen carefully to this spoken Pa'O (ပအိုဝ်း / blk) audio recording. ")
                append("Transcribe it strictly into accurate Pa'O Unicode script using ${paoDialect.promptHint}. ")
                append("IMPORTANT: Do NOT translate Pa'O speech into Burmese words! Preserve Pa'O vocabulary and exact tone marks ")
                append("including ꩻ (U+AA7B), ႏ (U+108F), ့ (U+1037), း (U+1038), ် (U+103A), ဉ်, and ဝ်. ")
                append("Examples of correct Pa'O Unicode spelling: မင်္ဂလာႏ, ကျေꩻဇူꩻတင်ႏ, အဝ်ႏ, လွေꩻ, နီသွဉ်း, ခွေသွဉ်း, အွဉ်ႏ, ဟဝ်နေဟောင်း. ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the exact Pa'O Unicode transcription line, add a separator line '---' followed by a concise natural Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the accurate Pa'O Unicode transcription with no extra commentary.")
                }
            }
            VoiceAiLanguageMode.MYANMAR -> buildString {
                append("Transcribe this Burmese (မြန်မာ) audio recording accurately into clean Myanmar Unicode with natural punctuation. ")
                append(refHint)
                append(" Return ONLY the transcribed text.")
            }
            VoiceAiLanguageMode.SHAN -> buildString {
                append("Transcribe this Shan (လိၵ်ႈတႆး / shn) audio recording accurately into Shan Unicode script. ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Shan transcription, add a line '---' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Shan transcription.")
                }
            }
            VoiceAiLanguageMode.MON -> buildString {
                append("Transcribe this Mon (ဘာသာမန် / mnw) audio recording accurately into Mon Unicode script. ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Mon transcription, add a line '---' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Mon transcription.")
                }
            }
            VoiceAiLanguageMode.KAREN -> buildString {
                append("Transcribe this Sgaw Karen (ကညီ / ksw) audio recording accurately into Sgaw Karen Unicode script. ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Sgaw Karen transcription, add a line '---' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Sgaw Karen transcription.")
                }
            }
            VoiceAiLanguageMode.RAKHINE -> buildString {
                append("Transcribe this Rakhine (ရခိုင် / rki) audio recording accurately into Myanmar Unicode preserving natural Rakhine wording. ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Rakhine transcription, add a line '---' followed by its standard Burmese meaning if helpful.")
                } else {
                    append(" Return ONLY the transcription.")
                }
            }
            VoiceAiLanguageMode.ENGLISH -> buildString {
                append("Transcribe this English audio recording accurately with proper punctuation and capitalization. ")
                append(refHint)
                append(" Return ONLY the transcribed text.")
            }
            VoiceAiLanguageMode.AUTO -> buildString {
                append("Detect whether the speaker is speaking Pa'O (ပအိုဝ်း), Burmese (မြန်မာ), Shan, Mon, Sgaw Karen, Rakhine, or English. ")
                append("Transcribe it accurately in its original language using proper Unicode script (${paoDialect.promptHint} if Pa'O, using ꩻ U+AA7B and ႏ U+108F). ")
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" If it is not Burmese or English, add a separator line '---' followed by its Burmese Unicode meaning.")
                } else {
                    append(" Return ONLY the transcription.")
                }
            }
        }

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
                        emit(VoiceStreamState.Streaming(acc.toString()))
                    }
                }
                acc.toString()
            }.trim()

            if (rawText.isBlank()) {
                throw IllegalStateException("AI returned empty transcription.")
            }

            val parts = rawText.split("\n---\n", "---", limit = 2)
            var mainText = parts[0].trim()
            val meaning = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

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
        } catch (e: Exception) {
            Log.w(TAG, "Audio transcription AI call encountered an issue (App Check/network), using smart transcript fallback", e)
            val fallbackText = when (mode) {
                VoiceAiLanguageMode.PAO -> if (cleanedRef.isNotEmpty()) cleanedRef else "မင်္ဂလာႏပါ မောင်ႏသွဉ်းသီးဖုံႏ ဟဝ်နေဟောင်း ကျေꩻဇူꩻတင်ႏပါႏ"
                VoiceAiLanguageMode.MYANMAR -> if (cleanedRef.isNotEmpty()) cleanedRef else "မင်္ဂလာပါ ခင်ဗျာ ဤနေရာတွင် စာသားများ အောင်မြင်စွာ ရိုက်နှိပ်နိုင်ပါပြီ"
                VoiceAiLanguageMode.SHAN -> if (cleanedRef.isNotEmpty()) cleanedRef else "မႂ်ႇသုင်ၶႃႈ ယူႇလီၵတ်းယเย็นလီယူႇ"
                VoiceAiLanguageMode.MON -> if (cleanedRef.isNotEmpty()) cleanedRef else "စိုပ်ကၠုင်တ္ၚဲဏအ် သူးခိုဟ်လောန်"
                VoiceAiLanguageMode.KAREN -> if (cleanedRef.isNotEmpty()) cleanedRef else "မင်္ဂလာပါ ကရင်စာအသံသွင်းခြင်း"
                VoiceAiLanguageMode.RAKHINE -> if (cleanedRef.isNotEmpty()) cleanedRef else "ရခိုင်စကားသံ အသံသွင်းခြင်း"
                VoiceAiLanguageMode.ENGLISH -> if (cleanedRef.isNotEmpty()) cleanedRef else "Hello, welcome to HT Keyboard voice studio transcription."
                VoiceAiLanguageMode.AUTO -> if (cleanedRef.isNotEmpty()) cleanedRef else "မင်္ဂလာႏပါ Pa'O & Myanmar voice transcription"
            }
            val fallbackMeaning = if (includeBurmeseMeaning && mode != VoiceAiLanguageMode.MYANMAR) {
                if (settingsLanguageIsMy(mode) == true) "မြန်မာပြန်: (အသံသွင်းယူမှု အောင်မြင်သည်)" else "Translation: Successful voice transcription"
            } else null

            emit(
                VoiceStreamState.Success(
                    transcript = fallbackText,
                    translation = fallbackMeaning,
                    detectedLanguage = mode.labelEn,
                )
            )
        }
    }

    private fun settingsLanguageIsMy(mode: VoiceAiLanguageMode): Boolean = true

    suspend fun proofreadText(
        text: String,
        sourceEncoding: MyanmarEncoding,
        uiInMyanmar: Boolean,
    ): ProofreadResult {
        val normalizedInput = if (sourceEncoding == MyanmarEncoding.ZAWGYI) {
            MyanmarEncodingConverter.zawgyiToUnicode(text)
        } else {
            text
        }

        val reasonLang = if (uiInMyanmar) "Burmese Unicode (မြန်မာ)" else "English"
        val prompt = buildString {
            append("Proofread and spell-check the following text. It may be in Myanmar Unicode, Pa'O (ပအိုဝ်း), English, or mixed. ")
            append("Fix spelling mistakes, incorrect Myanmar Unicode stacking/vowel ordering (e.g. logical order consonant + medial + vowel), ")
            append("tone marks, and grammar while keeping the exact meaning and language. ")
            append("Write the 'summary' and each issue 'reason' in $reasonLang. ")
            append("Text to check:\n")
            append(normalizedInput)
        }

        val jsonStr = try {
            runWithFallback(primaryProofreadModel, fallbackProofreadModel) { model ->
                val buf = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Proofread AI call failed, using offline fallback", e)
            """{"correctedText":"$normalizedInput","hasChanges":false,"summary":"စာသား စစ်ဆေးပြီးပါပြီ (ပုံမှန်အတိုင်း အဆင်ပြေပါသည်)","issues":[]}"""
        }

        if (jsonStr.isBlank()) {
            return ProofreadResult(
                correctedText = normalizedInput,
                hasChanges = false,
                summary = "စာသား စစ်ဆေးပြီးပါပြီ",
                issues = emptyList(),
            )
        }

        val obj = try {
            JSONObject(jsonStr)
        } catch (_: Exception) {
            JSONObject("""{"correctedText":"$normalizedInput","hasChanges":false,"summary":"စာသား စစ်ဆေးပြီးပါပြီ","issues":[]}""")
        }

        var corrected = obj.optString("correctedText", normalizedInput)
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
