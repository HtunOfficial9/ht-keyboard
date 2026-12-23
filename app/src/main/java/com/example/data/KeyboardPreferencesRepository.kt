package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.htKeyboardDataStore by preferencesDataStore(name = "ht_keyboard_prefs")

class KeyboardPreferencesRepository private constructor(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val MYANMAR_LAYOUT = stringPreferencesKey("myanmar_layout")
        val MYANMAR_ENCODING = stringPreferencesKey("myanmar_encoding")
        val PAO_DIALECT = stringPreferencesKey("pao_dialect")
        val TYPING_ORDER = stringPreferencesKey("typing_order")
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val CUSTOM_BG_URI = stringPreferencesKey("custom_bg_uri")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val CUSTOM_BG_OPACITY = floatPreferencesKey("custom_bg_opacity")
        val CUSTOM_KEY_BORDER = booleanPreferencesKey("custom_key_border")
        val CUSTOM_KEY_RADIUS = floatPreferencesKey("custom_key_radius")
        val USE_CUSTOM_THEME = booleanPreferencesKey("use_custom_theme")
        val ENABLE_ENGLISH = booleanPreferencesKey("enable_english")
        val ENABLE_MYANMAR = booleanPreferencesKey("enable_myanmar")
        val ENABLE_PAO = booleanPreferencesKey("enable_pao")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val SHOW_KEY_POPUP = booleanPreferencesKey("show_key_popup")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH = floatPreferencesKey("haptic_strength")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AUTO_CAPITALIZE = booleanPreferencesKey("auto_capitalize")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val VOICE_AUTO_PUNCTUATION = booleanPreferencesKey("voice_auto_punctuation")
        val KEYBOARD_HEIGHT_SCALE = floatPreferencesKey("keyboard_height_scale")
        val KEY_FONT_SCALE = floatPreferencesKey("key_font_scale")
        val TOOLBAR_TOOLS = stringPreferencesKey("toolbar_tools")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.htKeyboardDataStore.data.map { prefs ->
        val toolsRaw = prefs[Keys.TOOLBAR_TOOLS]
        val tools = if (toolsRaw.isNullOrBlank()) {
            listOf("calculator", "shortcuts", "voice", "clipboard", "emoji")
        } else {
            toolsRaw.split(",").filter { it.isNotBlank() }
        }

        KeyboardSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE] ?: AppLanguage.MY.code),
            appThemeMode = prefs[Keys.APP_THEME_MODE] ?: "dark",
            myanmarLayout = MyanmarLayout.fromId(prefs[Keys.MYANMAR_LAYOUT] ?: MyanmarLayout.STANDARD.id),
            myanmarEncoding = MyanmarEncoding.fromId(prefs[Keys.MYANMAR_ENCODING] ?: MyanmarEncoding.UNICODE.id),
            paoDialect = PaoDialect.fromId(prefs[Keys.PAO_DIALECT] ?: PaoDialect.HKAM_KAUNG.id),
            typingOrder = TypingOrder.fromId(prefs[Keys.TYPING_ORDER] ?: TypingOrder.PHONETIC.id),
            selectedThemeId = prefs[Keys.SELECTED_THEME_ID] ?: "ht_green",
            customBgUri = prefs[Keys.CUSTOM_BG_URI] ?: "",
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: 0xFF24B232L,
            customBgOpacity = prefs[Keys.CUSTOM_BG_OPACITY] ?: 0.72f,
            customKeyBorder = prefs[Keys.CUSTOM_KEY_BORDER] ?: true,
            customKeyRadius = prefs[Keys.CUSTOM_KEY_RADIUS] ?: 8f,
            useCustomTheme = prefs[Keys.USE_CUSTOM_THEME] ?: false,
            enableEnglish = prefs[Keys.ENABLE_ENGLISH] ?: true,
            enableMyanmar = prefs[Keys.ENABLE_MYANMAR] ?: true,
            enablePao = prefs[Keys.ENABLE_PAO] ?: true,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            showKeyPopup = prefs[Keys.SHOW_KEY_POPUP] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrength = prefs[Keys.HAPTIC_STRENGTH] ?: 0.6f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            autoCapitalize = prefs[Keys.AUTO_CAPITALIZE] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            voiceAutoPunctuation = prefs[Keys.VOICE_AUTO_PUNCTUATION] ?: true,
            keyboardHeightScale = prefs[Keys.KEYBOARD_HEIGHT_SCALE] ?: 1.0f,
            keyFontScale = prefs[Keys.KEY_FONT_SCALE] ?: 1.0f,
            activeToolbarTools = tools,
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = done }
    }

    suspend fun setAppLanguage(lang: AppLanguage) {
        context.htKeyboardDataStore.edit { it[Keys.APP_LANGUAGE] = lang.code }
    }

    suspend fun setAppThemeMode(mode: String) {
        context.htKeyboardDataStore.edit { it[Keys.APP_THEME_MODE] = mode }
    }

    suspend fun setMyanmarLayout(layout: MyanmarLayout) {
        context.htKeyboardDataStore.edit { it[Keys.MYANMAR_LAYOUT] = layout.id }
    }

    suspend fun setMyanmarEncoding(encoding: MyanmarEncoding) {
        context.htKeyboardDataStore.edit { it[Keys.MYANMAR_ENCODING] = encoding.id }
    }

    suspend fun setPaoDialect(dialect: PaoDialect) {
        context.htKeyboardDataStore.edit { it[Keys.PAO_DIALECT] = dialect.id }
    }

    suspend fun setTypingOrder(order: TypingOrder) {
        context.htKeyboardDataStore.edit { it[Keys.TYPING_ORDER] = order.id }
    }

    suspend fun selectTheme(themeId: String) {
        context.htKeyboardDataStore.edit {
            it[Keys.SELECTED_THEME_ID] = themeId
            it[Keys.USE_CUSTOM_THEME] = false
        }
    }

    suspend fun saveCustomTheme(
        bgUri: String,
        accentHex: Long,
        bgOpacity: Float,
        keyBorder: Boolean,
        keyRadius: Float,
    ) {
        context.htKeyboardDataStore.edit {
            it[Keys.CUSTOM_BG_URI] = bgUri
            it[Keys.CUSTOM_ACCENT_HEX] = accentHex
            it[Keys.CUSTOM_BG_OPACITY] = bgOpacity
            it[Keys.CUSTOM_KEY_BORDER] = keyBorder
            it[Keys.CUSTOM_KEY_RADIUS] = keyRadius
            it[Keys.USE_CUSTOM_THEME] = true
        }
    }

    suspend fun setEnableEnglish(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.ENABLE_ENGLISH] = enabled }
    }

    suspend fun setEnableMyanmar(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.ENABLE_MYANMAR] = enabled }
    }

    suspend fun setEnablePao(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.ENABLE_PAO] = enabled }
    }

    suspend fun setShowNumberRow(show: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = show }
    }

    suspend fun setShowKeyPopup(show: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.SHOW_KEY_POPUP] = show }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setHapticStrength(strength: Float) {
        context.htKeyboardDataStore.edit { it[Keys.HAPTIC_STRENGTH] = strength.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setAutoCapitalize(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.AUTO_CAPITALIZE] = enabled }
    }

    suspend fun setDoubleSpacePeriod(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.DOUBLE_SPACE_PERIOD] = enabled }
    }

    suspend fun setVoiceAutoPunctuation(enabled: Boolean) {
        context.htKeyboardDataStore.edit { it[Keys.VOICE_AUTO_PUNCTUATION] = enabled }
    }

    suspend fun setKeyboardHeightScale(scale: Float) {
        context.htKeyboardDataStore.edit { it[Keys.KEYBOARD_HEIGHT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setKeyFontScale(scale: Float) {
        context.htKeyboardDataStore.edit { it[Keys.KEY_FONT_SCALE] = scale.coerceIn(0.85f, 1.2f) }
    }

    suspend fun setToolbarTools(tools: List<String>) {
        context.htKeyboardDataStore.edit { it[Keys.TOOLBAR_TOOLS] = tools.joinToString(",") }
    }

    companion object {
        @Volatile
        private var INSTANCE: KeyboardPreferencesRepository? = null

        fun getInstance(context: Context): KeyboardPreferencesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: KeyboardPreferencesRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
