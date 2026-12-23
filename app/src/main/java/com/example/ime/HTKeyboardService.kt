package com.example.ime

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.ai.HtAiRepository
import com.example.ai.PaoVoiceStandards
import com.example.ai.VoiceAiLanguageMode
import com.example.ai.VoiceStreamState
import com.example.ai.configureAppCheck
import com.example.audio.AudioRecorderHelper
import com.example.audio.AudioValidationError
import com.example.data.HTKeyboardDatabase
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardSettings
import com.example.data.MyanmarEncoding
import com.example.data.TextShortcut
import com.example.data.VoiceTranscript
import com.example.keyboard.HTKeyboardView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HTKeyboardService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var prefsRepo: KeyboardPreferencesRepository
    private lateinit var database: HTKeyboardDatabase
    private lateinit var aiRepository: HtAiRepository
    private lateinit var recorder: AudioRecorderHelper
    private var aiJob: Job? = null

    private var latestSettings by mutableStateOf(KeyboardSettings())
    private var latestShortcuts by mutableStateOf<List<TextShortcut>>(emptyList())
    // 0 = English, 1 = Myanmar, 2 = Pa'O
    private var activeLangIndex by mutableStateOf(2)
    private var clipboardText by mutableStateOf<String?>(null)
    private var isVoiceListening by mutableStateOf(false)
    private var isVoiceTranscribing by mutableStateOf(false)
    private var voiceStatusText by mutableStateOf("")
    private var lastSpaceTimestamp = 0L

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        configureAppCheck(this, null)

        prefsRepo = KeyboardPreferencesRepository.getInstance(this)
        database = HTKeyboardDatabase.getInstance(this)
        aiRepository = HtAiRepository()
        recorder = AudioRecorderHelper(this)

        lifecycleScope.launch {
            prefsRepo.settingsFlow.collectLatest { settings ->
                latestSettings = settings
                ensureValidActiveLang(settings)
            }
        }
        lifecycleScope.launch {
            database.textShortcutDao().observeAll().collectLatest { items ->
                latestShortcuts = items
            }
        }
    }

    private fun enabledLangIndices(settings: KeyboardSettings): List<Int> = buildList {
        if (settings.enablePao) add(2)
        if (settings.enableMyanmar) add(1)
        if (settings.enableEnglish) add(0)
    }.ifEmpty { listOf(0) }

    private fun ensureValidActiveLang(settings: KeyboardSettings) {
        val enabled = enabledLangIndices(settings)
        if (activeLangIndex !in enabled) {
            activeLangIndex = enabled.first()
        }
    }

    private fun cycleLanguage() {
        val enabled = enabledLangIndices(latestSettings)
        val pos = enabled.indexOf(activeLangIndex)
        activeLangIndex = enabled[(pos + 1) % enabled.size]
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@HTKeyboardService)
            setViewTreeViewModelStoreOwner(this@HTKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@HTKeyboardService)
            setContent {
                val settings by prefsRepo.settingsFlow.collectAsState(initial = latestSettings)
                HTKeyboardView(
                    settings = settings,
                    isMyanmarMode = activeLangIndex == 1,
                    isPaoMode = activeLangIndex == 2,
                    shortcuts = latestShortcuts,
                    clipboardText = clipboardText,
                    isVoiceListening = isVoiceListening,
                    isVoiceTranscribing = isVoiceTranscribing,
                    voiceStatusText = voiceStatusText,
                    onCommitText = { text -> handleCommitText(text) },
                    onBackspace = { handleBackspace() },
                    onEnter = { handleEnter() },
                    onToggleLanguage = { cycleLanguage() },
                    onToggleEncoding = {
                        lifecycleScope.launch {
                            val next = if (settings.myanmarEncoding == MyanmarEncoding.UNICODE) {
                                MyanmarEncoding.ZAWGYI
                            } else {
                                MyanmarEncoding.UNICODE
                            }
                            prefsRepo.setMyanmarEncoding(next)
                        }
                    },
                    onHideKeyboard = { requestHideSelf(0) },
                    onToggleVoice = { toggleDirectAiVoice() },
                    onCancelVoice = {
                        cancelActiveMicRecording()
                        voiceStatusText = ""
                    },
                    onOpenThemeApp = {
                        val intent = Intent(this@HTKeyboardService, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(intent)
                    },
                    onKeyFeedback = { performKeyFeedback() },
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        refreshClipboard()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        // Release active microphone recording so the mic is never left open in the background,
        // while allowing an already-submitted transcription job to finish cleanly.
        cancelActiveMicRecording()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        cancelAiRecording()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun handleCommitText(text: String) {
        val ic = currentInputConnection ?: return

        if (text == " ") {
            val now = System.currentTimeMillis()
            if (latestSettings.doubleSpacePeriod && (now - lastSpaceTimestamp) in 60..420) {
                val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
                if (before.endsWith(" ") && !before.endsWith(". ")) {
                    ic.deleteSurroundingText(1, 0)
                    ic.commitText(". ", 1)
                    lastSpaceTimestamp = 0L
                    return
                }
            }
            val beforeWord = ic.getTextBeforeCursor(24, 0)?.toString().orEmpty()
            val token = beforeWord.substringAfterLast(' ').substringAfterLast('\n')
            val matched = latestShortcuts.firstOrNull { it.trigger.equals(token, ignoreCase = true) }
            if (matched != null && token.isNotEmpty()) {
                ic.deleteSurroundingText(token.length, 0)
                ic.commitText(matched.expansion + " ", 1)
                lastSpaceTimestamp = now
                return
            }
            lastSpaceTimestamp = now
        }

        ic.commitText(text, 1)
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun refreshClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = cm?.primaryClip
        clipboardText = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(this)?.toString()?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    private fun performKeyFeedback() {
        if (latestSettings.hapticEnabled) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                val duration = (10 + latestSettings.hapticStrength * 22).toLong()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duration)
                }
            }
        }
        if (latestSettings.soundEnabled) {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f)
        }
    }

    /**
     * Direct in-keyboard AI Voice Recording!
     * Lets Pa'O users speak straight inside Messenger/Viber/Telegram/SMS and commits
     * accurate Pa'O Unicode directly into the target chat box via Firebase AI Logic.
     */
    private fun toggleDirectAiVoice() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            voiceStatusText = "အသံသွင်းရန် ခွင့်ပြုချက် လိုအပ်ပါသည်"
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("open_voice_ai", true)
            }
            startActivity(intent)
            return
        }

        if (isVoiceTranscribing) {
            return
        }

        if (isVoiceListening) {
            val audio = recorder.stopAndRead()
            isVoiceListening = false
            val validationError = audio?.validateForAi() ?: AudioValidationError.EMPTY
            if (audio == null || validationError != null) {
                voiceStatusText = when (validationError) {
                    AudioValidationError.TOO_LONG -> "အသံဖမ်းချိန် ရှည်လွန်းပါသည် · ၁၂ မိနစ်အောက် ပြောပါ"
                    else -> "အသံဖမ်းချိန် တိုလွန်းပါသည် · ပြန်နှိပ်ပါ"
                }
                return
            }

            val voiceMode = when (activeLangIndex) {
                2 -> VoiceAiLanguageMode.PAO
                1 -> VoiceAiLanguageMode.MYANMAR
                else -> VoiceAiLanguageMode.ENGLISH
            }
            val dialect = latestSettings.paoDialect
            val autoPunctuation = latestSettings.voiceAutoPunctuation
            val appLanguage = latestSettings.appLanguage

            isVoiceTranscribing = true
            voiceStatusText = if (voiceMode == VoiceAiLanguageMode.PAO) {
                "ပအိုဝ်း AI (${dialect.labelMy}) စာသားပြောင်းနေသည်..."
            } else {
                "AI စာသားပြောင်းနေသည်..."
            }

            aiJob?.cancel()
            aiJob = lifecycleScope.launch {
                try {
                    aiRepository.transcribeAudio(
                        audioBytes = audio.bytes,
                        mimeType = audio.mimeType,
                        mode = voiceMode,
                        includeBurmeseMeaning = false,
                        outputEncoding = latestSettings.myanmarEncoding,
                        paoDialect = dialect,
                        autoPunctuation = autoPunctuation,
                    ).collect { state ->
                        when (state) {
                            VoiceStreamState.Loading -> Unit
                            is VoiceStreamState.Streaming -> {
                                voiceStatusText = state.partialText.takeLast(32)
                            }
                            is VoiceStreamState.Success -> {
                                val suffix = if (autoPunctuation) " " else ""
                                currentInputConnection?.commitText(state.transcript + suffix, 1)
                                voiceStatusText = "ထည့်သွင်းပြီးပါပြီ ✓"
                                database.voiceTranscriptDao().insert(
                                    VoiceTranscript(
                                        languageLabel = voiceMode.shortBadge,
                                        text = state.transcript,
                                        durationSec = (audio.durationMs / 1000L).toInt(),
                                    )
                                )
                            }
                            is VoiceStreamState.Error -> {
                                voiceStatusText = PaoVoiceStandards.formatVoiceAiError(
                                    rawMessage = state.message,
                                    appLanguage = appLanguage,
                                )
                            }
                        }
                    }
                } finally {
                    isVoiceTranscribing = false
                }
            }
        } else {
            val started = recorder.start()
            if (started) {
                isVoiceListening = true
                voiceStatusText = when (activeLangIndex) {
                    2 -> "ပအိုဝ်း (${latestSettings.paoDialect.labelMy}) ပြောပါ · ပြီးလျှင် ပြန်နှိပ်ပါ"
                    1 -> "မြန်မာစကား ပြောပါ · ပြီးလျှင် ပြန်နှိပ်ပါ"
                    else -> "Speak English · tap again to send to AI"
                }
            } else {
                voiceStatusText = "မိုက်ခရိုဖုန်း စတင်မရပါ"
            }
        }
    }

    private fun cancelActiveMicRecording() {
        recorder.cancel()
        isVoiceListening = false
    }

    private fun cancelAiRecording() {
        aiJob?.cancel()
        aiJob = null
        recorder.cancel()
        isVoiceListening = false
        isVoiceTranscribing = false
    }
}
