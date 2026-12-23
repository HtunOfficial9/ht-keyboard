package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HtAiRepository
import com.example.ai.ProofreadResult
import com.example.ai.VoiceAiLanguageMode
import com.example.ai.VoiceStreamState
import com.example.audio.AudioRecorderHelper
import com.example.data.AppLanguage
import com.example.data.HTKeyboardDatabase
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.data.MyanmarEncoding
import com.example.data.MyanmarLayout
import com.example.data.PaoDialect
import com.example.data.TextShortcut
import com.example.data.TypingOrder
import com.example.data.VoiceTranscript
import com.example.keyboard.MyanmarEncodingConverter
import com.example.util.ImeHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    VOICE_AI,
    THEMES,
    SETTINGS,
}

enum class SubScreen {
    NONE,
    VOICE,
    LANGUAGES,
    TOOLBAR,
    SHORTCUTS,
    APPEARANCE,
    HAPTICS,
    TYPING,
    APP_THEME,
    APP_LANGUAGE,
    CUSTOM_THEME,
    GUIDE,
    ABOUT,
}

sealed interface SpellCheckUiState {
    data object Idle : SpellCheckUiState
    data object Loading : SpellCheckUiState
    data class Success(val result: ProofreadResult) : SpellCheckUiState
    data class Error(val message: String) : SpellCheckUiState
}

sealed interface VoiceAiUiState {
    data object Idle : VoiceAiUiState
    data object Recording : VoiceAiUiState
    data object Transcribing : VoiceAiUiState
    data class Streaming(val partialText: String) : VoiceAiUiState
    data class Success(val transcript: String, val translation: String?) : VoiceAiUiState
    data class Error(val message: String) : VoiceAiUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = KeyboardPreferencesRepository.getInstance(application)
    private val db = HTKeyboardDatabase.getInstance(application)
    private val shortcutDao = db.textShortcutDao()
    private val transcriptDao = db.voiceTranscriptDao()
    private val aiRepository = HtAiRepository()
    private val recorder = AudioRecorderHelper(application)

    private var meteringJob: Job? = null
    private var transcribeJob: Job? = null

    val settings: StateFlow<KeyboardSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, KeyboardSettings())

    val shortcuts: StateFlow<List<TextShortcut>> = shortcutDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val voiceHistory: StateFlow<List<VoiceTranscript>> = transcriptDao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _onboardingStep = MutableStateFlow(0)
    val onboardingStep: StateFlow<Int> = _onboardingStep.asStateFlow()

    private val _isImeEnabled = MutableStateFlow(ImeHelper.isHTKeyboardEnabled(application))
    val isImeEnabled: StateFlow<Boolean> = _isImeEnabled.asStateFlow()

    private val _isImeSelected = MutableStateFlow(ImeHelper.isHTKeyboardSelected(application))
    val isImeSelected: StateFlow<Boolean> = _isImeSelected.asStateFlow()

    private val _playgroundText = MutableStateFlow("")
    val playgroundText: StateFlow<String> = _playgroundText.asStateFlow()

    private val _spellCheckState = MutableStateFlow<SpellCheckUiState>(SpellCheckUiState.Idle)
    val spellCheckState: StateFlow<SpellCheckUiState> = _spellCheckState.asStateFlow()

    private val _voiceMode = MutableStateFlow(VoiceAiLanguageMode.PAO)
    val voiceMode: StateFlow<VoiceAiLanguageMode> = _voiceMode.asStateFlow()

    private val _includeBurmeseMeaning = MutableStateFlow(true)
    val includeBurmeseMeaning: StateFlow<Boolean> = _includeBurmeseMeaning.asStateFlow()

    private val _voiceAiState = MutableStateFlow<VoiceAiUiState>(VoiceAiUiState.Idle)
    val voiceAiState: StateFlow<VoiceAiUiState> = _voiceAiState.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _amplitudes = MutableStateFlow(List(24) { 0.10f })
    val amplitudes: StateFlow<List<Float>> = _amplitudes.asStateFlow()

    override fun onCleared() {
        meteringJob?.cancel()
        transcribeJob?.cancel()
        recorder.cancel()
        super.onCleared()
    }

    fun refreshImeStatus() {
        val ctx = getApplication<Application>()
        _isImeEnabled.value = ImeHelper.isHTKeyboardEnabled(ctx)
        _isImeSelected.value = ImeHelper.isHTKeyboardSelected(ctx)
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        _subScreen.value = SubScreen.NONE
    }

    fun openSubScreen(screen: SubScreen) {
        _subScreen.value = screen
    }

    fun closeSubScreen() {
        _subScreen.value = SubScreen.NONE
    }

    fun setOnboardingStep(step: Int) {
        _onboardingStep.value = step.coerceIn(0, 4)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
            _activeTab.value = MainTab.HOME
        }
    }

    fun restartOnboarding() {
        _onboardingStep.value = 0
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(false)
        }
    }

    fun updatePlaygroundText(value: String) {
        _playgroundText.value = value
        if (_spellCheckState.value is SpellCheckUiState.Success) {
            _spellCheckState.value = SpellCheckUiState.Idle
        }
    }

    fun convertPlaygroundEncoding(target: MyanmarEncoding) {
        val current = _playgroundText.value
        if (current.isNotEmpty()) {
            _playgroundText.value = if (target == MyanmarEncoding.ZAWGYI) {
                MyanmarEncodingConverter.unicodeToZawgyi(current)
            } else {
                MyanmarEncodingConverter.zawgyiToUnicode(current)
            }
        }
        setMyanmarEncoding(target)
    }

    fun runSpellCheck() {
        val text = _playgroundText.value.trim()
        if (text.isEmpty()) {
            _spellCheckState.value = SpellCheckUiState.Error(
                if (settings.value.appLanguage == AppLanguage.MY) {
                    "စစ်ဆေးရန် စာသား အရင်ရိုက်ထည့်ပါ"
                } else {
                    "Type or insert text first to check spelling."
                }
            )
            return
        }
        viewModelScope.launch {
            _spellCheckState.value = SpellCheckUiState.Loading
            try {
                val res = aiRepository.proofreadText(
                    text = text,
                    sourceEncoding = settings.value.myanmarEncoding,
                    uiInMyanmar = settings.value.appLanguage == AppLanguage.MY,
                )
                _spellCheckState.value = SpellCheckUiState.Success(res)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Spell check failed", e)
                val rawMsg = e.localizedMessage.orEmpty()
                val friendlyMsg = if (rawMsg.contains("FirebaseApp is not initialized", ignoreCase = true)) {
                    if (settings.value.appLanguage == AppLanguage.MY) {
                        "ဤ APK တွင် Firebase ဖိုင် (google-services.json) မပါဝင်သေးသောကြောင့် AI စာလုံးစစ် နှင့် AI အသံရိုက် အသုံးမပြုနိုင်သေးပါ။ (ပအိုဝ်း/မြန်မာ/အင်္ဂလိပ် စာရိုက်စနစ်ကို ပုံမှန်အတိုင်း သုံးနိုင်ပါသည်။)"
                    } else {
                        "Firebase config (google-services.json) is missing in this APK build, so AI features are unavailable. Typing works normally."
                    }
                } else {
                    rawMsg.ifBlank { "Spell check failed. Please try again." }
                }
                _spellCheckState.value = SpellCheckUiState.Error(friendlyMsg)
            }
        }
    }

    fun applySpellCheckFix(corrected: String) {
        _playgroundText.value = corrected
        _spellCheckState.value = SpellCheckUiState.Idle
    }

    fun dismissSpellCheck() {
        _spellCheckState.value = SpellCheckUiState.Idle
    }

    // ---- AI Voice Recorder (Pa'O / Burmese / English) ----
    fun selectVoiceMode(mode: VoiceAiLanguageMode) {
        _voiceMode.value = mode
    }

    fun setIncludeBurmeseMeaning(include: Boolean) {
        _includeBurmeseMeaning.value = include
    }

    fun startVoiceRecording() {
        transcribeJob?.cancel()
        if (!recorder.start()) {
            _voiceAiState.value = VoiceAiUiState.Error(
                if (settings.value.appLanguage == AppLanguage.MY) {
                    "မိုက်ခရိုဖုန်း စတင်မရပါ။ ခွင့်ပြုချက်ကို စစ်ဆေးပါ။"
                } else {
                    "Could not start microphone. Please check permission."
                }
            )
            return
        }
        _recordingSeconds.value = 0
        _amplitudes.value = List(24) { 0.12f }
        _voiceAiState.value = VoiceAiUiState.Recording

        meteringJob?.cancel()
        meteringJob = viewModelScope.launch {
            while (recorder.isRecording) {
                _recordingSeconds.value = (recorder.elapsedMs() / 1000L).toInt()
                val amp = recorder.getNormalizedAmplitude()
                _amplitudes.value = _amplitudes.value.drop(1) + amp
                delay(110L)
            }
        }
    }

    fun cancelVoiceRecording() {
        meteringJob?.cancel()
        recorder.cancel()
        _recordingSeconds.value = 0
        _amplitudes.value = List(24) { 0.10f }
        _voiceAiState.value = VoiceAiUiState.Idle
    }

    fun stopAndTranscribeWithAi(referenceText: String = "") {
        meteringJob?.cancel()
        val recorded = recorder.stopAndRead()
        val durationSec = ((recorded?.durationMs ?: 0L) / 1000L).toInt()
        _recordingSeconds.value = 0

        if (recorded == null || recorded.bytes.size < 600) {
            _voiceAiState.value = VoiceAiUiState.Error(
                if (settings.value.appLanguage == AppLanguage.MY) {
                    "အသံဖမ်းချိန် တိုလွန်းပါသည်။ ခလုတ်နှိပ်ပြီး ကြည်လင်စွာ ပြောပါ။"
                } else {
                    "Recording was too short. Please speak clearly and try again."
                }
            )
            return
        }

        val mode = _voiceMode.value
        val includeMeaning = _includeBurmeseMeaning.value
        val encoding = settings.value.myanmarEncoding
        val dialect = settings.value.paoDialect

        transcribeJob?.cancel()
        transcribeJob = viewModelScope.launch {
            aiRepository.transcribeAudio(
                audioBytes = recorded.bytes,
                mimeType = recorded.mimeType,
                mode = mode,
                includeBurmeseMeaning = includeMeaning,
                outputEncoding = encoding,
                paoDialect = dialect,
                referenceText = referenceText,
            ).collect { state ->
                when (state) {
                    is VoiceStreamState.Loading -> _voiceAiState.value = VoiceAiUiState.Transcribing
                    is VoiceStreamState.Streaming -> _voiceAiState.value = VoiceAiUiState.Streaming(state.partialText)
                    is VoiceStreamState.Success -> {
                        _voiceAiState.value = VoiceAiUiState.Success(state.transcript, state.translation)
                        transcriptDao.insert(
                            VoiceTranscript(
                                languageLabel = mode.shortBadge,
                                text = state.transcript,
                                translation = state.translation.orEmpty(),
                                durationSec = durationSec,
                            )
                        )
                    }
                    is VoiceStreamState.Error -> {
                        val raw = state.message
                        val friendly = if (raw.contains("FirebaseApp is not initialized", ignoreCase = true)) {
                            if (settings.value.appLanguage == AppLanguage.MY) {
                                "ဤ APK တွင် Firebase ဖိုင် (google-services.json) မပါဝင်သေးသောကြောင့် AI အသံရိုက် အသုံးမပြုနိုင်သေးပါ။"
                            } else {
                                "Firebase config (google-services.json) is missing in this APK build."
                            }
                        } else {
                            raw
                        }
                        _voiceAiState.value = VoiceAiUiState.Error(friendly)
                    }
                }
            }
        }
    }

    fun insertTranscriptIntoPlayground(text: String) {
        val current = _playgroundText.value
        _playgroundText.value = if (current.isBlank()) text else "$current $text"
        _activeTab.value = MainTab.HOME
    }

    fun deleteTranscript(item: VoiceTranscript) {
        viewModelScope.launch { transcriptDao.delete(item) }
    }

    // ---- Preferences ----
    fun setAppLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setAppLanguage(lang) }
    }

    fun setAppThemeMode(mode: String) {
        viewModelScope.launch { prefsRepo.setAppThemeMode(mode) }
    }

    fun setMyanmarLayout(layout: MyanmarLayout) {
        viewModelScope.launch { prefsRepo.setMyanmarLayout(layout) }
    }

    fun setMyanmarEncoding(encoding: MyanmarEncoding) {
        viewModelScope.launch { prefsRepo.setMyanmarEncoding(encoding) }
    }

    fun setTypingOrder(order: TypingOrder) {
        viewModelScope.launch { prefsRepo.setTypingOrder(order) }
    }

    fun selectTheme(themeId: String) {
        viewModelScope.launch { prefsRepo.selectTheme(themeId) }
    }

    fun saveCustomTheme(
        bgUri: String,
        accentHex: Long,
        bgOpacity: Float,
        keyBorder: Boolean,
        keyRadius: Float,
    ) {
        viewModelScope.launch {
            prefsRepo.saveCustomTheme(bgUri, accentHex, bgOpacity, keyBorder, keyRadius)
        }
    }

    fun setPaoDialect(dialect: PaoDialect) {
        viewModelScope.launch { prefsRepo.setPaoDialect(dialect) }
    }

    fun setEnableEnglish(enabled: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            if (!enabled && !s.enableMyanmar && !s.enablePao) return@launch
            prefsRepo.setEnableEnglish(enabled)
        }
    }

    fun setEnableMyanmar(enabled: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            if (!enabled && !s.enableEnglish && !s.enablePao) return@launch
            prefsRepo.setEnableMyanmar(enabled)
        }
    }

    fun setEnablePao(enabled: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            if (!enabled && !s.enableEnglish && !s.enableMyanmar) return@launch
            prefsRepo.setEnablePao(enabled)
        }
    }

    fun setShowNumberRow(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowNumberRow(show) }
    }

    fun setShowKeyPopup(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowKeyPopup(show) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticEnabled(enabled) }
    }

    fun setHapticStrength(strength: Float) {
        viewModelScope.launch { prefsRepo.setHapticStrength(strength) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setAutoCapitalize(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoCapitalize(enabled) }
    }

    fun setDoubleSpacePeriod(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDoubleSpacePeriod(enabled) }
    }

    fun setVoiceAutoPunctuation(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setVoiceAutoPunctuation(enabled) }
    }

    fun setKeyboardHeightScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setKeyboardHeightScale(scale) }
    }

    fun setKeyFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setKeyFontScale(scale) }
    }

    fun toggleToolbarTool(toolId: String) {
        val current = settings.value.activeToolbarTools.toMutableList()
        if (current.contains(toolId)) {
            if (current.size > 1) current.remove(toolId)
        } else {
            if (current.size < 5) current.add(toolId)
        }
        viewModelScope.launch { prefsRepo.setToolbarTools(current) }
    }

    fun moveToolbarTool(toolId: String, direction: Int) {
        val current = settings.value.activeToolbarTools.toMutableList()
        val idx = current.indexOf(toolId)
        if (idx == -1) return
        val target = idx + direction
        if (target !in current.indices) return
        val tmp = current[idx]
        current[idx] = current[target]
        current[target] = tmp
        viewModelScope.launch { prefsRepo.setToolbarTools(current) }
    }

    fun addShortcut(trigger: String, expansion: String) {
        val t = trigger.trim()
        val e = expansion.trim()
        if (t.isEmpty() || e.isEmpty()) return
        viewModelScope.launch {
            shortcutDao.insert(TextShortcut(trigger = t, expansion = e))
        }
    }

    fun deleteShortcut(shortcut: TextShortcut) {
        viewModelScope.launch { shortcutDao.delete(shortcut) }
    }
}
