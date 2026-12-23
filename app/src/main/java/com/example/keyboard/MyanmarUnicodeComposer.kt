package com.example.keyboard

import com.example.data.TypingOrder

/**
 * Handles Myanmar Unicode typing order rules:
 * - Phonetic (အသံထွက်အတိုင်း): consonant -> medial -> vowel (e.g. က + ေ = ကေ)
 * - Typewriter (လက်နှိပ်စက်အတိုင်း): pre-vowel ေ typed before consonant,
 *   automatically reordered into logical Unicode order (ေ + က -> ကေ, ေ + ကြ -> ကြေ).
 */
class MyanmarUnicodeComposer {
    private var pendingPreVowelE = false
    private var pendingMedialRa = false

    fun reset() {
        pendingPreVowelE = false
        pendingMedialRa = false
    }

    /**
     * Returns text to emit right now (if empty, buffered internally).
     */
    fun processInput(input: String, typingOrder: TypingOrder): String {
        if (typingOrder == TypingOrder.PHONETIC) {
            pendingPreVowelE = false
            pendingMedialRa = false
            return input
        }

        // Typewriter mode visual-to-logical reordering for ေ (\u1031) and ြ (\u103C)
        if (input == "\u1031") { // ေ
            pendingPreVowelE = true
            return ""
        }
        if (input == "\u103C" && !pendingMedialRa) { // ြ
            pendingMedialRa = true
            return ""
        }

        val ch = input.firstOrNull()
        val isConsonant = ch != null && ch in '\u1000'..'\u1021'
        if (isConsonant) {
            val sb = StringBuilder()
            sb.append(input)
            if (pendingMedialRa) {
                sb.append('\u103C')
                pendingMedialRa = false
            }
            if (pendingPreVowelE) {
                sb.append('\u1031')
                pendingPreVowelE = false
            }
            return sb.toString()
        }

        // Flush any buffered marks before non-consonant input
        val flushed = StringBuilder()
        if (pendingMedialRa) {
            flushed.append('\u103C')
            pendingMedialRa = false
        }
        if (pendingPreVowelE) {
            flushed.append('\u1031')
            pendingPreVowelE = false
        }
        flushed.append(input)
        return flushed.toString()
    }

    fun consumeBackspaceIfPending(): Boolean {
        return when {
            pendingMedialRa -> {
                pendingMedialRa = false
                true
            }
            pendingPreVowelE -> {
                pendingPreVowelE = false
                true
            }
            else -> false
        }
    }

    fun pendingDisplay(): String = buildString {
        if (pendingPreVowelE) append('\u1031')
        if (pendingMedialRa) append('\u103C')
    }
}
