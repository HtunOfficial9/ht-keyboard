package com.example.keyboard

/**
 * Pure-Kotlin bidirectional Myanmar Unicode <-> Zawgyi-One conversion utility
 * for seamless switching inside HT Keyboard.
 */
object MyanmarEncodingConverter {

    private val uniToZgRules = listOf(
        // Normalize vowel order: consonant + e-vowel -> e-vowel + consonant in Zawgyi
        Regex("([\u1000-\u1021])(\u1031)") to "$2$1",
        Regex("([\u1000-\u1021])(\u103B)(\u1031)") to "$3\u103A$1",
        Regex("([\u1000-\u1021])(\u103C)(\u1031)") to "$3\u103B$1",
        // Medials Unicode -> Zawgyi visual codepoints
        Regex("\u103A") to "\u1039", // asat
        Regex("\u103B") to "\u103A", // ya-yit
        Regex("\u103C") to "\u103B", // ra-yit
        Regex("\u103D") to "\u103C", // wa-swe
        Regex("\u103E") to "\u103D", // ha-hto
        // Common stacked glyphs & punctuation forms
        Regex("\u102B\u1039") to "\u105A",
        Regex("\u102C\u1039") to "\u102C\u1039",
        Regex("\u1004\u1039\u1039") to "\u1064", // kinzi
        Regex("\u102D\u102F") to "\u102D\u102F",
        Regex("\u102F\u102D") to "\u102D\u102F",
        Regex("\u1036\u102F") to "\u102F\u1036",
    )

    private val zgToUniRules = listOf(
        // Kinzi & stacked fixes
        Regex("\u1064") to "\u1004\u103A\u1039",
        Regex("\u105A") to "\u102B\u103A",
        // Zawgyi visual medials -> Unicode logical medials (ordered safely with placeholders)
        Regex("\u1039") to "\uE001", // temporary asat marker
        Regex("\u103A") to "\u103B", // ya-yit
        Regex("\u103B") to "\u103C", // ra-yit
        Regex("\u103C") to "\u103D", // wa-swe
        Regex("\u103D") to "\u103E", // ha-hto
        Regex("\uE001") to "\u103A", // restore Unicode asat
        // Reorder visual pre-vowel ေ to logical post-consonant position
        Regex("(\u1031)([\u1000-\u1021])([\u103B-\u103E]*)") to "$2$3$1",
        Regex("(\u102D\u1036)") to "\u1036\u102D",
    )

    fun unicodeToZawgyi(input: String): String {
        if (input.isEmpty()) return input
        var out = input
        // Handle kinzi first
        out = out.replace("\u1004\u103A\u1039", "\u1064")
        // Reorder consonant + optional medials + ေ -> ေ + consonant + medials
        out = Regex("([\u1000-\u1021])([\u103B-\u103E]*)(\u1031)").replace(out) { m ->
            "${m.groupValues[3]}${m.groupValues[1]}${m.groupValues[2]}"
        }
        // Remap medials/asat with placeholders to avoid collisions
        out = out
            .replace("\u103A", "\uE010") // asat -> \u1039
            .replace("\u103B", "\uE011") // ya-yit -> \u103A
            .replace("\u103C", "\uE012") // ra-yit -> \u103B
            .replace("\u103D", "\uE013") // wa-swe -> \u103C
            .replace("\u103E", "\uE014") // ha-hto -> \u103D
            .replace("\uE010", "\u1039")
            .replace("\uE011", "\u103A")
            .replace("\uE012", "\u103B")
            .replace("\uE013", "\u103C")
            .replace("\uE014", "\u103D")
        return out
    }

    fun zawgyiToUnicode(input: String): String {
        if (input.isEmpty()) return input
        var out = input
        for ((pattern, replacement) in zgToUniRules) {
            out = pattern.replace(out, replacement)
        }
        return out
    }

    fun looksLikeZawgyi(text: String): Boolean {
        if (text.isEmpty()) return false
        val hasZgMarkers = text.any { it in '\u105A'..'\u1097' || it == '\u1064' }
        val hasVisualE = Regex("\u1031[\u1000-\u1021]").containsMatchIn(text)
        return hasZgMarkers || hasVisualE
    }
}
