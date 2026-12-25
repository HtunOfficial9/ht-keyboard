package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quickreply
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.KeyboardSettings
import com.example.ui.SubScreen

@Composable
fun SettingsScreen(
    settings: KeyboardSettings,
    shortcutCount: Int,
    onOpenSubScreen: (SubScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isMy = settings.appLanguage == AppLanguage.MY

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text(
                    text = if (isMy) "စိတ်ကြိုက်ပြင်ဆင်မှု" else "Preferences",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isMy) "ဆက်တင်များ" else "Settings",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isMy) "HT Keyboard ၏ စာရိုက်မှုနှင့် အလေ့အထများကို ပြင်ဆင်ပါ။" else "Customize HT Keyboard typing, layout, and feedback.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Voice Typing section
        item {
            SettingsGroup(title = if (isMy) "အသံနှင့် ကိရိယာများ" else "Voice & Tools") {
                SettingsRow(
                    icon = Icons.Rounded.GraphicEq,
                    iconBgGreen = true,
                    title = if (isMy) "အသံဖြင့် စာရိုက်ခြင်း" else "Voice Typing",
                    subtitle = if (isMy) "Android စကားပြောစနစ်ဖြင့် စာရိုက်ရန်" else "Dictate text in Burmese or English",
                    tag = "settings_voice",
                    onClick = { onOpenSubScreen(SubScreen.VOICE) },
                )
            }
        }

        // Keyboard section
        item {
            SettingsGroup(title = if (isMy) "ကီးဘုတ်များ" else "Keyboard") {
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    iconBgGreen = false,
                    title = if (isMy) "ဘာသာစကားများ စီမံရန်" else "Languages & Layouts",
                    subtitle = buildString {
                        if (isMy) {
                            append("မြန်မာ (${settings.myanmarEncoding.shortLabel} · ${settings.myanmarLayout.labelMy})")
                            if (settings.enablePao) append(" · ပအိုဝ်း")
                            if (settings.enableEnglish) append(" · အင်္ဂလိပ်")
                        } else {
                            append("Myanmar (${settings.myanmarEncoding.shortLabel} · ${settings.myanmarLayout.label})")
                            if (settings.enablePao) append(" · Pa'O")
                            if (settings.enableEnglish) append(" · English")
                        }
                    },
                    tag = "settings_languages",
                    onClick = { onOpenSubScreen(SubScreen.LANGUAGES) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.DashboardCustomize,
                    iconBgGreen = true,
                    title = if (isMy) "တူးလ်ဘား ခလုတ်များ" else "Toolbar Shortcuts",
                    subtitle = if (isMy) "ကိရိယာ ${settings.activeToolbarTools.size} ခု ရွေးထားသည်" else "${settings.activeToolbarTools.size} quick tools active",
                    tag = "settings_toolbar",
                    onClick = { onOpenSubScreen(SubScreen.TOOLBAR) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Quickreply,
                    iconBgGreen = false,
                    title = if (isMy) "အမြန် စာစုများ" else "Text Shortcuts",
                    subtitle = if (isMy) "သိမ်းထားသော စာစု $shortcutCount ခု" else "$shortcutCount saved shortcuts",
                    tag = "settings_shortcuts",
                    onClick = { onOpenSubScreen(SubScreen.SHORTCUTS) },
                )
            }
        }

        // Preferences section
        item {
            SettingsGroup(title = if (isMy) "စိတ်ကြိုက် ရွေးချယ်မှုများ" else "Personalization") {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    iconBgGreen = true,
                    title = if (isMy) "ပုံပန်းသဏ္ဌာန်" else "Appearance",
                    subtitle = if (isMy) "အမြင့် ${(settings.keyboardHeightScale * 100).toInt()}% · နံပါတ်တန်း" else "Height ${(settings.keyboardHeightScale * 100).toInt()}% · Number row",
                    tag = "settings_appearance",
                    onClick = { onOpenSubScreen(SubScreen.APPEARANCE) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Vibration,
                    iconBgGreen = false,
                    title = if (isMy) "ကီးဘုတ် ထိတွေ့မှု" else "Sound & Haptics",
                    subtitle = if (settings.hapticEnabled) {
                        if (isMy) "တုန်ခါမှု ဖွင့်ထားသည်" else "Vibration enabled"
                    } else {
                        if (isMy) "တုန်ခါမှု ပိတ်ထားသည်" else "Vibration off"
                    },
                    tag = "settings_haptics",
                    onClick = { onOpenSubScreen(SubScreen.HAPTICS) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Keyboard,
                    iconBgGreen = true,
                    title = if (isMy) "စာရိုက်ခြင်း" else "Typing",
                    subtitle = if (isMy) "အလိုအလျောက် စာလုံးကြီး · စာလုံးပေါင်း" else "Auto-capitalize & double-space period",
                    tag = "settings_typing",
                    onClick = { onOpenSubScreen(SubScreen.TYPING) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.ColorLens,
                    iconBgGreen = false,
                    title = if (isMy) "အက်ပ် ပုံပန်းသဏ္ဌာန်" else "App Theme",
                    subtitle = when (settings.appThemeMode) {
                        "light" -> if (isMy) "အလင်း" else "Light"
                        "system" -> if (isMy) "စနစ်အတိုင်း" else "System"
                        else -> if (isMy) "အမှောင် (HT Green)" else "Dark (HT Green)"
                    },
                    tag = "settings_app_theme",
                    onClick = { onOpenSubScreen(SubScreen.APP_THEME) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Translate,
                    iconBgGreen = true,
                    title = if (isMy) "အက်ပ် ဘာသာစကား" else "App Language",
                    subtitle = settings.appLanguage.nativeLabel,
                    tag = "settings_app_language",
                    onClick = { onOpenSubScreen(SubScreen.APP_LANGUAGE) },
                )
            }
        }

        // Help section
        item {
            SettingsGroup(title = if (isMy) "အကူအညီ" else "Help & Info") {
                SettingsRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    iconBgGreen = false,
                    title = if (isMy) "စာရိုက်နည်း လမ်းညွှန်" else "Typing Guide",
                    subtitle = if (isMy) "မြန်မာယူနီကုဒ် စာရိုက်နည်း အခြေခံများ" else "Phonetic & typewriter order guide",
                    tag = "settings_guide",
                    onClick = { onOpenSubScreen(SubScreen.GUIDE) },
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    iconBgGreen = true,
                    title = if (isMy) "HT Keyboard အကြောင်း" else "About HT Keyboard",
                    subtitle = if (isMy) "ဗားရှင်း 1.3.0 · ကိုယ်ရေးလုံခြုံမှု ဦးစားပေး" else "Version 1.3.0 · Privacy-first offline keyboard",
                    tag = "settings_about",
                    onClick = { onOpenSubScreen(SubScreen.ABOUT) },
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(content = { content() })
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBgGreen: Boolean,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (iconBgGreen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
