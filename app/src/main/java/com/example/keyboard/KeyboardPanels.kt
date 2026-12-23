package com.example.keyboard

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardThemePreset
import com.example.data.TextShortcut

@Composable
internal fun KeyboardCalculatorPanel(
    theme: KeyboardThemePreset,
    onInsertResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expression by remember { mutableStateOf("") }
    val preview = remember(expression) { CalcEvaluator.evaluate(expression) }

    val buttons = listOf(
        listOf("C", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "%", "⌫"),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Expression & insert row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(theme.keyCornerDp.dp))
                .background(theme.specialKeyBgColor)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expression.ifEmpty { "0" },
                    color = theme.keyTextColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (preview != null && expression.any { it in "+-×÷−%" }) {
                    Text(
                        text = "= $preview",
                        color = theme.accentKeyBgColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.accentKeyBgColor)
                    .clickable {
                        val toInsert = preview ?: expression
                        if (toInsert.isNotEmpty()) {
                            onInsertResult(toInsert)
                            expression = ""
                        }
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (preview != null) "= $preview" else "Insert",
                        color = theme.accentKeyTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardReturn,
                        contentDescription = "Insert calculation",
                        tint = theme.accentKeyTextColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                row.forEach { token ->
                    val isOp = token in listOf("÷", "×", "−", "+", "%", "C", "⌫")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(theme.keyCornerDp.dp))
                            .background(if (isOp) theme.specialKeyBgColor else theme.keyBgColor)
                            .clickable {
                                when (token) {
                                    "C" -> expression = ""
                                    "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                    else -> expression += token
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (token == "⌫") {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Backspace",
                                tint = theme.specialKeyTextColor,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = token,
                                color = if (token in listOf("÷", "×", "−", "+")) theme.accentKeyBgColor else theme.keyTextColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val emojiCategories = listOf(
    "😀" to listOf(
        "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "😉", "😊", "😇",
        "🥰", "😍", "🤩", "😘", "😋", "😛", "🤪", "😎", "🥳", "🤔", "🤗", "😴",
        "😭", "😤", "🤯", "🥺", "🙏", "👍", "👏", "🙌", "🤝", "✌️", "🤞", "🫶",
    ),
    "💚" to listOf(
        "💚", "❤️", "🧡", "💛", "💙", "💜", "🤍", "🖤", "✨", "🔥", "⭐", "🌟",
        "💫", "🎉", "🎊", "🎁", "🎈", "💯", "✅", "⚡", "🍀", "🌿", "🌱", "🍃",
    ),
    "🍜" to listOf(
        "🍜", "🍚", "🍛", "🍲", "🥗", "☕", "🧋", "🍵", "🍰", "🍩", "🍉", "🥭",
        "🍌", "🍓", "🍋", "🥑", "🌶️", "🍔", "🍕", "🍟", "🌮", "🍣", "🧁", "🍪",
    ),
    "🌍" to listOf(
        "🌍", "☀️", "🌙", "⭐", "🌧️", "🌈", "🌸", "🌺", "🌻", "🌴", "🏔️", "🏝️",
        "🚗", "✈️", "🚀", "🏠", "📱", "💻", "🎧", "🎵", "📸", "📚", "✏️", "⏰",
    ),
)

@Composable
internal fun KeyboardEmojiPanel(
    theme: KeyboardThemePreset,
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            emojiCategories.forEachIndexed { idx, (icon, _) ->
                val active = idx == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) theme.accentKeyBgColor.copy(alpha = 0.24f) else theme.specialKeyBgColor)
                        .border(
                            width = if (active) 1.dp else 0.dp,
                            color = if (active) theme.accentKeyBgColor else theme.keyBorderColor,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { selectedTab = idx },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = icon, fontSize = 16.sp)
                }
            }
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.specialKeyBgColor)
                    .clickable { onBackspace() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Delete",
                    tint = theme.specialKeyTextColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 40.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(emojiCategories[selectedTab].second) { emoji ->
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEmojiSelected(emoji) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }
        }
    }
}

@Composable
internal fun KeyboardShortcutsPanel(
    theme: KeyboardThemePreset,
    shortcuts: List<TextShortcut>,
    isMyanmarUi: Boolean,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (shortcuts.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = if (isMyanmarUi) "အမြန်စာစု မရှိသေးပါ" else "No saved text shortcuts yet",
                color = theme.specialKeyTextColor,
                fontSize = 13.sp,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(shortcuts, key = { it.id }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.keyBgColor)
                    .clickable { onInsert(item.expansion) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.accentKeyBgColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = item.trigger,
                        color = theme.accentKeyBgColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = item.expansion,
                    color = theme.keyTextColor,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun KeyboardClipboardPanel(
    theme: KeyboardThemePreset,
    clipText: String?,
    isMyanmarUi: Boolean,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (clipText.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Rounded.ContentPaste,
                contentDescription = null,
                tint = theme.specialKeyTextColor,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isMyanmarUi) "ကလစ်ဘုတ်တွင် စာသားမရှိပါ" else "Clipboard is empty",
                color = theme.specialKeyTextColor,
                fontSize = 13.sp,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.keyBgColor)
                    .border(1.dp, theme.accentKeyBgColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable { onInsert(clipText) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = "Paste",
                    tint = theme.accentKeyBgColor,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMyanmarUi) "နှိပ်၍ ကူးထည့်ပါ" else "Tap to paste",
                        color = theme.accentKeyBgColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = clipText,
                        color = theme.keyTextColor,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun KeyboardVoicePanel(
    theme: KeyboardThemePreset,
    isListening: Boolean,
    isTranscribing: Boolean = false,
    statusText: String,
    isMyanmarUi: Boolean,
    onToggleVoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(if (isListening) theme.accentKeyBgColor else theme.specialKeyBgColor)
                .border(2.dp, theme.accentKeyBgColor, RoundedCornerShape(32.dp))
                .clickable(enabled = !isTranscribing) { onToggleVoice() },
            contentAlignment = Alignment.Center,
        ) {
            if (isTranscribing) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = theme.accentKeyBgColor,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp),
                )
            } else {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (isListening) "Stop listening" else "Start voice typing",
                    tint = if (isListening) theme.accentKeyTextColor else theme.accentKeyBgColor,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = statusText.ifEmpty {
                if (isMyanmarUi) "စကားပြောရန် နှိပ်ပါ" else "Tap microphone to dictate"
            },
            color = theme.keyTextColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
