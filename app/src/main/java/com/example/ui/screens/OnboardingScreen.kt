package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.KeyboardSettings
import com.example.data.MyanmarLayout
import com.example.data.TypingOrder
import com.example.keyboard.HTKeyboardView
import com.example.keyboard.KeyboardLayouts
import com.example.ui.theme.NotoSansMyanmar
import com.example.util.ImeHelper

@Composable
fun OnboardingScreen(
    step: Int,
    settings: KeyboardSettings,
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    onSetStep: (Int) -> Unit,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onSelectMyanmarLayout: (MyanmarLayout) -> Unit,
    onSelectTypingOrder: (TypingOrder) -> Unit,
    onComplete: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    BackHandler(enabled = step > 0) {
        onSetStep(step - 1)
    }

    val isMy = settings.appLanguage == AppLanguage.MY

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        AnimatedContent(targetState = step, label = "onboarding_step") { current ->
            when (current) {
                0 -> LanguageChoiceStep(
                    onPick = { lang ->
                        onSelectAppLanguage(lang)
                        onSetStep(1)
                    }
                )
                1 -> EnableKeyboardStep(
                    isMy = isMy,
                    isImeEnabled = isImeEnabled,
                    onNext = { onSetStep(2) },
                )
                2 -> MyanmarLayoutStep(
                    isMy = isMy,
                    settings = settings,
                    onSelectLayout = onSelectMyanmarLayout,
                    onSelectOrder = onSelectTypingOrder,
                    onNext = { onSetStep(3) },
                    onKeepDefault = {
                        onSelectMyanmarLayout(MyanmarLayout.STANDARD)
                        onSelectTypingOrder(TypingOrder.PHONETIC)
                        onSetStep(3)
                    },
                )
                3 -> SwitchKeyboardStep(
                    isMy = isMy,
                    isImeSelected = isImeSelected,
                    onNext = { onSetStep(4) },
                )
                else -> ReadyToTypeStep(
                    isMy = isMy,
                    settings = settings,
                    onFinish = onComplete,
                    onOpenGuide = {
                        onComplete()
                        onOpenGuide()
                    },
                )
            }
        }
    }
}

@Composable
private fun StepProgressBar(stepNumber: Int, total: Int, isMy: Boolean) {
    val label = if (isMy) "အဆင့် $stepNumber / $total" else "Step $stepNumber / $total"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { idx ->
                val filled = idx < stepNumber
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                )
            }
        }
    }
}

@Composable
private fun LanguageChoiceStep(onPick: (AppLanguage) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Brand keycap trio emblem matching reference layout in HT Green & Charcoal
        Box(
            modifier = Modifier.size(width = 210.dp, height = 110.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .align(Alignment.CenterStart)
                    .rotate(-10f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Text("က", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = NotoSansMyanmar)
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .align(Alignment.CenterEnd)
                    .rotate(10f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Text("A", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .rotate(-4f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2DC83D), Color(0xFF1F9A2B))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text("HT", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "အက်ပ်ဘာသာစကား ရွေးပါ",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose the app language",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(32.dp))

        AppLanguage.entries.forEach { lang ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
                    .testTag("lang_card_${lang.code}")
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onPick(lang) },
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (lang == AppLanguage.MY) "က" else "A",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = NotoSansMyanmar,
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.nativeLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = lang.subLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "နောက်မှ ဆက်တင်များတွင် ပြောင်းနိုင်ပါသည်။\nYou can change this later in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EnableKeyboardStep(
    isMy: Boolean,
    isImeEnabled: Boolean,
    onNext: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
        StepProgressBar(stepNumber = 1, total = 4, isMy = isMy)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isMy) "HT Keyboard ကို ဖွင့်ပါ" else "Enable HT Keyboard",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isMy) "Android စနစ်တွင် HT Keyboard ကို ထည့်သွင်းပါ။" else "Turn on HT Keyboard in your Android input settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Visual illustration card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isMy) "စနစ်ကီးဘုတ် စာရင်း" else "On-screen keyboards",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("HT", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HT Keyboard", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = if (isImeEnabled) {
                                if (isMy) "ဖွင့်ထားပြီးပါပြီ" else "Enabled"
                            } else {
                                if (isMy) "ဖွင့်ရန် လိုအပ်သည်" else "Tap below to enable"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isImeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = isImeEnabled,
                        onCheckedChange = { ImeHelper.openInputMethodSettings(context) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        StepBullet(
            number = if (isMy) "၁" else "1",
            title = if (isMy) "Settings ကို ဖွင့်ပါ" else "Open Settings",
            subtitle = if (isMy) "ဖုန်းပေါ်ရှိ ကီးဘုတ်စာရင်းကို တွေ့ရပါမည်။" else "Your device keyboard list will appear.",
            highlight = false,
        )
        StepBullet(
            number = if (isMy) "၂" else "2",
            title = if (isMy) "HT Keyboard ကို ဖွင့်ပါ" else "Enable HT Keyboard",
            subtitle = if (isMy) "သတိပေးချက်ကို ဖတ်ပြီး OK နှိပ်ပါ။" else "Confirm the Android prompt to activate.",
            highlight = true,
        )
        StepBullet(
            number = if (isMy) "၃" else "3",
            title = if (isMy) "ဤနေရာသို့ ပြန်လာပါ" else "Return here",
            subtitle = if (isMy) "Back နှိပ်ပြီး HT Keyboard သို့ ပြန်ပါ။" else "Press back to continue setup.",
            highlight = false,
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { ImeHelper.openInputMethodSettings(context) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("open_ime_settings_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isMy) "Settings ဖွင့်ရန်" else "Open Settings",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
            onClick = onNext,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp)
                .testTag("skip_step1_button"),
        ) {
            Text(
                text = if (isImeEnabled) {
                    if (isMy) "ဆက်သွားရန်" else "Continue"
                } else {
                    if (isMy) "နောက်မှ လုပ်ပါမည်" else "I'll do this later"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MyanmarLayoutStep(
    isMy: Boolean,
    settings: KeyboardSettings,
    onSelectLayout: (MyanmarLayout) -> Unit,
    onSelectOrder: (TypingOrder) -> Unit,
    onNext: () -> Unit,
    onKeepDefault: () -> Unit,
) {
    var previewShifted by remember { mutableStateOf(false) }
    val previewRows = remember(settings.myanmarLayout, previewShifted) {
        KeyboardLayouts.myanmarRows(settings.myanmarLayout, previewShifted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        StepProgressBar(stepNumber = 2, total = 4, isMy = isMy)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isMy) "မြန်မာလက်ကွက်" else "Myanmar Layout",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isMy) "လက်ကွက်နှင့် စာရိုက်သည့် အစီအစဉ်ကို ရွေးပါ။" else "Choose your preferred layout and typing order.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MyanmarLayout.entries.forEach { layout ->
                        val active = layout == settings.myanmarLayout
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .clickable { onSelectLayout(layout) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = layout.label,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Text(
                    text = if (isMy) settings.myanmarLayout.descriptionMy else settings.myanmarLayout.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                // Key preview matrix
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    previewRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            row.forEach { spec ->
                                val isEnter = spec.type == com.example.keyboard.KeyType.ENTER
                                Box(
                                    modifier = Modifier
                                        .weight(spec.weight)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isEnter) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerHighest
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = when (spec.type) {
                                            com.example.keyboard.KeyType.SHIFT -> "⇧"
                                            com.example.keyboard.KeyType.SPACE -> "space"
                                            com.example.keyboard.KeyType.GLOBE -> "🌐"
                                            else -> spec.label
                                        },
                                        color = if (isEnter) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = if (spec.type == com.example.keyboard.KeyType.SPACE) 10.sp else 12.sp,
                                        fontFamily = NotoSansMyanmar,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                // Shift layer toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (!previewShifted) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent)
                            .clickable { previewShifted = false },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isMy) "စာလုံးများ" else "Letters",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (previewShifted) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent)
                            .clickable { previewShifted = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "Shift",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isMy) "စာရိုက်သည့် အစီအစဉ်" else "Typing Order",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column {
                TypingOrderRow(
                    title = if (isMy) TypingOrder.PHONETIC.labelMy else TypingOrder.PHONETIC.labelEn,
                    sequence = listOf("က", "ြ", "ေ"),
                    result = "ကြေ",
                    selected = settings.typingOrder == TypingOrder.PHONETIC,
                    onClick = { onSelectOrder(TypingOrder.PHONETIC) },
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                )
                TypingOrderRow(
                    title = if (isMy) TypingOrder.TYPEWRITER.labelMy else TypingOrder.TYPEWRITER.labelEn,
                    sequence = listOf("ေ", "ြ", "က"),
                    result = "ကြေ",
                    selected = settings.typingOrder == TypingOrder.TYPEWRITER,
                    onClick = { onSelectOrder(TypingOrder.TYPEWRITER) },
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("layout_continue_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(
                text = if (isMy) "ဆက်လုပ်ရန်" else "Continue",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        TextButton(
            onClick = onKeepDefault,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp),
        ) {
            Text(
                text = if (isMy) "မူလအတိုင်း ထားရန်" else "Keep default",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TypingOrderRow(
    title: String,
    sequence: List<String>,
    result: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            sequence.forEach { glyph ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(glyph, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = NotoSansMyanmar)
                }
            }
            Text("=", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(result, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontFamily = NotoSansMyanmar)
            }
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
        )
    }
}

@Composable
private fun SwitchKeyboardStep(
    isMy: Boolean,
    isImeSelected: Boolean,
    onNext: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
        StepProgressBar(stepNumber = 3, total = 4, isMy = isMy)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isMy) "HT Keyboard သို့ ပြောင်းပါ" else "Switch to HT Keyboard",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isMy) "ဖွင့်ပြီးပါပြီ။ ယခု ကီးဘုတ်အဖြစ် ရွေးချယ်ပါ။" else "Select HT Keyboard as your active input method.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(28.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isImeSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Keyboard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Text(
                    text = if (isImeSelected) {
                        if (isMy) "HT Keyboard အသုံးပြုနေပါပြီ!" else "HT Keyboard is active!"
                    } else {
                        if (isMy) "ကီးဘုတ် ရွေးချယ်မှုကို ဖွင့်ပါ" else "Open keyboard picker"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        StepBullet(
            number = if (isMy) "၁" else "1",
            title = if (isMy) "“ကီးဘုတ် ရွေးရန်” ကို နှိပ်ပါ" else "Tap “Select Keyboard”",
            subtitle = if (isMy) "ဖွင့်ထားသော ကီးဘုတ်စာရင်း ပေါ်လာပါမည်။" else "Your enabled keyboards will pop up.",
            highlight = false,
        )
        StepBullet(
            number = if (isMy) "၂" else "2",
            title = if (isMy) "HT Keyboard ကို ရွေးပါ" else "Choose HT Keyboard",
            subtitle = if (isMy) "စာရိုက်ရန် အဆင်သင့် ဖြစ်ပါပြီ။" else "Then tap Continue to test typing.",
            highlight = true,
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { ImeHelper.showInputMethodPicker(context) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("select_ime_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isMy) "ကီးဘုတ် ရွေးရန်" else "Select Keyboard",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
            onClick = onNext,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp)
                .testTag("step3_continue_button"),
        ) {
            Text(
                text = if (isImeSelected) {
                    if (isMy) "ဆက်သွားရန်" else "Continue"
                } else {
                    if (isMy) "နောက်မှ လုပ်ပါမည်" else "Continue to preview"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReadyToTypeStep(
    isMy: Boolean,
    settings: KeyboardSettings,
    onFinish: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    var testText by remember { mutableStateOf("") }
    var isMyanmarMode by remember { mutableStateOf(isMy) }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StepProgressBar(stepNumber = 4, total = 4, isMy = isMy)
            Spacer(modifier = Modifier.height(22.dp))

            // Emerald check keycap emblem
            Box(
                modifier = Modifier.size(width = 160.dp, height = 84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .rotate(-8f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("က", color = Color.White, fontFamily = NotoSansMyanmar, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterEnd)
                        .rotate(8f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("ခ", color = Color.White, fontFamily = NotoSansMyanmar, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(4.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isMy) "အားလုံး အသင့်ဖြစ်ပါပြီ" else "You're all set!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isMy) "အောက်တွင် HT Keyboard ဖြင့် စမ်းရိုက်ကြည့်ပါ။" else "Try typing below with your new HT Keyboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = testText.ifEmpty {
                        if (isMy) "တစ်ခုခု ရိုက်ကြည့်ပါ" else "Type something here..."
                    },
                    color = if (testText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("get_started_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isMy) "စတင်ရန်" else "Get Started",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            TextButton(
                onClick = onOpenGuide,
                modifier = Modifier.height(44.dp),
            ) {
                Text(
                    text = if (isMy) "စာရိုက်နည်း လမ်းညွှန် ကြည့်ရန်" else "View typing guide",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Embedded live interactive HT Keyboard preview matching Step 4 screenshot!
        HTKeyboardView(
            settings = settings,
            isMyanmarMode = isMyanmarMode,
            showHideButton = false,
            onCommitText = { testText += it },
            onBackspace = { if (testText.isNotEmpty()) testText = testText.dropLast(1) },
            onEnter = { testText += "\n" },
            onToggleLanguage = { isMyanmarMode = !isMyanmarMode },
        )
    }
}

@Composable
private fun StepBullet(
    number: String,
    title: String,
    subtitle: String,
    highlight: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (highlight) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                color = if (highlight) Color.White else MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
