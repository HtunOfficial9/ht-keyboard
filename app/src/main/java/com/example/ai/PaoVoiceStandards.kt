package com.example.ai

import com.example.data.AppLanguage
import com.example.data.PaoDialect

data class ParsedVoiceOutput(
    val transcript: String,
    val translation: String?,
)

/**
 * Single source of truth for Pa'O (ပအိုဝ်း / blk) voice transcription standards,
 * pronunciation/orthography prompt instructions, output normalization, and error messages.
 *
 * Used identically by both the Voice AI Studio ([com.example.ui.MainViewModel]) and the
 * direct in-keyboard mic ([com.example.ime.HTKeyboardService]) so every Pa'O audio clip
 * sent to AI produces consistent Pa'O Unicode output.
 */
object PaoVoiceStandards {

    const val MEANING_SEPARATOR = "---"

    /** Core spelling anchors shared with the keyboard's quick phrases and practice sentences. */
    val PAO_SPELLING_ANCHORS: List<String> = listOf(
        "မင်္ဂလာႏ",
        "ကျေꩻဇူꩻတင်ႏ",
        "မွေး",
        "အဝ်ႏ",
        "လွေꩻ",
        "နီသွဉ်း",
        "ခွေသွဉ်း",
        "အွဉ်ႏ",
        "ဟဝ်နေဟောင်း",
        "အုံဟဝ်နေ",
        "တောင်ကြီးဝေင်ꩻ",
        "မွူးနီꩻယို",
        "ပအိုဝ်းလိတ်မူ",
        "ဟန်ႏနီꩻ",
        "မုဲင်ꩻဟောင်း",
        "လိတ်စောင်ႏယို",
    )

    private val LEADING_LABEL_REGEX = Regex(
        """^(?:(?:pa'?o|burmese|myanmar|shan|mon|karen|rakhine|english|transcript(?:ion)?|output|text|ပအိုဝ်း|မြန်မာ)\s*:\s*)+""",
        setOf(RegexOption.IGNORE_CASE),
    )
    private val CODE_FENCE_REGEX = Regex("""^```[a-zA-Z]*\s*|\s*```$""")
    private val HORIZONTAL_WHITESPACE_REGEX = Regex("""[ \t\u00A0]+""")
    private val SPACE_BEFORE_MARK_REGEX = Regex("""[ \t\u200B]+([\u102B-\u103E\u108F\uAA7B၊။])""")
    private val SEPARATOR_LINE_REGEX = Regex("""(?:\r?\n\s*---\s*(?:\r?\n|$)|[ \t]+---[ \t]+)""")

    fun buildTranscribeSystemInstruction(): String = buildString {
        append("You are an expert Southeast Asian speech-to-text linguist specializing in ")
        append("Pa'O (ပအိုဝ်း / blk) in both official Unicode standards: ")
        append("Hkam Kaung (ခမ်းကောင် / Taunggyi Northern Pa'O) and Hkam Dom (ခမ်းဒေါမ် / Thaton Southern Pa'O), ")
        append("as well as Myanmar Unicode (မြန်မာ), Shan (shn), Mon (mnw), Sgaw Karen (ksw), Rakhine (rki), and English. ")
        append("Transcribe spoken audio accurately into clean, canonical Unicode preserving the speaker's exact words and tone marks. ")
        append("Never translate Pa'O speech into Burmese words unless a translation section after '---' is explicitly requested. ")
        append("Never add commentary, labels, romanization, or sentences that were not spoken.")
    }

    fun buildDialectRules(dialect: PaoDialect): String = when (dialect) {
        PaoDialect.HKAM_KAUNG ->
            "Use Hkam Kaung / Taunggyi Northern Pa'O (ခမ်းကောင်လိတ်မူ) standard Unicode orthography. " +
                "Preserve Northern Pa'O lexical forms and tone markers strictly (e.g. အဝ်ႏ, လွေꩻ, နီသွဉ်း, ခွေသွဉ်း, အွဉ်ႏ, ဟဝ်နေဟောင်း)."
        PaoDialect.HKAM_DOM ->
            "Use Hkam Dom / Thaton Southern Pa'O (ခမ်းဒေါမ်လိတ်မူ) natural Unicode orthography. " +
                "Preserve Southern Pa'O pronunciation, vocabulary, and tone markers faithfully without forcing them into Burmese words."
    }

    fun buildPaoOrthographyRules(dialect: PaoDialect): String = buildString {
        append(buildDialectRules(dialect))
        append(" Tone & diacritic standard: ALWAYS distinguish and preserve authentic Pa'O Unicode marks: ")
        append("ꩻ (U+AA7B, Myanmar Sign Pao Karen Tone), ")
        append("ႏ (U+108F, Pa'O tone mark), ")
        append("့ (U+1037), း (U+1038), ံ (U+1036), ် (U+103A), ဉ်, and ဝ်. ")
        append("Never drop ꩻ or ႏ, and never replace them with Burmese း or ့. ")
        append("Unicode logical storage order: base consonant (+ stack/kinzi) + medial (ျ/ြ/ွ/ှ) + vowel (ေ/ိ/ီ/ု/ူ/ဲ/ါ/ာ) + anusvara/asat/final + tone mark (့/း/ꩻ/ႏ). ")
        append("CRITICAL PHONETIC RULE: Do NOT paraphrase or translate Pa'O speech into Burmese (for example, write spoken အဝ်ႏ not ရှိ, လွေꩻ not သွား, ဟဝ် not ကောင်း, မွေး not ဟုတ်, ကျေꩻဇူꩻတင်ႏ not ကျေးဇူးတင်). ")
        append("Canonical spelling examples: ${PAO_SPELLING_ANCHORS.joinToString(", ")}.")
    }

    fun buildTranscriptionPrompt(
        mode: VoiceAiLanguageMode,
        dialect: PaoDialect,
        includeBurmeseMeaning: Boolean,
        referenceText: String = "",
        autoPunctuation: Boolean = true,
    ): String {
        val cleanedRef = referenceText.trim()
        val refHint = if (cleanedRef.isNotEmpty()) {
            " Reference spelling hint (the speaker may be reading or referencing this text): \"$cleanedRef\". " +
                "Transcribe only what is actually spoken in the audio while matching accurate Pa'O/Unicode spelling."
        } else {
            ""
        }
        val punctHint = if (autoPunctuation) {
            " Use natural punctuation where appropriate."
        } else {
            " Keep punctuation minimal."
        }

        return when (mode) {
            VoiceAiLanguageMode.PAO -> buildString {
                append("Listen carefully to this standardized 16kHz mono Pa'O (ပအိုဝ်း / blk) audio recording. ")
                append(buildPaoOrthographyRules(dialect))
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" Output the exact Pa'O Unicode transcription first, then a line containing only '$MEANING_SEPARATOR', followed by a concise natural Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the exact Pa'O Unicode transcription with no extra commentary, quotes, or labels.")
                }
            }
            VoiceAiLanguageMode.MYANMAR -> buildString {
                append("Transcribe this standardized 16kHz mono Burmese (မြန်မာ) audio recording accurately into clean Myanmar Unicode.")
                append(punctHint)
                append(refHint)
                append(" Return ONLY the transcribed text with no quotes or labels.")
            }
            VoiceAiLanguageMode.SHAN -> buildString {
                append("Transcribe this standardized 16kHz mono Shan (လိၵ်ႈတႆး / shn) audio recording accurately into Shan Unicode script.")
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Shan transcription, add a line containing only '$MEANING_SEPARATOR' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Shan transcription with no quotes or labels.")
                }
            }
            VoiceAiLanguageMode.MON -> buildString {
                append("Transcribe this standardized 16kHz mono Mon (ဘာသာမန် / mnw) audio recording accurately into Mon Unicode script.")
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Mon transcription, add a line containing only '$MEANING_SEPARATOR' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Mon transcription with no quotes or labels.")
                }
            }
            VoiceAiLanguageMode.KAREN -> buildString {
                append("Transcribe this standardized 16kHz mono Sgaw Karen (ကညီ / ksw) audio recording accurately into Sgaw Karen Unicode script.")
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Sgaw Karen transcription, add a line containing only '$MEANING_SEPARATOR' followed by its Burmese Unicode translation.")
                } else {
                    append(" Return ONLY the Sgaw Karen transcription with no quotes or labels.")
                }
            }
            VoiceAiLanguageMode.RAKHINE -> buildString {
                append("Transcribe this standardized 16kHz mono Rakhine (ရခိုင် / rki) audio recording accurately into Myanmar Unicode preserving natural Rakhine wording.")
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" After the Rakhine transcription, add a line containing only '$MEANING_SEPARATOR' followed by its standard Burmese meaning if helpful.")
                } else {
                    append(" Return ONLY the transcription with no quotes or labels.")
                }
            }
            VoiceAiLanguageMode.ENGLISH -> buildString {
                append("Transcribe this standardized 16kHz mono English audio recording accurately with proper capitalization.")
                append(punctHint)
                append(refHint)
                append(" Return ONLY the transcribed text with no quotes or labels.")
            }
            VoiceAiLanguageMode.AUTO -> buildString {
                append("Detect whether the speaker is speaking Pa'O (ပအိုဝ်း / blk), Burmese (မြန်မာ), Shan, Mon, Sgaw Karen, Rakhine, or English. ")
                append("Transcribe accurately in the original spoken language using proper Unicode script. ")
                append("If the speech is Pa'O, follow this exact standard: ")
                append(buildPaoOrthographyRules(dialect))
                append(punctHint)
                append(refHint)
                if (includeBurmeseMeaning) {
                    append(" If the speech is not Burmese or English, add a line containing only '$MEANING_SEPARATOR' followed by its Burmese Unicode meaning.")
                } else {
                    append(" Return ONLY the transcription with no quotes or labels.")
                }
            }
        }
    }

    fun buildProofreadPrompt(
        normalizedInput: String,
        dialect: PaoDialect,
        uiInMyanmar: Boolean,
    ): String {
        val reasonLang = if (uiInMyanmar) "Burmese Unicode (မြန်မာ)" else "English"
        return buildString {
            append("Proofread and spell-check the following text. It may be in Pa'O (ပအိုဝ်း), Myanmar Unicode, English, or mixed. ")
            append("IMPORTANT: If the text is Pa'O, NEVER rewrite or 'correct' Pa'O words into Burmese! Preserve Pa'O vocabulary and tone marks using this standard: ")
            append(buildPaoOrthographyRules(dialect))
            append(" Fix spelling mistakes, incorrect Unicode stacking/vowel ordering, tone marks, and grammar while keeping the exact meaning and language. ")
            append("Write the 'summary' and each issue 'reason' in $reasonLang. ")
            append("Text to check:\n")
            append(normalizedInput)
        }
    }

    /**
     * Normalizes raw AI transcript text into clean canonical Unicode text without altering
     * authentic Pa'O / Myanmar script codepoints.
     */
    fun normalizeTranscript(raw: String): String {
        var text = raw.replace("\uFEFF", "").trim()
        text = CODE_FENCE_REGEX.replace(text, "").trim()
        text = LEADING_LABEL_REGEX.replace(text, "").trim()

        // Strip matching outer quotes only if they wrap the entire response.
        if (text.length >= 2) {
            val first = text.first()
            val last = text.last()
            val isWrapped = (first == '"' && last == '"') ||
                (first == '\'' && last == '\'') ||
                (first == '“' && last == '”')
            if (isWrapped) {
                text = text.substring(1, text.length - 1).trim()
            }
        }

        // Normalize spaces and remove accidental gaps before Myanmar/Pa'O combining marks.
        text = text.lines()
            .joinToString("\n") { line ->
                val collapsed = HORIZONTAL_WHITESPACE_REGEX.replace(line, " ").trim()
                SPACE_BEFORE_MARK_REGEX.replace(collapsed, "$1")
            }
            .trim()

        return text
    }

    /**
     * Splits raw AI output into main transcript and optional Burmese meaning using `---`.
     * When [isStreaming] is true, strips trailing partial separator markers cleanly so the
     * user only sees the clean transcript live.
     */
    fun splitTranscriptAndMeaning(
        raw: String,
        isStreaming: Boolean = false,
    ): ParsedVoiceOutput {
        val cleaned = raw.replace("\uFEFF", "").let { CODE_FENCE_REGEX.replace(it, "") }
        val match = SEPARATOR_LINE_REGEX.find(cleaned)
        if (match == null) {
            val main = if (isStreaming) {
                cleaned.replace(Regex("""\r?\n-{1,3}$"""), "")
            } else {
                cleaned
            }
            return ParsedVoiceOutput(
                transcript = normalizeTranscript(main),
                translation = null,
            )
        }

        val mainPart = cleaned.substring(0, match.range.first)
        val meaningPart = cleaned.substring(match.range.last + 1)
        val normalizedMeaning = normalizeTranscript(meaningPart).takeIf { it.isNotEmpty() }
        return ParsedVoiceOutput(
            transcript = normalizeTranscript(mainPart),
            translation = normalizedMeaning,
        )
    }

    /**
     * Formats Firebase AI / App Check errors consistently in Burmese or English.
     */
    fun formatVoiceAiError(rawMessage: String, appLanguage: AppLanguage): String {
        val isMy = appLanguage == AppLanguage.MY
        val msg = rawMessage.trim()
        return when {
            msg.contains("FirebaseApp is not initialized", ignoreCase = true) -> {
                if (isMy) {
                    "ဤ APK တွင် Firebase ဖိုင် (google-services.json) မပါဝင်သေးသောကြောင့် AI အသံရိုက် အသုံးမပြုနိုင်သေးပါ။"
                } else {
                    "Firebase config (google-services.json) is missing in this APK build."
                }
            }
            msg.contains("app check", ignoreCase = true) ||
                msg.contains("app attestation", ignoreCase = true) -> {
                if (isMy) {
                    "Firebase App Check token မမှန်ပါ။ နောက်ဆုံး APK ကို ပြန်သွင်းပြီး App ကို အပြည့်အဝ ပိတ်၍ ပြန်ဖွင့်ပါ (သို့မဟုတ် Firebase Console → App Check တွင် reCAPTCHA Enterprise key ကို စစ်ဆေးပါ)။"
                } else {
                    "Firebase App Check token is invalid. Reinstall the latest APK, restart the app, and verify the reCAPTCHA Enterprise key in Firebase Console > App Check."
                }
            }
            msg.isBlank() -> {
                if (isMy) "AI အသံပြောင်းရာတွင် အမှားအယွင်း ဖြစ်ပွားပါသည်။ ထပ်မံကြိုးစားပါ။"
                else "Failed to transcribe audio. Please try again."
            }
            else -> msg
        }
    }
}
