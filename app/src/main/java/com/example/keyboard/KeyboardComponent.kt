package com.example.keyboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quickreply
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemePreset
import com.example.data.MyanmarEncoding
import com.example.data.TextShortcut
import com.example.data.ThemePresets
import com.example.data.ToolbarTool
import com.example.ui.theme.NotoSansMyanmar
import com.example.ui.theme.PlusJakartaSans
import kotlinx.coroutines.delay

enum class ActiveKeyboardPanel {
    KEYS,
    CALCULATOR,
    SHORTCUTS,
    CLIPBOARD,
    VOICE,
    EMOJI,
}

@Composable
fun HTKeyboardView(
    settings: KeyboardSettings,
    isMyanmarMode: Boolean,
    isPaoMode: Boolean = false,
    shortcuts: List<TextShortcut> = emptyList(),
    clipboardText: String? = null,
    isVoiceListening: Boolean = false,
    isVoiceTranscribing: Boolean = false,
    voiceStatusText: String = "",
    showHideButton: Boolean = true,
    onCommitText: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleEncoding: (() -> Unit)? = null,
    onTriggerSpellCheck: (() -> Unit)? = null,
    onHideKeyboard: () -> Unit = {},
    onToggleVoice: () -> Unit = {},
    onCancelVoice: () -> Unit = {},
    onOpenThemeApp: () -> Unit = {},
    onOpenTranslate: () -> Unit = {},
    onKeyFeedback: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val theme = remember(settings) { ThemePresets.resolveTheme(settings) }
    val composer = remember { MyanmarUnicodeComposer() }
    var layer by remember { mutableStateOf(KeyboardLayer.ALPHA) }
    var shifted by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf(ActiveKeyboardPanel.KEYS) }
    var popupText by remember { mutableStateOf<String?>(null) }

    val isMyanmarUi = settings.appLanguage == AppLanguage.MY
    val isBurmeseScript = isMyanmarMode || isPaoMode
    val encoding = settings.myanmarEncoding

    LaunchedEffect(isMyanmarMode, isPaoMode) {
        composer.reset()
        shifted = false
        layer = KeyboardLayer.ALPHA
    }

    LaunchedEffect(popupText) {
        if (popupText != null) {
            delay(260)
            popupText = null
        }
    }

    fun emitConverted(raw: String) {
        // Pa'O always outputs authentic Pa'O Unicode (never Zawgyi).
        val output = if (!isPaoMode && isMyanmarMode && encoding == MyanmarEncoding.ZAWGYI) {
            MyanmarEncodingConverter.unicodeToZawgyi(raw)
        } else {
            raw
        }
        onCommitText(output)
    }

    val keyHeight = (42f * settings.keyboardHeightScale).dp
    val fontScale = settings.keyFontScale
    val rows = remember(isMyanmarMode, isPaoMode, settings.myanmarLayout, layer, shifted) {
        when (layer) {
            KeyboardLayer.ALPHA -> when {
                isPaoMode -> KeyboardLayouts.paoRows(shifted)
                isMyanmarMode -> KeyboardLayouts.myanmarRows(settings.myanmarLayout, shifted)
                else -> KeyboardLayouts.englishRows(shifted)
            }
            KeyboardLayer.SYMBOLS_1 -> KeyboardLayouts.symbolsRows(isBurmeseScript, secondary = false)
            KeyboardLayer.SYMBOLS_2 -> KeyboardLayouts.symbolsRows(isBurmeseScript, secondary = true)
        }
    }

    val panelHeight = (if (settings.showNumberRow) 232f else 196f) * settings.keyboardHeightScale

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(theme.bgTopColor, theme.bgBottomColor))
            ),
    ) {
        if (settings.useCustomTheme && settings.customBgUri.isNotBlank()) {
            AsyncImage(
                model = settings.customBgUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = (1f - settings.customBgOpacity).coerceIn(0.18f, 0.85f))),
            )
        } else if (theme.hasDecorativePattern) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = theme.accentKeyBgColor.copy(alpha = 0.14f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.15f, size.height * 0.18f),
                )
                drawCircle(
                    color = theme.accentKeyBgColor.copy(alpha = 0.10f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.88f, size.height * 0.82f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
        ) {
            // Enhanced Toolbar Strip with Script/Encoding Badge + Circular Green/Charcoal Icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (activePanel != ActiveKeyboardPanel.KEYS) {
                    ToolbarIconButton(
                        icon = Icons.Rounded.ChevronLeft,
                        contentDescription = "Back to keys",
                        tint = Color.White,
                        bgColor = theme.accentKeyBgColor,
                        onClick = {
                            if (activePanel == ActiveKeyboardPanel.VOICE && isVoiceListening) {
                                onCancelVoice()
                            }
                            activePanel = ActiveKeyboardPanel.KEYS
                        },
                    )
                } else {
                    // Quick one-tap Script/Encoding pill: Pa'O / Uni / ZG / EN
                    val badgeLabel = when {
                        isPaoMode -> if (isMyanmarUi) "ပအိုဝ်း" else "Pa'O"
                        !isMyanmarMode -> "EN"
                        encoding == MyanmarEncoding.ZAWGYI -> "ZG"
                        else -> "Uni"
                    }
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(theme.accentKeyBgColor)
                            .clickable {
                                onKeyFeedback()
                                if (onToggleEncoding != null && isMyanmarMode && !isPaoMode) {
                                    onToggleEncoding()
                                } else {
                                    onToggleLanguage()
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = badgeLabel,
                            color = theme.accentKeyTextColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = if (isPaoMode) NotoSansMyanmar else PlusJakartaSans,
                            maxLines = 1,
                        )
                    }
                }

                // Spell-check button right in toolbar when callback provided
                if (onTriggerSpellCheck != null) {
                    ToolbarIconButton(
                        icon = Icons.Rounded.Spellcheck,
                        contentDescription = "AI Spell Check",
                        tint = theme.accentKeyBgColor,
                        bgColor = theme.specialKeyBgColor,
                        onClick = {
                            onKeyFeedback()
                            onTriggerSpellCheck()
                        },
                    )
                }

                val toolsToShow = settings.activeToolbarTools
                    .mapNotNull { ToolbarTool.fromId(it) }
                    .take(if (onTriggerSpellCheck != null) 4 else 5)
                toolsToShow.forEach { tool ->
                    val icon: ImageVector
                    val panel: ActiveKeyboardPanel?
                    when (tool) {
                        ToolbarTool.CALCULATOR -> { icon = Icons.Rounded.Calculate; panel = ActiveKeyboardPanel.CALCULATOR }
                        ToolbarTool.SHORTCUTS -> { icon = Icons.Rounded.Quickreply; panel = ActiveKeyboardPanel.SHORTCUTS }
                        ToolbarTool.VOICE -> { icon = Icons.Rounded.GraphicEq; panel = ActiveKeyboardPanel.VOICE }
                        ToolbarTool.CLIPBOARD -> { icon = Icons.Rounded.ContentPaste; panel = ActiveKeyboardPanel.CLIPBOARD }
                        ToolbarTool.THEME -> { icon = Icons.Rounded.Palette; panel = null }
                        ToolbarTool.EMOJI -> { icon = Icons.Rounded.EmojiEmotions; panel = ActiveKeyboardPanel.EMOJI }
                        ToolbarTool.TRANSLATE -> { icon = Icons.Rounded.Translate; panel = null }
                        ToolbarTool.CONVERTER -> { icon = Icons.Rounded.SwapHoriz; panel = null }
                        ToolbarTool.ONE_HANDED -> { icon = Icons.Rounded.Smartphone; panel = null }
                        ToolbarTool.FLOATING -> { icon = Icons.Rounded.OpenWith; panel = null }
                    }
                    val isActive = panel == activePanel && panel != null
                    ToolbarIconButton(
                        icon = icon,
                        contentDescription = tool.labelEn,
                        tint = if (isActive) theme.accentKeyTextColor else theme.keyTextColor.copy(alpha = 0.9f),
                        bgColor = if (isActive) theme.accentKeyBgColor else if (tool == ToolbarTool.VOICE) theme.accentKeyBgColor.copy(alpha = 0.22f) else theme.specialKeyBgColor,
                        onClick = {
                            onKeyFeedback()
                            when (tool) {
                                ToolbarTool.THEME -> onOpenThemeApp()
                                ToolbarTool.TRANSLATE -> onOpenTranslate()
                                ToolbarTool.CONVERTER -> {
                                    if (onToggleEncoding != null) onToggleEncoding()
                                }
                                else -> {
                                    if (panel != null) {
                                        if (activePanel == panel) {
                                            if (panel == ActiveKeyboardPanel.VOICE && isVoiceListening) {
                                                onCancelVoice()
                                            }
                                            activePanel = ActiveKeyboardPanel.KEYS
                                        } else if (panel == ActiveKeyboardPanel.VOICE) {
                                            activePanel = ActiveKeyboardPanel.VOICE
                                            if (!isVoiceTranscribing) {
                                                onToggleVoice()
                                            }
                                        } else {
                                            if (activePanel == ActiveKeyboardPanel.VOICE && isVoiceListening) {
                                                onCancelVoice()
                                            }
                                            activePanel = panel
                                        }
                                    }
                                }
                            }
                        },
                    )
                }

                if (showHideButton) {
                    ToolbarIconButton(
                        icon = Icons.Rounded.KeyboardHide,
                        contentDescription = "Hide keyboard",
                        tint = theme.specialKeyTextColor,
                        bgColor = Color.Transparent,
                        onClick = onHideKeyboard,
                    )
                }
            }

            when (activePanel) {
                ActiveKeyboardPanel.CALCULATOR -> KeyboardCalculatorPanel(
                    theme = theme,
                    onInsertResult = { res ->
                        onKeyFeedback()
                        onCommitText(res)
                        activePanel = ActiveKeyboardPanel.KEYS
                    },
                    modifier = Modifier.height(panelHeight.dp),
                )

                ActiveKeyboardPanel.SHORTCUTS -> KeyboardShortcutsPanel(
                    theme = theme,
                    shortcuts = shortcuts,
                    isMyanmarUi = isMyanmarUi,
                    onInsert = { expansion ->
                        onKeyFeedback()
                        emitConverted(expansion)
                        activePanel = ActiveKeyboardPanel.KEYS
                    },
                    modifier = Modifier.height(panelHeight.dp),
                )

                ActiveKeyboardPanel.CLIPBOARD -> KeyboardClipboardPanel(
                    theme = theme,
                    clipText = clipboardText,
                    isMyanmarUi = isMyanmarUi,
                    onInsert = { clip ->
                        onKeyFeedback()
                        onCommitText(clip)
                        activePanel = ActiveKeyboardPanel.KEYS
                    },
                    modifier = Modifier.height(panelHeight.dp),
                )

                ActiveKeyboardPanel.EMOJI -> KeyboardEmojiPanel(
                    theme = theme,
                    onEmojiSelected = { emoji ->
                        onKeyFeedback()
                        onCommitText(emoji)
                    },
                    onBackspace = {
                        onKeyFeedback()
                        onBackspace()
                    },
                    modifier = Modifier.height(panelHeight.dp),
                )

                ActiveKeyboardPanel.VOICE -> KeyboardVoicePanel(
                    theme = theme,
                    isListening = isVoiceListening,
                    isTranscribing = isVoiceTranscribing,
                    statusText = voiceStatusText,
                    isMyanmarUi = isMyanmarUi,
                    onToggleVoice = onToggleVoice,
                    modifier = Modifier.height(panelHeight.dp),
                )

                ActiveKeyboardPanel.KEYS -> {
                    val pending = composer.pendingDisplay()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (pending.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.accentKeyBgColor.copy(alpha = 0.24f))
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "◌$pending",
                                    color = theme.accentKeyBgColor,
                                    fontSize = 13.sp,
                                    fontFamily = NotoSansMyanmar,
                                )
                            }
                        }

                        if (isPaoMode && layer == KeyboardLayer.ALPHA) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items(KeyboardLayouts.paoQuickPhrases) { phrase ->
                                    Box(
                                        modifier = Modifier
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(theme.accentKeyBgColor.copy(alpha = 0.20f))
                                            .border(0.75.dp, theme.accentKeyBgColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                            .clickable {
                                                onKeyFeedback()
                                                onCommitText("$phrase ")
                                            }
                                            .padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = phrase,
                                            color = theme.keyTextColor,
                                            fontSize = 12.sp,
                                            fontFamily = NotoSansMyanmar,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        if (settings.showNumberRow && layer == KeyboardLayer.ALPHA) {
                            val numRow = if (isBurmeseScript) KeyboardLayouts.numberRowMy else KeyboardLayouts.numberRowEn
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((34f * settings.keyboardHeightScale).dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                numRow.forEach { key ->
                                    KeyButton(
                                        spec = key,
                                        theme = theme,
                                        isMyanmarMode = isBurmeseScript,
                                        isPaoMode = isPaoMode,
                                        encoding = encoding,
                                        isShifted = false,
                                        fontScale = fontScale * 0.9f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onTap = {
                                            onKeyFeedback()
                                            if (settings.showKeyPopup) popupText = key.label
                                            onCommitText(key.output)
                                        },
                                    )
                                }
                            }
                        }

                        rows.forEachIndexed { rowIdx, row ->
                            val isMiddleAlphaRow = rowIdx == 1 && !isBurmeseScript && layer == KeyboardLayer.ALPHA
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(keyHeight)
                                    .padding(horizontal = if (isMiddleAlphaRow) 16.dp else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                row.forEach { key ->
                                    KeyButton(
                                        spec = key,
                                        theme = theme,
                                        isMyanmarMode = isBurmeseScript,
                                        isPaoMode = isPaoMode,
                                        encoding = encoding,
                                        isShifted = shifted,
                                        fontScale = fontScale,
                                        modifier = Modifier
                                            .weight(key.weight)
                                            .fillMaxHeight(),
                                        onTap = {
                                            onKeyFeedback()
                                            when (key.type) {
                                                KeyType.CHAR -> {
                                                    if (settings.showKeyPopup) popupText = key.label
                                                    val emitted = if (isBurmeseScript && layer == KeyboardLayer.ALPHA) {
                                                        composer.processInput(key.output, settings.typingOrder)
                                                    } else {
                                                        key.output
                                                    }
                                                    if (emitted.isNotEmpty()) {
                                                        emitConverted(emitted)
                                                    }
                                                    if (shifted) {
                                                        shifted = false
                                                    }
                                                }
                                                KeyType.SHIFT -> shifted = !shifted
                                                KeyType.BACKSPACE -> {
                                                    if (!composer.consumeBackspaceIfPending()) {
                                                        onBackspace()
                                                    }
                                                }
                                                KeyType.SYMBOLS -> {
                                                    layer = if (layer == KeyboardLayer.SYMBOLS_1) {
                                                        KeyboardLayer.SYMBOLS_2
                                                    } else {
                                                        KeyboardLayer.SYMBOLS_1
                                                    }
                                                }
                                                KeyType.ALPHA -> layer = KeyboardLayer.ALPHA
                                                KeyType.GLOBE -> onToggleLanguage()
                                                KeyType.SPACE -> {
                                                    val flushed = composer.processInput(" ", settings.typingOrder)
                                                    emitConverted(flushed)
                                                }
                                                KeyType.ENTER -> {
                                                    composer.reset()
                                                    onEnter()
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = popupText != null && settings.showKeyPopup,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 46.dp)
                    .shadow(8.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.accentKeyBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = popupText.orEmpty(),
                    color = theme.accentKeyTextColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isMyanmarMode) NotoSansMyanmar else PlusJakartaSans,
                )
            }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    bgColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun KeyButton(
    spec: KeySpec,
    theme: KeyboardThemePreset,
    isMyanmarMode: Boolean,
    isPaoMode: Boolean,
    encoding: MyanmarEncoding,
    isShifted: Boolean,
    fontScale: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val isAccent = spec.type == KeyType.ENTER || (spec.type == KeyType.SHIFT && isShifted)
    val isPaoTone = isPaoMode && (spec.output == "\uAA7B" || spec.output == "\u108F")
    val isSpecial = spec.type in listOf(KeyType.SHIFT, KeyType.BACKSPACE, KeyType.SYMBOLS, KeyType.ALPHA, KeyType.GLOBE)

    val bgColor = when {
        isAccent -> if (pressed) theme.accentKeyBgColor.copy(alpha = 0.82f) else theme.accentKeyBgColor
        isPaoTone -> if (pressed) theme.accentKeyBgColor.copy(alpha = 0.55f) else theme.accentKeyBgColor.copy(alpha = 0.28f)
        isSpecial -> if (pressed) theme.keyBgColor else theme.specialKeyBgColor
        else -> if (pressed) theme.accentKeyBgColor.copy(alpha = 0.35f) else theme.keyBgColor
    }
    val bevelColor = when {
        isAccent -> Color.Black.copy(alpha = 0.28f)
        else -> Color.Black.copy(alpha = 0.42f)
    }
    val fgColor = when {
        isAccent -> theme.accentKeyTextColor
        isSpecial -> theme.specialKeyTextColor
        else -> theme.keyTextColor
    }

    val shape = RoundedCornerShape(theme.keyCornerDp.dp)

    // Tactile dual-layer keycap with subtle bottom bevel shadow
    Box(
        modifier = modifier
            .clip(shape)
            .background(bevelColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (pressed) 0.5.dp else 2.2.dp)
                .clip(shape)
                .background(bgColor)
                .then(
                    if (isPaoTone) {
                        Modifier.border(1.dp, theme.accentKeyBgColor, shape)
                    } else if (theme.keyBorder != 0L && !isAccent) {
                        Modifier.border(0.75.dp, theme.keyBorderColor, shape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (!spec.hint.isNullOrEmpty() && spec.type == KeyType.CHAR) {
                Text(
                    text = spec.hint,
                    color = theme.hintTextColor,
                    fontSize = (9f * fontScale).sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 4.dp),
                )
            }

            when (spec.type) {
                KeyType.SHIFT -> Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Shift",
                    tint = fgColor,
                    modifier = Modifier.size(19.dp),
                )
                KeyType.BACKSPACE -> Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = fgColor,
                    modifier = Modifier.size(19.dp),
                )
                KeyType.GLOBE -> Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = "Switch language",
                    tint = if (isMyanmarMode) theme.accentKeyBgColor else fgColor,
                    modifier = Modifier.size(19.dp),
                )
                KeyType.ENTER -> Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                    contentDescription = "Enter",
                    tint = fgColor,
                    modifier = Modifier.size(20.dp),
                )
                KeyType.SPACE -> Text(
                    text = when {
                        isPaoMode -> "HT · ပအိုဝ်း"
                        isMyanmarMode -> if (encoding == MyanmarEncoding.ZAWGYI) "HT · မြန်မာ (ZG)" else "HT · မြန်မာ (Uni)"
                        else -> "HT · English"
                    },
                    color = fgColor.copy(alpha = 0.78f),
                    fontSize = (11.5f * fontScale).sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = if (isMyanmarMode) NotoSansMyanmar else PlusJakartaSans,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                KeyType.SYMBOLS, KeyType.ALPHA -> Text(
                    text = spec.label,
                    color = fgColor,
                    fontSize = (12.5f * fontScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (isMyanmarMode) NotoSansMyanmar else PlusJakartaSans,
                )
                KeyType.CHAR -> Text(
                    text = spec.label,
                    color = fgColor,
                    fontSize = ((if (isMyanmarMode) 17.5f else 19f) * fontScale).sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = if (isMyanmarMode) NotoSansMyanmar else PlusJakartaSans,
                    maxLines = 1,
                )
            }
        }
    }
}
