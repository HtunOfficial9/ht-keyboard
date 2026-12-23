package com.example.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardThemePreset
import com.example.ui.theme.PlusJakartaSans

@Composable
fun MiniKeyboardPreview(
    theme: KeyboardThemePreset,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(106.dp)
            .background(
                Brush.verticalGradient(listOf(theme.bgTopColor, theme.bgBottomColor))
            ),
    ) {
        if (theme.hasDecorativePattern) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = theme.accentKeyBgColor.copy(alpha = 0.22f),
                    radius = size.width * 0.30f,
                    center = Offset(size.width * 0.14f, size.height * 0.20f),
                )
                drawCircle(
                    color = theme.accentKeyBgColor.copy(alpha = 0.16f),
                    radius = size.width * 0.26f,
                    center = Offset(size.width * 0.86f, size.height * 0.78f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.5.dp),
        ) {
            rows.forEachIndexed { rowIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .padding(horizontal = if (rowIdx == 1) 8.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    row.forEach { key ->
                        val isSpecial = key == "⇧" || key == "⌫"
                        val shape = RoundedCornerShape((theme.keyCornerDp * 0.55f).dp)
                        Box(
                            modifier = Modifier
                                .weight(if (isSpecial) 1.35f else 1f)
                                .fillMaxHeight()
                                .clip(shape)
                                .background(if (isSpecial) theme.specialKeyBgColor else theme.keyBgColor)
                                .then(
                                    if (theme.keyBorder != 0L) {
                                        Modifier.border(0.5.dp, theme.keyBorderColor, shape)
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (key) {
                                "⇧" -> Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = theme.specialKeyTextColor,
                                    modifier = Modifier.size(10.dp),
                                )
                                "⌫" -> Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = null,
                                    tint = theme.specialKeyTextColor,
                                    modifier = Modifier.size(10.dp),
                                )
                                else -> Text(
                                    text = key,
                                    color = theme.keyTextColor,
                                    fontSize = 9.5.sp,
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            ) {
                val shape = RoundedCornerShape((theme.keyCornerDp * 0.55f).dp)
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .clip(shape)
                        .background(theme.specialKeyBgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("123", color = theme.specialKeyTextColor, fontSize = 7.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(shape)
                        .background(theme.specialKeyBgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = theme.specialKeyTextColor,
                        modifier = Modifier.size(10.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(3.8f)
                        .fillMaxHeight()
                        .clip(shape)
                        .background(theme.keyBgColor),
                )
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxHeight()
                        .clip(shape)
                        .background(theme.accentKeyBgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = null,
                        tint = theme.accentKeyTextColor,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}
