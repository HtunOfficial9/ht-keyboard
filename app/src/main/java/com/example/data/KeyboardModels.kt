package com.example.data

import androidx.compose.ui.graphics.Color

enum class AppLanguage(val code: String, val nativeLabel: String, val subLabel: String) {
    MY("my", "မြန်မာ", "Burmese"),
    EN("en", "English", "အင်္ဂလိပ်");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: MY
    }
}

enum class MyanmarLayout(val id: String, val label: String, val labelMy: String, val description: String, val descriptionMy: String) {
    STANDARD(
        "standard",
        "Standard",
        "စံ",
        "Phone-optimized layout for thumb typing",
        "ဖုန်းအတွက် အထူးပြုလုပ်ထားသော လက်ကွက်"
    ),
    CLASSIC(
        "classic",
        "Classic",
        "ဂန္ထဝင်",
        "Traditional Myanmar3 desktop-style keys",
        "သမားရိုးကျ Myanmar3 ပုံစံ လက်ကွက်"
    ),
    KINZI(
        "kinzi",
        "Kinzi",
        "ကင်းစီး",
        "Quick-access Kinzi and medials on main layer",
        "ကင်းစီးနှင့် ဗျည်းတွဲများ လွယ်ကူစွာ ရိုက်နိုင်သည်"
    ),
    GBOARD(
        "gboard",
        "Gboard",
        "Gboard",
        "Familiar Google Myanmar Unicode layout",
        "Gboard မြန်မာယူနီကုဒ် ပုံစံ လက်ကွက်"
    ),
    IOS(
        "ios",
        "iOS",
        "iOS",
        "Rounded Apple-style Burmese key ordering",
        "iOS စနစ်သုံး မြန်မာလက်ကွက် အစီအစဉ်"
    );

    companion object {
        fun fromId(id: String): MyanmarLayout = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class TypingOrder(val id: String, val labelEn: String, val labelMy: String) {
    PHONETIC("phonetic", "Phonetic order", "အသံထွက်အတိုင်း"),
    TYPEWRITER("typewriter", "Typewriter order", "လက်နှိပ်စက်အတိုင်း");

    companion object {
        fun fromId(id: String): TypingOrder = entries.firstOrNull { it.id == id } ?: PHONETIC
    }
}

enum class ToolbarTool(val id: String, val labelEn: String, val labelMy: String) {
    CALCULATOR("calculator", "Calculator", "ဂဏန်းတွက်စက်"),
    SHORTCUTS("shortcuts", "Shortcuts", "အမြန် စာများ"),
    VOICE("voice", "Voice", "အသံဖြင့် စာရိုက်ခြင်း"),
    CLIPBOARD("clipboard", "Clipboard", "ကလပ်ဘုတ်"),
    THEME("theme", "Theme", "အပြင်အဆင်များ"),
    EMOJI("emoji", "Emoji", "အီမိုဂျီ"),
    TRANSLATE("translate", "Translate", "ဘာသာပြန်"),
    CONVERTER("converter", "Zawgyi/Unicode", "ဇော်ဂျီ ⇄ ယူနီကုဒ်"),
    ONE_HANDED("one_handed", "One-Handed", "လက်တစ်ဖက်သုံး"),
    FLOATING("floating", "Floating", "ကီးဘုတ်အလွတ်");

    companion object {
        fun fromId(id: String): ToolbarTool? = entries.firstOrNull { it.id == id }
    }
}

enum class ThemeCategory(val id: String, val titleEn: String, val titleMy: String) {
    FREE("free", "Free", "အခမဲ့"),
    FEATURED("featured", "Featured", "အထူးရွေးချယ်"),
    NATURE("nature", "Calm & Green", "သဘာဝ အစိမ်း"),
    YOEYAR("yoeyar", "Yoeyar", "ရိုးရာ"),
    NIGHT("night", "Night Lantern", "ညမီးအိမ်"),
    CLASSIC("classic", "Classic Shades", "ဂန္ထဝင်အရောင်");
}

data class KeyboardThemePreset(
    val id: String,
    val nameEn: String,
    val nameMy: String,
    val category: ThemeCategory,
    val bgTop: Long,
    val bgBottom: Long,
    val keyBg: Long,
    val specialKeyBg: Long,
    val accentKeyBg: Long,
    val keyText: Long,
    val specialKeyText: Long,
    val accentKeyText: Long,
    val hintText: Long,
    val keyBorder: Long = 0x00000000,
    val keyCornerDp: Float = 8f,
    val isColorOnly: Boolean = false,
    val hasDecorativePattern: Boolean = false,
) {
    val bgTopColor: Color get() = Color(bgTop)
    val bgBottomColor: Color get() = Color(bgBottom)
    val keyBgColor: Color get() = Color(keyBg)
    val specialKeyBgColor: Color get() = Color(specialKeyBg)
    val accentKeyBgColor: Color get() = Color(accentKeyBg)
    val keyTextColor: Color get() = Color(keyText)
    val specialKeyTextColor: Color get() = Color(specialKeyText)
    val accentKeyTextColor: Color get() = Color(accentKeyText)
    val hintTextColor: Color get() = Color(hintText)
    val keyBorderColor: Color get() = Color(keyBorder)
}

enum class MyanmarEncoding(val id: String, val labelEn: String, val labelMy: String, val shortLabel: String) {
    UNICODE("unicode", "Unicode", "ယူနီကုဒ်", "Uni"),
    ZAWGYI("zawgyi", "Zawgyi", "ဇော်ဂျီ", "ZG");

    companion object {
        fun fromId(id: String): MyanmarEncoding = entries.firstOrNull { it.id == id } ?: UNICODE
    }
}

enum class InputScriptMode(val id: String, val shortLabelEn: String, val shortLabelMy: String) {
    PAO("pao", "Pa'O", "ပအိုဝ်း"),
    MYANMAR_UNICODE("my_uni", "MM·Uni", "မြန်မာ·Uni"),
    MYANMAR_ZAWGYI("my_zg", "MM·ZG", "မြန်မာ·ZG"),
    ENGLISH("en", "EN", "EN");

    companion object {
        fun fromId(id: String): InputScriptMode = entries.firstOrNull { it.id == id } ?: MYANMAR_UNICODE
    }
}

enum class PaoDialect(val id: String, val labelMy: String, val labelEn: String, val promptHint: String) {
    HKAM_KAUNG(
        "hkam_kaung",
        "ခမ်းကောင် (တောင်ကြီး)",
        "Hkam Kaung (North)",
        "Hkam Kaung / Taunggyi Northern Pa'O (ခမ်းကောင်လိတ်မူ) standard orthography"
    ),
    HKAM_DOM(
        "hkam_dom",
        "ခမ်းဒေါမ် (သထုံ)",
        "Hkam Dom (South)",
        "Hkam Dom / Thaton Southern Pa'O (ခမ်းဒေါမ်လိတ်မူ) natural orthography"
    );

    companion object {
        fun fromId(id: String): PaoDialect = entries.firstOrNull { it.id == id } ?: HKAM_KAUNG
    }
}

data class KeyboardSettings(
    val onboardingCompleted: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.MY,
    val appThemeMode: String = "dark", // dark, light, system
    val myanmarLayout: MyanmarLayout = MyanmarLayout.STANDARD,
    val myanmarEncoding: MyanmarEncoding = MyanmarEncoding.UNICODE,
    val paoDialect: PaoDialect = PaoDialect.HKAM_KAUNG,
    val typingOrder: TypingOrder = TypingOrder.PHONETIC,
    val selectedThemeId: String = "ht_green",
    val customBgUri: String = "",
    val customAccentHex: Long = 0xFF24B232,
    val customBgOpacity: Float = 0.72f,
    val customKeyBorder: Boolean = true,
    val customKeyRadius: Float = 8f,
    val useCustomTheme: Boolean = false,
    val enableEnglish: Boolean = true,
    val enableMyanmar: Boolean = true,
    val enablePao: Boolean = true,
    val showNumberRow: Boolean = true,
    val showKeyPopup: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticStrength: Float = 0.6f,
    val soundEnabled: Boolean = false,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val voiceAutoPunctuation: Boolean = true,
    val keyboardHeightScale: Float = 1.0f, // 0.85f .. 1.25f
    val keyFontScale: Float = 1.0f, // 0.85f .. 1.20f
    val activeToolbarTools: List<String> = listOf("calculator", "shortcuts", "voice", "clipboard", "emoji"),
)
