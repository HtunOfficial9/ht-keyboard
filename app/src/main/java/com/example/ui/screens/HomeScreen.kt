package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quickreply
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.InputScriptMode
import com.example.data.KeyboardSettings
import com.example.data.MyanmarEncoding
import com.example.data.TextShortcut
import com.example.keyboard.HTKeyboardView
import com.example.keyboard.MyanmarEncodingConverter
import com.example.ui.SpellCheckUiState
import com.example.ui.theme.NotoSansMyanmar
import com.example.util.ImeHelper

@Composable
fun HomeScreen(
    settings: KeyboardSettings,
    shortcuts: List<TextShortcut>,
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    playgroundText: String,
    spellCheckState: SpellCheckUiState,
    onPlaygroundChange: (String) -> Unit,
    onConvertEncoding: (MyanmarEncoding) -> Unit,
    onRunSpellCheck: () -> Unit,
    onApplySpellFix: (String) -> Unit,
    onDismissSpellCheck: () -> Unit,
    onOpenVoiceAi: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenLanguages: () -> Unit,
    onOpenShortcuts: () -> Unit,
    onRestartSetup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isMy = settings.appLanguage == AppLanguage.MY
    var showEmbeddedKeyboard by remember { mutableStateOf(true) }
    var activeScript by remember {
        mutableStateOf(
            when {
                settings.enablePao -> InputScriptMode.PAO
                settings.enableMyanmar && settings.myanmarEncoding == MyanmarEncoding.ZAWGYI -> InputScriptMode.MYANMAR_ZAWGYI
                settings.enableMyanmar -> InputScriptMode.MYANMAR_UNICODE
                else -> InputScriptMode.ENGLISH
            }
        )
    }
    val isPaoMode = activeScript == InputScriptMode.PAO
    val isMyanmarMode = activeScript == InputScriptMode.MYANMAR_UNICODE || activeScript == InputScriptMode.MYANMAR_ZAWGYI

    fun cycleLanguage() {
        val enabled = buildList {
            if (settings.enablePao) add(InputScriptMode.PAO)
            if (settings.enableMyanmar) {
                add(
                    if (settings.myanmarEncoding == MyanmarEncoding.ZAWGYI) InputScriptMode.MYANMAR_ZAWGYI
                    else InputScriptMode.MYANMAR_UNICODE
                )
            }
            if (settings.enableEnglish) add(InputScriptMode.ENGLISH)
        }.ifEmpty { listOf(InputScriptMode.PAO, InputScriptMode.MYANMAR_UNICODE, InputScriptMode.ENGLISH) }
        val currentIdx = enabled.indexOfFirst {
            if (it == InputScriptMode.MYANMAR_UNICODE || it == InputScriptMode.MYANMAR_ZAWGYI) isMyanmarMode
            else it == activeScript
        }
        activeScript = enabled[(currentIdx + 1) % enabled.size]
    }

    val clipText = remember(showEmbeddedKeyboard) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val c = cm?.primaryClip
        if (c != null && c.itemCount > 0) c.getItemAt(0).coerceToText(context)?.toString() else null
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF2DC83D), Color(0xFF1F9A2B))
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("HT", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HT Keyboard",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isMy) "မြန်မာ (Uni/ZG) · အင်္ဂလိပ် · ပအိုဝ်း AI" else "MM (Uni/ZG) · EN · Pa'O AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isImeSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        .clickable { onRestartSetup() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = if (isImeSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Keyboard,
                            contentDescription = null,
                            tint = if (isImeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (isImeSelected) (if (isMy) "ဖွင့်ထား" else "Active") else (if (isMy) "တပ်ဆင်ရန်" else "Setup"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isImeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Compact activation card if IME not set
            if (!isImeEnabled || !isImeSelected) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!isImeEnabled) {
                            Button(
                                onClick = { ImeHelper.openInputMethodSettings(context) },
                                modifier = Modifier.weight(1f).height(44.dp).testTag("home_enable_ime_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isMy) "ဖွင့်ရန်" else "Enable")
                            }
                        }
                        OutlinedButton(
                            onClick = { ImeHelper.showInputMethodPicker(context) },
                            modifier = Modifier.weight(1f).height(44.dp).testTag("home_switch_ime_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isMy) "ကီးဘုတ်ပြောင်း" else "Switch")
                        }
                    }
                }
            }

            // Circular Green / Charcoal Quick Action Strip (directly inspired by user's color reference!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CircularQuickAction(
                    icon = Icons.Rounded.Mic,
                    label = if (isMy) "ပအိုဝ်း AI" else "Pa'O AI",
                    isGreen = true,
                    onClick = onOpenVoiceAi,
                )
                CircularQuickAction(
                    icon = Icons.Rounded.Spellcheck,
                    label = if (isMy) "စာလုံးစစ်" else "Spell Check",
                    isGreen = false,
                    onClick = onRunSpellCheck,
                )
                CircularQuickAction(
                    icon = Icons.Rounded.Palette,
                    label = if (isMy) "အပြင်အဆင်" else "Themes",
                    isGreen = true,
                    onClick = onOpenThemes,
                )
                CircularQuickAction(
                    icon = Icons.Rounded.Quickreply,
                    label = if (isMy) "အမြန်စာစု" else "Shortcuts",
                    isGreen = false,
                    onClick = onOpenShortcuts,
                )
            }

            // 4-Way Script & Encoding Switcher: Pa'O | MM Uni | MM Zawgyi | EN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ScriptSegmentPill(
                    label = if (isMy) "ပအိုဝ်း" else "Pa'O",
                    selected = activeScript == InputScriptMode.PAO,
                    modifier = Modifier.weight(1.05f).testTag("mode_pao"),
                    onClick = { activeScript = InputScriptMode.PAO },
                )
                ScriptSegmentPill(
                    label = if (isMy) "မြန်မာ·Uni" else "MM·Uni",
                    selected = activeScript == InputScriptMode.MYANMAR_UNICODE,
                    modifier = Modifier.weight(1.15f).testTag("mode_mm_uni"),
                    onClick = {
                        activeScript = InputScriptMode.MYANMAR_UNICODE
                        onConvertEncoding(MyanmarEncoding.UNICODE)
                    },
                )
                ScriptSegmentPill(
                    label = if (isMy) "မြန်မာ·ZG" else "MM·ZG",
                    selected = activeScript == InputScriptMode.MYANMAR_ZAWGYI,
                    modifier = Modifier.weight(1.1f).testTag("mode_mm_zg"),
                    onClick = {
                        activeScript = InputScriptMode.MYANMAR_ZAWGYI
                        onConvertEncoding(MyanmarEncoding.ZAWGYI)
                    },
                )
                ScriptSegmentPill(
                    label = "EN",
                    selected = activeScript == InputScriptMode.ENGLISH,
                    modifier = Modifier.weight(0.75f).testTag("mode_en"),
                    onClick = { activeScript = InputScriptMode.ENGLISH },
                )
            }

            // Playground Input + Inline Spell-Check Trigger
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEmbeddedKeyboard = true }
                    .testTag("playground_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = when (activeScript) {
                                InputScriptMode.PAO -> if (isMy) "ပအိုဝ်း (${settings.paoDialect.labelMy})" else "Pa'O Unicode · ${settings.paoDialect.labelEn}"
                                InputScriptMode.ENGLISH -> if (isMy) "အင်္ဂလိပ် စာရိုက်နေသည်" else "Typing in English"
                                InputScriptMode.MYANMAR_ZAWGYI -> if (isMy) "ဇော်ဂျီဖြင့် စာရိုက်နေသည်" else "Typing in Zawgyi"
                                InputScriptMode.MYANMAR_UNICODE -> if (isMy) "ယူနီကုဒ်ဖြင့် စာရိုက်နေသည်" else "Typing in Unicode"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).clickable { onOpenLanguages() },
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (playgroundText.isNotEmpty()) {
                                IconButton(onClick = { onPlaygroundChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Clear text",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("run_spellcheck_button")
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { onRunSpellCheck() }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Spellcheck, contentDescription = "Spell Check", tint = Color.White, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = if (isMy) "စာလုံးစစ်" else "Check",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(
                                width = 1.dp,
                                color = if (showEmbeddedKeyboard) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        Text(
                            text = playgroundText.ifEmpty {
                                if (isMy) "ဒီနေရာတွင် စမ်းရိုက်ပါ သို့မဟုတ် ပအိုဝ်း AI အသံမှ ထည့်ပါ..." else "Type here or insert from Pa'O AI Voice..."
                            },
                            color = if (playgroundText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = NotoSansMyanmar,
                        )
                    }
                }
            }

            // AI Spell Check Feedback Card
            AnimatedVisibility(visible = spellCheckState !is SpellCheckUiState.Idle) {
                SpellCheckResultCard(
                    state = spellCheckState,
                    isMy = isMy,
                    onApply = onApplySpellFix,
                    onDismiss = onDismissSpellCheck,
                )
            }
        }

        AnimatedVisibility(visible = showEmbeddedKeyboard) {
            HTKeyboardView(
                settings = settings,
                isMyanmarMode = isMyanmarMode,
                isPaoMode = isPaoMode,
                shortcuts = shortcuts,
                clipboardText = clipText,
                onCommitText = { text ->
                    if (text == " ") {
                        val token = playgroundText.substringAfterLast(' ').substringAfterLast('\n')
                        val matched = shortcuts.firstOrNull { it.trigger.equals(token, ignoreCase = true) }
                        if (matched != null && token.isNotEmpty()) {
                            val expanded = if (!isPaoMode && isMyanmarMode && settings.myanmarEncoding == MyanmarEncoding.ZAWGYI) {
                                MyanmarEncodingConverter.unicodeToZawgyi(matched.expansion)
                            } else {
                                matched.expansion
                            }
                            onPlaygroundChange(playgroundText.dropLast(token.length) + expanded + " ")
                            return@HTKeyboardView
                        }
                    }
                    onPlaygroundChange(playgroundText + text)
                },
                onBackspace = {
                    if (playgroundText.isNotEmpty()) onPlaygroundChange(playgroundText.dropLast(1))
                },
                onEnter = { onPlaygroundChange(playgroundText + "\n") },
                onToggleLanguage = { cycleLanguage() },
                onToggleEncoding = {
                    val next = if (settings.myanmarEncoding == MyanmarEncoding.UNICODE) {
                        MyanmarEncoding.ZAWGYI
                    } else {
                        MyanmarEncoding.UNICODE
                    }
                    if (!isPaoMode) {
                        activeScript = if (next == MyanmarEncoding.ZAWGYI) {
                            InputScriptMode.MYANMAR_ZAWGYI
                        } else {
                            InputScriptMode.MYANMAR_UNICODE
                        }
                    }
                    onConvertEncoding(next)
                },
                onTriggerSpellCheck = onRunSpellCheck,
                onToggleVoice = onOpenVoiceAi,
                onHideKeyboard = { showEmbeddedKeyboard = false },
                onOpenThemeApp = onOpenThemes,
                onOpenTranslate = onOpenTranslate,
            )
        }
    }
}

@Composable
private fun ScriptSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SpellCheckResultCard(
    state: SpellCheckUiState,
    isMy: Boolean,
    onApply: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (state is SpellCheckUiState.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp),
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        when (state) {
            SpellCheckUiState.Idle -> Unit
            SpellCheckUiState.Loading -> Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (isMy) "AI ဖြင့် စာလုံးပေါင်းနှင့် သဒ္ဒါ စစ်ဆေးနေပါသည်..." else "Checking spelling and grammar...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            is SpellCheckUiState.Error -> Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss", modifier = Modifier.size(18.dp))
                }
            }
            is SpellCheckUiState.Success -> {
                val res = state.result
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (res.hasChanges) Icons.Rounded.AutoFixHigh else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = res.summary.ifBlank {
                                if (res.hasChanges) {
                                    if (isMy) "ပြင်ဆင်ရန် အကြံပြုချက်များ တွေ့ရှိပါသည်" else "Suggestions found"
                                } else {
                                    if (isMy) "စာလုံးပေါင်း မှန်ကန်ပါသည်" else "Looks great! No issues found."
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", modifier = Modifier.size(18.dp))
                        }
                    }

                    res.issues.take(4).forEach { issue ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${issue.original}  →  ${issue.suggestion}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontFamily = NotoSansMyanmar,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (issue.reason.isNotBlank()) {
                                    Text(
                                        text = issue.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    if (res.hasChanges) {
                        Button(
                            onClick = { onApply(res.correctedText) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Text(if (isMy) "ပြင်ဆင်ချက်များ အသုံးပြုရန်" else "Apply Corrections")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularQuickAction(
    icon: ImageVector,
    label: String,
    isGreen: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    if (isGreen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
    }
}
