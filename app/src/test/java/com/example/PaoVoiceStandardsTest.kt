package com.example

import com.example.ai.PaoVoiceStandards
import com.example.ai.VoiceAiLanguageMode
import com.example.data.AppLanguage
import com.example.data.PaoDialect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaoVoiceStandardsTest {

    @Test
    fun `pao prompt includes both tone marks and dialect rules`() {
        val northPrompt = PaoVoiceStandards.buildTranscriptionPrompt(
            mode = VoiceAiLanguageMode.PAO,
            dialect = PaoDialect.HKAM_KAUNG,
            includeBurmeseMeaning = true,
            autoPunctuation = true,
        )
        assertTrue(northPrompt.contains("ခမ်းကောင်"))
        assertTrue(northPrompt.contains("U+AA7B"))
        assertTrue(northPrompt.contains("U+108F"))
        assertTrue(northPrompt.contains("ကျေꩻဇူꩻတင်ႏ"))
        assertTrue(northPrompt.contains(PaoVoiceStandards.MEANING_SEPARATOR))

        val southPrompt = PaoVoiceStandards.buildTranscriptionPrompt(
            mode = VoiceAiLanguageMode.PAO,
            dialect = PaoDialect.HKAM_DOM,
            includeBurmeseMeaning = false,
            autoPunctuation = false,
        )
        assertTrue(southPrompt.contains("ခမ်းဒေါမ်"))
        assertTrue(southPrompt.contains("U+AA7B"))
        assertTrue(southPrompt.contains("U+108F"))
        assertTrue(southPrompt.contains("ONLY the exact Pa'O Unicode transcription"))
    }

    @Test
    fun `auto and proofread prompts share pao orthography rules`() {
        val autoPrompt = PaoVoiceStandards.buildTranscriptionPrompt(
            mode = VoiceAiLanguageMode.AUTO,
            dialect = PaoDialect.HKAM_DOM,
            includeBurmeseMeaning = false,
        )
        assertTrue(autoPrompt.contains("ခမ်းဒေါမ်"))
        assertTrue(autoPrompt.contains("U+AA7B"))

        val proofreadPrompt = PaoVoiceStandards.buildProofreadPrompt(
            normalizedInput = "ကျေꩻဇူꩻတင်ႏ",
            dialect = PaoDialect.HKAM_KAUNG,
            uiInMyanmar = true,
        )
        assertTrue(proofreadPrompt.contains("NEVER rewrite or 'correct' Pa'O words into Burmese"))
        assertTrue(proofreadPrompt.contains("ခမ်းကောင်"))
    }

    @Test
    fun `normalizeTranscript cleans noise while preserving pao marks`() {
        val raw = "\uFEFF```text\nPa'O: \"ကျေ ꩻဇူ ꩻတင် ႏ ၊\"\n```"
        assertEquals("ကျေꩻဇူꩻတင်ႏ၊", PaoVoiceStandards.normalizeTranscript(raw))
    }

    @Test
    fun `splitTranscriptAndMeaning handles streaming and final output`() {
        val streamingPartial = PaoVoiceStandards.splitTranscriptAndMeaning(
            raw = "မင်္ဂလာႏ\n---",
            isStreaming = true,
        )
        assertEquals("မင်္ဂလာႏ", streamingPartial.transcript)
        assertNull(streamingPartial.translation)

        val finalOutput = PaoVoiceStandards.splitTranscriptAndMeaning(
            raw = "ကျေꩻဇူꩻတင်ႏ\n---\nကျေးဇူးတင်ပါတယ်",
            isStreaming = false,
        )
        assertEquals("ကျေꩻဇူꩻတင်ႏ", finalOutput.transcript)
        assertEquals("ကျေးဇူးတင်ပါတယ်", finalOutput.translation)
    }

    @Test
    fun `formatVoiceAiError returns localized guidance for app check`() {
        val myMsg = PaoVoiceStandards.formatVoiceAiError(
            rawMessage = "Firebase App Check token is invalid.",
            appLanguage = AppLanguage.MY,
        )
        assertTrue(myMsg.contains("App Check"))
        assertTrue(myMsg.contains("reCAPTCHA"))
    }
}
