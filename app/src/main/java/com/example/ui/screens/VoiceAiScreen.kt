package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ai.VoiceAiLanguageMode
import com.example.data.AppLanguage
import com.example.data.KeyboardSettings
import com.example.data.PaoDialect
import com.example.data.VoiceTranscript
import com.example.ui.VoiceAiUiState
import com.example.ui.theme.NotoSansMyanmar

private enum class VoiceStudioMode {
    FREE_SPEAK,
    READ_SENTENCE,
}

@Composable
fun VoiceAiScreen(
    settings: KeyboardSettings,
    selectedMode: VoiceAiLanguageMode,
    selectedDialect: PaoDialect,
    includeBurmeseMeaning: Boolean,
    uiState: VoiceAiUiState,
    recordingSeconds: Int,
    amplitudes: List<Float>,
    history: List<VoiceTranscript>,
    onSelectMode: (VoiceAiLanguageMode) -> Unit,
    onSelectDialect: (PaoDialect) -> Unit,
    onToggleMeaning: (Boolean) -> Unit,
    onStartRecording: () -> Unit,
    onStopAndSend: (referenceText: String) -> Unit,
    onCancelRecording: () -> Unit,
    onInsertIntoPlayground: (String) -> Unit,
    onDeleteHistory: (VoiceTranscript) -> Unit,
    onOpenVoiceStats: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isMy = settings.appLanguage == AppLanguage.MY

    var showLanguageSheet by remember { mutableStateOf(false) }
    var studioMode by remember { mutableStateOf(VoiceStudioMode.FREE_SPEAK) }
    var referenceText by remember { mutableStateOf("") }
    var practiceIdx by remember { mutableIntStateOf(0) }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO,
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            onStartRecording()
        } else {
            Toast.makeText(
                context,
                if (isMy) "အသံသွင်းရန် မိုက်ခရိုဖုန်း ခွင့်ပြုချက် လိုအပ်ပါသည်" else "Microphone permission is required",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun copyToClipboard(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("HT Voice AI", text))
        Toast.makeText(
            context,
            if (isMy) "ကူးယူပြီးပါပြီ" else "Copied to clipboard",
            Toast.LENGTH_SHORT
        ).show()
    }

    val isRecording = uiState is VoiceAiUiState.Recording
    val isBusy = uiState is VoiceAiUiState.Transcribing || uiState is VoiceAiUiState.Streaming
    val activePracticeSentence = paoPracticeSentences[practiceIdx % paoPracticeSentences.size]
    val effectiveRefText = if (studioMode == VoiceStudioMode.READ_SENTENCE && selectedMode == VoiceAiLanguageMode.PAO) {
        activePracticeSentence
    } else {
        referenceText
    }

    val modeHistory = remember(history, selectedMode) {
        history.filter { it.languageLabel.equals(selectedMode.shortBadge, ignoreCase = true) }
    }
    val totalRecordedSec = remember(modeHistory) { modeHistory.sumOf { it.durationSec } }

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    fun handleMicTap() {
        when {
            isRecording -> onStopAndSend(effectiveRefText)
            hasPermission -> onStartRecording()
            else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header matching reference voice studio with HT Emerald Green accents
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMy) "အသံဖြင့် စာရိုက်ခြင်း" else "AI Voice Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NotoSansMyanmar,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isMy) "ပအိုဝ်းစာ အသံသွင်းပြီး AI သို့ တိုက်ရိုက်ပို့ရန်" else "Record Pa'O speech and send straight to AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable {
                                Toast.makeText(context, if (isMy) "အကြောင်းကြားချက်များ မရှိသေးပါ။" else "No new notifications", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onOpenVoiceStats() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Voice Stats & Admin", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Language Dropdown Selector Bar (mirrors reference Screenshot_15-08-33 / 15-09-04!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_voice_language_sheet")
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !isRecording && !isBusy) { showLanguageSheet = true },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isMy) "အသံသွင်းမည့် ဘာသာစကား" else "Recording language",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = NotoSansMyanmar,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isMy) selectedMode.labelMy else selectedMode.shortBadge,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = NotoSansMyanmar,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Choose language",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Pa'O Dialect Toggle (when Pa'O or Auto selected)
        if (selectedMode == VoiceAiLanguageMode.PAO || selectedMode == VoiceAiLanguageMode.AUTO) {
            item(key = "dialect_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PaoDialect.entries.forEach { dialect ->
                        val active = dialect == selectedDialect
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("pao_dialect_${dialect.id}")
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable(enabled = !isRecording && !isBusy) { onSelectDialect(dialect) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isMy) dialect.labelMy else dialect.labelEn,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = NotoSansMyanmar,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // 2-Tab Segmented Switch: ကိုယ်ပိုင်စကား ပြောရန် | စာကြောင်း ဖတ်ရန် (directly from Screenshot_15-09-04!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                VoiceTabPill(
                    label = if (isMy) "ကိုယ်ပိုင်စကား ပြောရန်" else "Speak Freely",
                    selected = studioMode == VoiceStudioMode.FREE_SPEAK,
                    modifier = Modifier.weight(1f).testTag("voice_tab_free"),
                    onClick = { studioMode = VoiceStudioMode.FREE_SPEAK },
                )
                VoiceTabPill(
                    label = if (isMy) "စာကြောင်း ဖတ်ရန်" else "Read Sentence",
                    selected = studioMode == VoiceStudioMode.READ_SENTENCE,
                    modifier = Modifier.weight(1f).testTag("voice_tab_read"),
                    onClick = { studioMode = VoiceStudioMode.READ_SENTENCE },
                )
            }
        }

        // Main Hero Recording Studio Card (combines Screenshot_15-08-09 waveform + Screenshot_15-09-04 text & big pill button!)
        item {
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
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isRecording) 0.72f else 0.28f),
                                    MaterialTheme.colorScheme.surfaceContainer,
                                )
                            )
                        )
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Waveform + Central Circular Emerald Mic (matching Screenshot_15-08-09!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    ) {
                        val half = amplitudes.size / 2
                        amplitudes.take(half).forEach { level ->
                            val barH = (if (isRecording) (8f + level * 40f) else 6f).dp
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(barH)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (isRecording) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    ),
                            )
                        }

                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isRecording) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .testTag("ai_voice_record_button")
                                    .clip(CircleShape)
                                    .background(
                                        if (isBusy) MaterialTheme.colorScheme.surfaceContainerHighest
                                        else MaterialTheme.colorScheme.primary
                                    )
                                    .border(3.dp, Color.White.copy(alpha = if (isRecording) 0.9f else 0.25f), CircleShape)
                                    .clickable(enabled = !isBusy) { handleMicTap() },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Rounded.Send else Icons.Rounded.Mic,
                                        contentDescription = if (isRecording) "Stop and send to AI" else "Record",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                        }

                        amplitudes.drop(half).forEach { level ->
                            val barH = (if (isRecording) (8f + level * 40f) else 6f).dp
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(barH)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (isRecording) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    ),
                            )
                        }
                    }

                    // Status or Timer
                    val minutes = recordingSeconds / 60
                    val seconds = recordingSeconds % 60
                    Text(
                        text = when (uiState) {
                            VoiceAiUiState.Recording -> "%02d:%02d  ·  %s".format(
                                minutes, seconds,
                                if (isMy) "အသံသွင်းနေပါသည်..." else "Recording..."
                            )
                            VoiceAiUiState.Transcribing -> if (isMy) "AI စာသားပြောင်းနေပါသည်..." else "Sending audio to AI..."
                            is VoiceAiUiState.Streaming -> if (isMy) "AI ရေးသားနေပါသည်..." else "Transcribing..."
                            else -> if (studioMode == VoiceStudioMode.FREE_SPEAK) {
                                if (isMy) "${selectedMode.shortBadge} ဘာသာဖြင့် တိုက်ရိုက်ပြောပါ သို့မဟုတ် ကိုးကားစာသား ထည့်ပြီး အသံထွက်ဖတ်ပါ။"
                                else "Speak directly or optionally enter reference text for spelling accuracy."
                            } else {
                                if (isMy) "အောက်ပါ ပအိုဝ်းစာကြောင်းကို ကြည်လင်စွာ အသံထွက်ဖတ်ပြီး AI သို့ ပို့ပါ။"
                                else "Read the sentence below aloud and send straight to AI."
                            }
                        },
                        style = if (isRecording) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
                        color = if (isRecording || isBusy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isRecording) FontWeight.Bold else FontWeight.Normal,
                        fontFamily = NotoSansMyanmar,
                        textAlign = TextAlign.Center,
                    )

                    // Mode-specific input / practice sentence box
                    if (studioMode == VoiceStudioMode.FREE_SPEAK) {
                        OutlinedTextField(
                            value = referenceText,
                            onValueChange = { referenceText = it },
                            placeholder = {
                                Text(
                                    text = if (isMy) "ဤနေရာတွင် ရိုက်ပါ သို့မဟုတ် ကူးထည့်ပါ (မထည့်လည်းရပါသည်)" else "Optional: type or paste reference text",
                                    fontFamily = NotoSansMyanmar,
                                    fontSize = 13.sp,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_reference_input"),
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                            ),
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    RoundedCornerShape(16.dp),
                                ),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = activePracticeSentence,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = NotoSansMyanmar,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 28.sp,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .clickable { practiceIdx++ }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Next sentence", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = if (isMy) "နောက်တစ်ကြောင်း" else "Next",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Primary Pill Button (matching Screenshot_15-09-04's wide rounded CTA!)
                    if (isRecording) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onCancelRecording,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("cancel_recording_button"),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isMy) "ပယ်ဖျက်" else "Cancel")
                            }
                            Button(
                                onClick = { onStopAndSend(effectiveRefText) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("send_audio_ai_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isMy) "AI သို့ ပို့ရန်" else "Send to AI")
                            }
                        }
                    } else {
                        Button(
                            onClick = { handleMicTap() },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("voice_primary_cta"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (studioMode == VoiceStudioMode.READ_SENTENCE) {
                                    if (isMy) "အသံထွက်ဖတ်ရန်" else "Read Aloud & Send"
                                } else {
                                    if (isMy) "အသံသွင်းပြီး AI သို့ ပို့ရန်" else "Record & Send to AI"
                                },
                                fontFamily = NotoSansMyanmar,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Live AI Result or Error Card
        if (uiState is VoiceAiUiState.Streaming || uiState is VoiceAiUiState.Success || uiState is VoiceAiUiState.Error) {
            item(key = "voice_result_card") {
                VoiceAiResultCard(
                    uiState = uiState,
                    selectedMode = selectedMode,
                    isMy = isMy,
                    onCopy = { copyToClipboard(it) },
                    onInsert = onInsertIntoPlayground,
                )
            }
        }

        // Toggle Card: စာသားကို သပ်ရပ်အောင် ပြင်ရန် / မြန်မာအဓိပ္ပာယ် တွဲဖော်ပြရန်
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMy) "မြန်မာအဓိပ္ပာယ်ပါ တွဲဖော်ပြရန်" else "Include Burmese meaning",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = NotoSansMyanmar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isMy) "ပအိုဝ်းနှင့် တိုင်းရင်းသားစကားများ၏ မြန်မာပြန်ကိုပါ ပြပေးသည်" else "Shows natural Burmese translation alongside transcript",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = includeBurmeseMeaning,
                        onCheckedChange = onToggleMeaning,
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }

        // Real Voice Recording Progress Card (backed by actual Room DB records)
        item {
            VoiceGoalProgressCard(
                languageLabel = selectedMode.shortBadge,
                clipsCount = modeHistory.size,
                totalSeconds = totalRecordedSec,
                isMy = isMy,
            )
        }

        // On-Keyboard Toolbar Guide Card (mirrors Screenshot_15-08-09!)
        item {
            KeyboardToolbarGuideCard(isMy = isMy)
        }

        // Saved History Section
        if (history.isNotEmpty()) {
            item {
                Text(
                    text = if (isMy) "သင်၏ အသံမှတ်တမ်းများ" else "Your Saved Transcripts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = NotoSansMyanmar,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(history, key = { it.id }) { item ->
                VoiceHistoryCard(
                    item = item,
                    onInsert = onInsertIntoPlayground,
                    onCopy = { copyToClipboard(it) },
                    onDelete = onDeleteHistory,
                )
            }
        }
    }

    if (showLanguageSheet) {
        VoiceLanguageSelectorSheet(
            selectedMode = selectedMode,
            isMy = isMy,
            onSelect = onSelectMode,
            onDismiss = { showLanguageSheet = false },
        )
    }
}

@Composable
private fun VoiceTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = NotoSansMyanmar,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
