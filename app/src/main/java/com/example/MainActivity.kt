package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.data.AppLanguage
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.SubScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.AppLanguageScreen
import com.example.ui.screens.AppThemeScreen
import com.example.ui.screens.AppearanceScreen
import com.example.ui.screens.CustomThemeScreen
import com.example.ui.screens.HapticsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguagesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TextShortcutsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.screens.ToolbarShortcutsScreen
import com.example.ui.screens.TypingGuideScreen
import com.example.ui.screens.TypingPrefsScreen
import com.example.ui.screens.VoiceAiScreen
import com.example.ui.screens.VoiceTypingScreen
import com.example.ui.screens.TranslateScreen
import com.example.ui.screens.VoiceStatsScreen
import com.example.ui.theme.HTKeyboardTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        handleLaunchIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isMy = settings.appLanguage == AppLanguage.MY

            HTKeyboardTheme(
                appThemeMode = settings.appThemeMode,
                useMyanmarFont = isMy,
            ) {
                HTKeyboardApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        when {
            intent?.getBooleanExtra("open_voice_ai", false) == true -> {
                viewModel.selectTab(MainTab.VOICE_AI)
            }
            intent?.getBooleanExtra("open_voice_settings", false) == true -> {
                viewModel.selectTab(MainTab.SETTINGS)
                viewModel.openSubScreen(SubScreen.VOICE)
            }
        }
    }
}

@Composable
private fun HTKeyboardApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()
    val voiceHistory by viewModel.voiceHistory.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()
    val onboardingStep by viewModel.onboardingStep.collectAsStateWithLifecycle()
    val isImeEnabled by viewModel.isImeEnabled.collectAsStateWithLifecycle()
    val isImeSelected by viewModel.isImeSelected.collectAsStateWithLifecycle()
    val playgroundText by viewModel.playgroundText.collectAsStateWithLifecycle()
    val spellCheckState by viewModel.spellCheckState.collectAsStateWithLifecycle()
    val voiceMode by viewModel.voiceMode.collectAsStateWithLifecycle()
    val includeBurmeseMeaning by viewModel.includeBurmeseMeaning.collectAsStateWithLifecycle()
    val voiceAiState by viewModel.voiceAiState.collectAsStateWithLifecycle()
    val recordingSeconds by viewModel.recordingSeconds.collectAsStateWithLifecycle()
    val amplitudes by viewModel.amplitudes.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isMy = settings.appLanguage == AppLanguage.MY

    if (!settings.onboardingCompleted) {
        OnboardingScreen(
            step = onboardingStep,
            settings = settings,
            isImeEnabled = isImeEnabled,
            isImeSelected = isImeSelected,
            onSetStep = viewModel::setOnboardingStep,
            onSelectAppLanguage = viewModel::setAppLanguage,
            onSelectMyanmarLayout = viewModel::setMyanmarLayout,
            onSelectTypingOrder = viewModel::setTypingOrder,
            onComplete = viewModel::completeOnboarding,
            onOpenGuide = {
                viewModel.selectTab(MainTab.SETTINGS)
                viewModel.openSubScreen(SubScreen.GUIDE)
            },
        )
        return
    }

    if (subScreen != SubScreen.NONE) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (subScreen) {
                        SubScreen.VOICE -> VoiceTypingScreen(
                            settings = settings,
                            onToggleAutoPunctuation = viewModel::setVoiceAutoPunctuation,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.LANGUAGES -> LanguagesScreen(
                            settings = settings,
                            onToggleEnglish = viewModel::setEnableEnglish,
                            onToggleMyanmar = viewModel::setEnableMyanmar,
                            onTogglePao = viewModel::setEnablePao,
                            onSelectPaoDialect = viewModel::setPaoDialect,
                            onSelectLayout = viewModel::setMyanmarLayout,
                            onSelectEncoding = viewModel::setMyanmarEncoding,
                            onSelectOrder = viewModel::setTypingOrder,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.TOOLBAR -> ToolbarShortcutsScreen(
                            settings = settings,
                            onToggleTool = viewModel::toggleToolbarTool,
                            onMoveTool = viewModel::moveToolbarTool,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.SHORTCUTS -> TextShortcutsScreen(
                            settings = settings,
                            shortcuts = shortcuts,
                            onAdd = viewModel::addShortcut,
                            onDelete = viewModel::deleteShortcut,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.APPEARANCE -> AppearanceScreen(
                            settings = settings,
                            onToggleNumberRow = viewModel::setShowNumberRow,
                            onToggleKeyPopup = viewModel::setShowKeyPopup,
                            onHeightChange = viewModel::setKeyboardHeightScale,
                            onFontScaleChange = viewModel::setKeyFontScale,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.HAPTICS -> HapticsScreen(
                            settings = settings,
                            onToggleHaptic = viewModel::setHapticEnabled,
                            onStrengthChange = viewModel::setHapticStrength,
                            onToggleSound = viewModel::setSoundEnabled,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.TYPING -> TypingPrefsScreen(
                            settings = settings,
                            onToggleAutoCap = viewModel::setAutoCapitalize,
                            onToggleDoubleSpace = viewModel::setDoubleSpacePeriod,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.APP_THEME -> AppThemeScreen(
                            settings = settings,
                            onSelectMode = viewModel::setAppThemeMode,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.APP_LANGUAGE -> AppLanguageScreen(
                            settings = settings,
                            onSelectLanguage = viewModel::setAppLanguage,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.CUSTOM_THEME -> CustomThemeScreen(
                            settings = settings,
                            onSave = viewModel::saveCustomTheme,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.GUIDE -> TypingGuideScreen(
                            settings = settings,
                            onRestartSetup = viewModel::restartOnboarding,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.ABOUT -> AboutScreen(
                            settings = settings,
                            onBack = viewModel::closeSubScreen,
                            onOpenPrivacy = { viewModel.openSubScreen(SubScreen.PRIVACY) },
                        )
                        SubScreen.PRIVACY -> PrivacyPolicyScreen(
                            settings = settings,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.TRANSLATE -> TranslateScreen(
                            settings = settings,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.VOICE_STATS -> VoiceStatsScreen(
                            settings = settings,
                            history = voiceHistory,
                            onBack = viewModel::closeSubScreen,
                        )
                        SubScreen.NONE -> Unit
                    }
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars,
            ) {
                NavigationBarItem(
                    selected = activeTab == MainTab.HOME,
                    onClick = { viewModel.selectTab(MainTab.HOME) },
                    modifier = Modifier.testTag("tab_home"),
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                            contentDescription = "Home",
                        )
                    },
                    label = { Text(if (isMy) "ပင်မ" else "Home") },
                    colors = navColors(),
                )
                NavigationBarItem(
                    selected = activeTab == MainTab.VOICE_AI,
                    onClick = { viewModel.selectTab(MainTab.VOICE_AI) },
                    modifier = Modifier.testTag("tab_voice_ai"),
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTab.VOICE_AI) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq,
                            contentDescription = "Voice AI",
                        )
                    },
                    label = { Text(if (isMy) "အသံ AI" else "Voice AI") },
                    colors = navColors(),
                )
                NavigationBarItem(
                    selected = activeTab == MainTab.THEMES,
                    onClick = { viewModel.selectTab(MainTab.THEMES) },
                    modifier = Modifier.testTag("tab_themes"),
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTab.THEMES) Icons.Rounded.Palette else Icons.Outlined.Palette,
                            contentDescription = "Themes",
                        )
                    },
                    label = { Text(if (isMy) "အပြင်အဆင်" else "Themes") },
                    colors = navColors(),
                )
                NavigationBarItem(
                    selected = activeTab == MainTab.SETTINGS,
                    onClick = { viewModel.selectTab(MainTab.SETTINGS) },
                    modifier = Modifier.testTag("tab_settings"),
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                            contentDescription = "Settings",
                        )
                    },
                    label = { Text(if (isMy) "ဆက်တင်" else "Settings") },
                    colors = navColors(),
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (activeTab) {
                MainTab.HOME -> HomeScreen(
                    settings = settings,
                    shortcuts = shortcuts,
                    isImeEnabled = isImeEnabled,
                    isImeSelected = isImeSelected,
                    playgroundText = playgroundText,
                    spellCheckState = spellCheckState,
                    onPlaygroundChange = viewModel::updatePlaygroundText,
                    onConvertEncoding = viewModel::convertPlaygroundEncoding,
                    onRunSpellCheck = viewModel::runSpellCheck,
                    onApplySpellFix = viewModel::applySpellCheckFix,
                    onDismissSpellCheck = viewModel::dismissSpellCheck,
                    onOpenVoiceAi = { viewModel.selectTab(MainTab.VOICE_AI) },
                    onOpenThemes = { viewModel.selectTab(MainTab.THEMES) },
                    onOpenTranslate = { viewModel.openSubScreen(SubScreen.TRANSLATE) },
                    onOpenLanguages = { viewModel.openSubScreen(SubScreen.LANGUAGES) },
                    onOpenShortcuts = { viewModel.openSubScreen(SubScreen.SHORTCUTS) },
                    onRestartSetup = viewModel::restartOnboarding,
                )
                MainTab.VOICE_AI -> VoiceAiScreen(
                    settings = settings,
                    selectedMode = voiceMode,
                    selectedDialect = settings.paoDialect,
                    includeBurmeseMeaning = includeBurmeseMeaning,
                    uiState = voiceAiState,
                    recordingSeconds = recordingSeconds,
                    amplitudes = amplitudes,
                    history = voiceHistory,
                    onSelectMode = viewModel::selectVoiceMode,
                    onSelectDialect = viewModel::setPaoDialect,
                    onToggleMeaning = viewModel::setIncludeBurmeseMeaning,
                    onStartRecording = viewModel::startVoiceRecording,
                    onStopAndSend = viewModel::stopAndTranscribeWithAi,
                    onCancelRecording = viewModel::cancelVoiceRecording,
                    onInsertIntoPlayground = viewModel::insertTranscriptIntoPlayground,
                    onDeleteHistory = viewModel::deleteTranscript,
                    onOpenVoiceStats = { viewModel.openSubScreen(SubScreen.VOICE_STATS) },
                )
                MainTab.THEMES -> ThemesScreen(
                    settings = settings,
                    onSelectTheme = viewModel::selectTheme,
                    onOpenCustomTheme = { viewModel.openSubScreen(SubScreen.CUSTOM_THEME) },
                )
                MainTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    shortcutCount = shortcuts.size,
                    onOpenSubScreen = viewModel::openSubScreen,
                )
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
)
