package com.example.keyboard

import com.example.data.MyanmarLayout

data class KeySpec(
    val label: String,
    val output: String = label,
    val hint: String? = null,
    val weight: Float = 1f,
    val type: KeyType = KeyType.CHAR,
)

enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SYMBOLS,
    ALPHA,
    GLOBE,
    SPACE,
    ENTER,
}

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
}

object KeyboardLayouts {

    val numberRowEn: List<KeySpec> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
        KeySpec(label = it)
    }

    val numberRowMy: List<KeySpec> = listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀").map {
        KeySpec(label = it)
    }

    fun englishRows(shifted: Boolean): List<List<KeySpec>> {
        val topHints = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        val r1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").mapIndexed { idx, c ->
            val ch = if (shifted) c.uppercase() else c
            KeySpec(label = ch, hint = topHints[idx])
        }
        val r2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { c ->
            val ch = if (shifted) c.uppercase() else c
            KeySpec(label = ch)
        }
        val r3 = buildList {
            add(KeySpec(label = "⇧", weight = 1.45f, type = KeyType.SHIFT))
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { c ->
                val ch = if (shifted) c.uppercase() else c
                add(KeySpec(label = ch))
            }
            add(KeySpec(label = "⌫", weight = 1.45f, type = KeyType.BACKSPACE))
        }
        val r4 = listOf(
            KeySpec(label = "123", weight = 1.4f, type = KeyType.SYMBOLS),
            KeySpec(label = "🌐", weight = 1.0f, type = KeyType.GLOBE),
            KeySpec(label = ",", weight = 0.9f),
            KeySpec(label = "space", output = " ", weight = 3.8f, type = KeyType.SPACE),
            KeySpec(label = ".", weight = 0.9f),
            KeySpec(label = "↵", output = "\n", weight = 1.5f, type = KeyType.ENTER),
        )
        return listOf(r1, r2, r3, r4)
    }

    fun myanmarRows(layout: MyanmarLayout, shifted: Boolean): List<List<KeySpec>> {
        return when (layout) {
            MyanmarLayout.STANDARD -> standardMyanmar(shifted)
            MyanmarLayout.CLASSIC -> classicMyanmar(shifted)
            MyanmarLayout.KINZI -> kinziMyanmar(shifted)
            MyanmarLayout.GBOARD -> gboardMyanmar(shifted)
            MyanmarLayout.IOS -> iosMyanmar(shifted)
        }
    }

    private fun standardMyanmar(shifted: Boolean): List<List<KeySpec>> {
        return if (!shifted) {
            listOf(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ").map { KeySpec(it) },
                listOf(
                    KeySpec("ေ", "ေ"),
                    KeySpec("ျ", "ျ"),
                    KeySpec("ိ", "ိ"),
                    KeySpec("်", "်"),
                    KeySpec("ါ", "ါ"),
                    KeySpec("့", "့"),
                    KeySpec("ြ", "ြ"),
                    KeySpec("ု", "ု"),
                    KeySpec("ူ", "ူ"),
                    KeySpec("း", "း"),
                    KeySpec("ဒ", "ဒ"),
                ),
                buildList {
                    add(KeySpec("⇧", weight = 1.35f, type = KeyType.SHIFT))
                    listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "ယ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.35f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.35f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("ဝ", weight = 0.95f),
                    KeySpec("space", " ", weight = 3.6f, type = KeyType.SPACE),
                    KeySpec("ရ", weight = 0.95f),
                    KeySpec("↵", "\n", weight = 1.45f, type = KeyType.ENTER),
                ),
            )
        } else {
            listOf(
                listOf("ဈ", "ဌ", "ဏ", "ဗ", "ဦ", "ၖ", "ဓ", "ဃ", "၍", "၌", "၏").map { KeySpec(it) },
                listOf("ဧ", "ဲ", "ီ", "ံ", "ှ", "ွ", "္", "ဩ", "ဪ", "၊", "။").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.35f, type = KeyType.SHIFT))
                    listOf("ဋ", "ဍ", "ဎ", "ဇ", "ဉ", "ဠ", "ဿ", "ဥ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.35f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.35f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("ဤ", weight = 0.95f),
                    KeySpec("space", " ", weight = 3.6f, type = KeyType.SPACE),
                    KeySpec("ၜ", "င်္", weight = 0.95f).copy(label = "င်္"),
                    KeySpec("↵", "\n", weight = 1.45f, type = KeyType.ENTER),
                ),
            )
        }
    }

    private fun classicMyanmar(shifted: Boolean): List<List<KeySpec>> {
        if (!shifted) {
            return listOf(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ").map { KeySpec(it) },
                listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.3f, type = KeyType.SHIFT))
                    listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "ယ", "ဟ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.3f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.3f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("ဝ", weight = 0.95f),
                    KeySpec("ဒ", weight = 0.95f),
                    KeySpec("space", " ", weight = 2.9f, type = KeyType.SPACE),
                    KeySpec("ရ", weight = 0.95f),
                    KeySpec("↵", "\n", weight = 1.4f, type = KeyType.ENTER),
                ),
            )
        }
        return standardMyanmar(true)
    }

    private fun kinziMyanmar(shifted: Boolean): List<List<KeySpec>> {
        if (!shifted) {
            return listOf(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "င်္").map { KeySpec(it) },
                listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း", "ှ").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.35f, type = KeyType.SHIFT))
                    listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ွ", "ယ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.35f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.35f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("ဝ", weight = 0.95f),
                    KeySpec("space", " ", weight = 3.6f, type = KeyType.SPACE),
                    KeySpec("ဟ", weight = 0.95f),
                    KeySpec("↵", "\n", weight = 1.45f, type = KeyType.ENTER),
                ),
            )
        }
        return standardMyanmar(true)
    }

    private fun gboardMyanmar(shifted: Boolean): List<List<KeySpec>> {
        if (!shifted) {
            return listOf(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ").map { KeySpec(it) },
                listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.3f, type = KeyType.SHIFT))
                    listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "ဟ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.3f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.3f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("ဒ", weight = 0.9f),
                    KeySpec("ဝ", weight = 0.9f),
                    KeySpec("space", " ", weight = 2.8f, type = KeyType.SPACE),
                    KeySpec("ယ", weight = 0.9f),
                    KeySpec("ရ", weight = 0.9f),
                    KeySpec("↵", "\n", weight = 1.4f, type = KeyType.ENTER),
                ),
            )
        }
        return standardMyanmar(true)
    }

    private fun iosMyanmar(shifted: Boolean): List<List<KeySpec>> {
        if (!shifted) {
            return listOf(
                listOf("က", "ခ", "ဂ", "ဃ", "င", "စ", "ဆ", "ဇ", "ည", "တ").map { KeySpec(it) },
                listOf("ထ", "ဒ", "န", "ပ", "ဖ", "ဗ", "ဘ", "မ", "ယ", "ရ").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.35f, type = KeyType.SHIFT))
                    listOf("လ", "ဝ", "သ", "ဟ", "အ", "ေ", "ာ", "ိ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.35f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.35f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
                    KeySpec("်", weight = 0.95f),
                    KeySpec("space", " ", weight = 3.5f, type = KeyType.SPACE),
                    KeySpec("း", weight = 0.95f),
                    KeySpec("↵", "\n", weight = 1.45f, type = KeyType.ENTER),
                ),
            )
        }
        return standardMyanmar(true)
    }

    fun symbolsRows(isMyanmar: Boolean, secondary: Boolean): List<List<KeySpec>> {
        val nums = if (isMyanmar) {
            listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        }
        val r1 = if (!secondary) {
            nums.map { KeySpec(it) }
        } else {
            listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "Δ").map { KeySpec(it) }
        }
        val r2 = if (!secondary) {
            listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) }
        } else {
            listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) }
        }
        val r3 = buildList {
            add(KeySpec(if (secondary) "123" else "=\\<", weight = 1.4f, type = KeyType.SYMBOLS))
            val chars = if (!secondary) {
                listOf("*", "\"", "'", ":", ";", "!", "?")
            } else {
                listOf("%", "©", "®", "™", "✓", "[", "]")
            }
            chars.forEach { add(KeySpec(it)) }
            add(KeySpec("⌫", weight = 1.4f, type = KeyType.BACKSPACE))
        }
        val r4 = listOf(
            KeySpec(if (isMyanmar) "ကခ" else "ABC", weight = 1.4f, type = KeyType.ALPHA),
            KeySpec("🌐", weight = 1.0f, type = KeyType.GLOBE),
            KeySpec(if (isMyanmar) "၊" else ",", weight = 0.9f),
            KeySpec("space", " ", weight = 3.8f, type = KeyType.SPACE),
            KeySpec(if (isMyanmar) "။" else ".", weight = 0.9f),
            KeySpec("↵", "\n", weight = 1.5f, type = KeyType.ENTER),
        )
        return listOf(r1, r2, r3, r4)
    }

    val paoQuickPhrases: List<String> = listOf(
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
    )

    /**
     * Authentic Pa'O (ပအိုဝ်း / blk) Unicode layout featuring official Pa'O tone marks
     * right on the main layer:
     * - ꩻ (\uAA7B MYANMAR SIGN PAO KAREN TONE)
     * - ႏ (\u108F MYANMAR SIGN RUMAI PALAUNG / PAO TONE)
     * - ့ (\u1037), း (\u1038), ံ (\u1036), ် (\u103A), ဉ (\u1009)
     */
    fun paoRows(shifted: Boolean): List<List<KeySpec>> {
        return if (!shifted) {
            listOf(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ").map { KeySpec(it) },
                listOf(
                    KeySpec("ေ"),
                    KeySpec("ျ"),
                    KeySpec("ိ"),
                    KeySpec("်"),
                    KeySpec("ါ"),
                    KeySpec("ꩻ", "\uAA7B"), // Official Pa'O tone mark
                    KeySpec("ႏ", "\u108F"), // Pa'O Hkam Kaung tone mark
                    KeySpec("ု"),
                    KeySpec("ူ"),
                    KeySpec("း"),
                    KeySpec("့"),
                ),
                buildList {
                    add(KeySpec("⇧", weight = 1.3f, type = KeyType.SHIFT))
                    listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ြ", "ွ", "ယ").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.3f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.3f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 0.95f, type = KeyType.GLOBE),
                    KeySpec("ဝ", weight = 0.9f),
                    KeySpec("space", " ", weight = 3.2f, type = KeyType.SPACE),
                    KeySpec("ဉ", weight = 0.9f),
                    KeySpec("ရ", weight = 0.9f),
                    KeySpec("↵", "\n", weight = 1.4f, type = KeyType.ENTER),
                ),
            )
        } else {
            listOf(
                listOf("ဈ", "ဌ", "ဏ", "ဗ", "ဂ", "ဃ", "ဓ", "ဒ", "ဇ", "ဋ", "ဍ").map { KeySpec(it) },
                listOf("ဲ", "ီ", "ံ", "ှ", "ာ", "္", "၊", "။", "ဩ", "ဪ", "ဧ").map { KeySpec(it) },
                buildList {
                    add(KeySpec("⇧", weight = 1.3f, type = KeyType.SHIFT))
                    listOf("ဎ", "ဠ", "ဿ", "ဥ", "ဦ", "ဤ", "၍", "၌", "၏").forEach { add(KeySpec(it)) }
                    add(KeySpec("⌫", weight = 1.3f, type = KeyType.BACKSPACE))
                },
                listOf(
                    KeySpec("၁၂၃", weight = 1.3f, type = KeyType.SYMBOLS),
                    KeySpec("🌐", weight = 0.95f, type = KeyType.GLOBE),
                    KeySpec("်\u200B", "ဉ်").copy(label = "ဉ်"),
                    KeySpec("space", " ", weight = 3.2f, type = KeyType.SPACE),
                    KeySpec("ဝ်", "ဝ်"),
                    KeySpec("င်္", "င်္"),
                    KeySpec("↵", "\n", weight = 1.4f, type = KeyType.ENTER),
                ),
            )
        }
    }
}
