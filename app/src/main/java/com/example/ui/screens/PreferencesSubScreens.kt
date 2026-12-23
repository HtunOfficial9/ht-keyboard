package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.KeyboardSettings
import com.example.ui.theme.NotoSansMyanmar

@Composable
fun AppearanceScreen(
    settings: KeyboardSettings,
    onToggleNumberRow: (Boolean) -> Unit,
    onToggleKeyPopup: (Boolean) -> Unit,
    onHeightChange: (Float) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "ပုံပန်းသဏ္ဌာန်" else "Appearance",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToggleRow(
                        label = if (isMy) "နံပါတ်တန်း ပြသရန်" else "Show number row",
                        checked = settings.showNumberRow,
                        onCheckedChange = onToggleNumberRow,
                    )
                    ToggleRow(
                        label = if (isMy) "ခလုတ်နှိပ်လျှင် စာလုံးကြီးပြရန်" else "Key press popup",
                        checked = settings.showKeyPopup,
                        onCheckedChange = onToggleKeyPopup,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isMy) "ကီးဘုတ် အမြင့် (${(settings.keyboardHeightScale * 100).toInt()}%)" else "Keyboard height (${(settings.keyboardHeightScale * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = settings.keyboardHeightScale,
                        onValueChange = onHeightChange,
                        valueRange = 0.85f..1.25f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isMy) "ခလုတ်စာလုံး အရွယ်အစား (${(settings.keyFontScale * 100).toInt()}%)" else "Key font size (${(settings.keyFontScale * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = settings.keyFontScale,
                        onValueChange = onFontScaleChange,
                        valueRange = 0.85f..1.20f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun HapticsScreen(
    settings: KeyboardSettings,
    onToggleHaptic: (Boolean) -> Unit,
    onStrengthChange: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "ကီးဘုတ် ထိတွေ့မှု" else "Sound & Haptics",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToggleRow(
                        label = if (isMy) "ခလုတ်နှိပ်လျှင် တုန်ခါမှု" else "Vibrate on keypress",
                        checked = settings.hapticEnabled,
                        onCheckedChange = onToggleHaptic,
                    )
                    if (settings.hapticEnabled) {
                        Text(
                            text = if (isMy) "တုန်ခါမှု ပြင်းအား (${(settings.hapticStrength * 100).toInt()}%)" else "Vibration strength (${(settings.hapticStrength * 100).toInt()}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Slider(
                            value = settings.hapticStrength,
                            onValueChange = onStrengthChange,
                            valueRange = 0.1f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                    ToggleRow(
                        label = if (isMy) "ခလုတ်နှိပ်သံ" else "Sound on keypress",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                    )
                }
            }
        }
    }
}

@Composable
fun TypingPrefsScreen(
    settings: KeyboardSettings,
    onToggleAutoCap: (Boolean) -> Unit,
    onToggleDoubleSpace: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "စာရိုက်ခြင်း" else "Typing",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 8.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToggleRow(
                        label = if (isMy) "အလိုအလျောက် စာလုံးကြီး" else "Auto-capitalization",
                        checked = settings.autoCapitalize,
                        onCheckedChange = onToggleAutoCap,
                    )
                    ToggleRow(
                        label = if (isMy) "Space နှစ်ချက်နှိပ်လျှင် အစက်ထည့်ရန်" else "Double-space period",
                        checked = settings.doubleSpacePeriod,
                        onCheckedChange = onToggleDoubleSpace,
                    )
                }
            }
        }
    }
}

@Composable
fun AppThemeScreen(
    settings: KeyboardSettings,
    onSelectMode: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY
    val options = listOf(
        "dark" to (if (isMy) "အမှောင် (HT Green)" else "Dark (HT Green)"),
        "light" to (if (isMy) "အလင်း" else "Light"),
        "system" to (if (isMy) "စနစ်အတိုင်း" else "System default"),
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "အက်ပ် ပုံပန်းသဏ္ဌာန်" else "App Theme",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 8.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column {
                    options.forEach { (id, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectMode(id) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            RadioButton(
                                selected = settings.appThemeMode == id,
                                onClick = { onSelectMode(id) },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLanguageScreen(
    settings: KeyboardSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "အက်ပ် ဘာသာစကား" else "App Language",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = lang.subLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            RadioButton(
                                selected = settings.appLanguage == lang,
                                onClick = { onSelectLanguage(lang) },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
            Text(
                text = if (isMy) "အက်ပ်နှင့် ကီးဘုတ်၏ ဆက်တင်စာသားများ ချက်ချင်းပြောင်းလဲပါမည်။" else "App interface language updates immediately across all screens.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
fun TypingGuideScreen(
    settings: KeyboardSettings,
    onRestartSetup: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "စာရိုက်နည်း လမ်းညွှန်" else "Typing Guide",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GuideExampleCard(
                title = if (isMy) "အသံထွက်အတိုင်း (Phonetic Order)" else "Phonetic Order",
                desc = if (isMy) "ဗျည်းကို အရင်ရိုက်ပြီးမှ သရ/ဗျည်းတွဲများ ရိုက်ပါ။" else "Type consonant first, then medial and vowel signs.",
                example = "က + ြ + ေ = ကြေ",
            )
            GuideExampleCard(
                title = if (isMy) "လက်နှိပ်စက်အတိုင်း (Typewriter Order)" else "Typewriter Order",
                desc = if (isMy) "သဝေထိုး (ေ) ကို ရှေ့မှရိုက်လျှင် ယူနီကုဒ် အစီအစဉ်အတိုင်း အလိုအလျောက် ပြင်ပေးပါသည်။" else "Type ေ before the consonant; HT Keyboard reorders automatically into valid Unicode.",
                example = "ေ + ြ + က = ကြေ",
            )
            GuideExampleCard(
                title = if (isMy) "အမြန်စာစု (Text Shortcuts)" else "Text Shortcuts",
                desc = if (isMy) "mgl ရိုက်ပြီး Space နှိပ်လျှင် မင်္ဂလာပါ ဟု အလိုအလျောက် ပြောင်းပေးပါသည်။" else "Type a shortcut trigger like mgl then Space to expand instantly.",
                example = "mgl + space = မင်္ဂလာပါ",
            )

            OutlinedButton(
                onClick = {
                    onBack()
                    onRestartSetup()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(if (isMy) "ကနဦးတပ်ဆင်မှု ပြန်ဖွင့်ရန်" else "Replay Setup Wizard")
            }
        }
    }
}

@Composable
private fun GuideExampleCard(title: String, desc: String, example: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = example,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = NotoSansMyanmar,
                )
            }
        }
    }
}

@Composable
fun AboutScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "HT Keyboard အကြောင်း" else "About",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF24B232).copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.surfaceContainer,
                                )
                            )
                        )
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF24B232)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("HT", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("HT Keyboard", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = if (isMy) "မြန်မာယူနီကုဒ်နှင့် အင်္ဂလိပ် စမတ်ကီးဘုတ်" else "Smart Myanmar Unicode & English Keyboard",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = if (isMy) "ဗားရှင်း 1.1.0" else "Version 1.1.0",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Pa'O Dedication Message & Contacts
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "ပအိုဝ်ႏမူႏခိုခွန်နင်ꩻသီးဖုံႏသြ လွောင်ႏဗူႏအဝ်ႏမꩻ ဖေႏကတွိုႏကဝ်ႏထွန်ႏထျꩻနဝ်ꩻ လွောင်ႏဗူႏခန်းဝင်ꩻကရိုꩻနဝ်ꩻ ခွေသွဥ်း {HKUN AYE HTUN} ဖစ်လဝ်းဟွိုန်ဗာႏ ပအိုဝ်ႏမူႏခိုခွန်နင်ꩻသီးဖုံႏသြ",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mailto:htunofficial9@gmail.com"))
                                try { context.startActivity(intent) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Email", fontSize = 12.sp, fontFamily = NotoSansMyanmar)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1G3sTE4L59/"))
                                try { context.startActivity(intent) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Text("Facebook", fontSize = 12.sp, fontFamily = NotoSansMyanmar, color = Color.White)
                        }
                    }
                }
            }

            // APK Share & Update Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "HT Keyboard v1.1.0")
                            putExtra(Intent.EXTRA_TEXT, "HT Keyboard v1.1.0 (Pa'O & Myanmar Keyboard) - Download: https://github.com/htunofficial9/HT-Keyboard/releases")
                        }
                        try { context.startActivity(Intent.createChooser(shareIntent, "Share APK")) } catch (_: Exception) {}
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isMy) "APK ရှဲရန်" else "Share APK", fontFamily = NotoSansMyanmar)
                }

                Button(
                    onClick = {
                        val updateIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/htunofficial9/HT-Keyboard/releases"))
                        try { context.startActivity(updateIntent) } catch (_: Exception) {}
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isMy) "Update စစ်ဆေးရန်" else "Check Update", fontFamily = NotoSansMyanmar)
                }
            }

            // Privacy Policy Button
            OutlinedButton(
                onClick = onOpenPrivacy,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isMy) "ကိုယ်ရေးလုံခြုံမှု မူဝါဒ (Privacy Policy)" else "Privacy Policy", fontFamily = NotoSansMyanmar)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = if (isMy) "ကိုယ်ရေးလုံခြုံမှု မူဝါဒ" else "Privacy First",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = NotoSansMyanmar,
                        )
                        Text(
                            text = if (isMy) "သင့်စာရိုက်မှုနှင့် အမြန်စာစုများသည် သင့်ဖုန်းအတွင်း၌သာ လုံခြုံစွာ သိမ်းဆည်းထားပါသည်။" else "Your typing, themes, and shortcuts stay strictly on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = NotoSansMyanmar,
                        )
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(if (isMy) "ပြန်သွားရန်" else "Done", fontFamily = NotoSansMyanmar)
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val isMy = settings.appLanguage == AppLanguage.MY
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = if (isMy) "ကိုယ်ရေးလုံခြုံမှု မူဝါဒ" else "Privacy Policy",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = if (isMy) "HT Keyboard ကိုယ်ရေးလုံခြုံမှု မူဝါဒ (Privacy Policy)" else "HT Keyboard Privacy Policy",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "ပအိုဝ်ႏမူႏခိုခွန်နင်ꩻသီးဖုံႏသြ... HT Keyboard ၏ အဓိက ရည်ရွယ်ချက်မှာ ပအိုဝ်ႏနှင့် မြန်မာတိုင်းရင်းသားများအတွက် အသံသွင်းပြီးနောက် ရှည်လျားစွာ လက်ဖြင့် နှောက်နှောင် စာရိုက်စရာ မလိုဘဲ AI ဖြင့် အလိုအလျောက် တိကျစွာ စာသားပြောင်းပေးနိုင်ရန် (Voice-to-Text Studio) ဖြစ်ပါသည်။",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 26.sp,
                    )
                    Text(
                        text = if (isMy) "၁။ အသံအချက်အလက်များနှင့် လုံခြုံမှု\n- သင်အသံသွင်းသော အသံဖိုင်များကို AI မှ စာသားပြောင်းလဲရန်အတွက်သာ ယာယီအသုံးပြုပြီး သင့်ကိုယ်ရေးလုံခြုံမှုနှင့် လျှို့ဝှက်ချက်များကို အမြင့်ဆုံး ထိန်းသိမ်းပေးပါသည်။\n- သင်၏ စာရိုက်မှတ်တမ်းများ၊ အမြန်စာစုများနှင့် ကိုယ်ရေးအချက်အလက်များသည် သင့်ဖုန်းအတွင်း၌သာ လုံခြုံစွာ သိမ်းဆည်းထားပြီး ပြင်ပသို့ ပေါက်ကြားခြင်း မရှိပါ။"
                        else "1. Voice Data & Security\n- Voice recordings are processed securely to transcribe speech into text, saving you from manual typing.\n- Your typing history and personal data stay strictly on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp,
                    )
                    Text(
                        text = if (isMy) "၂။ ဆက်သွယ်ရန်နှင့် ပံ့ပိုးမှု\nအကြံပြုချက်များရှိပါက အောက်ပါလင့်ခ်များမှတစ်ဆင့် ဆက်သွယ်နိုင်ပါသည်-"
                        else "2. Contact & Support\nFor any inquiries or feedback, please contact us via:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mailto:htunofficial9@gmail.com"))
                                try { context.startActivity(intent) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Gmail", fontSize = 12.sp, fontFamily = NotoSansMyanmar)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1G3sTE4L59/"))
                                try { context.startActivity(intent) } catch (_: Exception) {}
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Text("Facebook", fontSize = 12.sp, fontFamily = NotoSansMyanmar, color = Color.White)
                        }
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(if (isMy) "နားလည်ပါပြီ" else "Understood", fontFamily = NotoSansMyanmar)
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
        )
    }
}
