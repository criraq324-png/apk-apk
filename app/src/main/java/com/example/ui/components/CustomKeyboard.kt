package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun CustomKeyboard(
    accentColor: Color,
    currentText: String,
    onKeyClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    languageCode: String = "ar",
    modifier: Modifier = Modifier
) {
    var isShiftActive by remember { mutableStateOf(false) }
    var currentLayoutMode by remember { mutableStateOf(KeyboardLayout.ALPHABET) } // ALPHABET, NUMERIC

    // Define keyboard rows
    val englishRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("SHIFT", "z", "x", "c", "v", "b", "n", "m", "BACKSPACE")
    )

    val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
        listOf("ش", "س", "ي", "ب", "ت", "ن", "م", "ك", "ط", "ئ"),
        listOf("ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "BACKSPACE")
    )

    val numericRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "."),
        listOf("[ABC]", "?", "!", "'", "\"", ",", ".", "BACKSPACE")
    )

    val keyboardLanguage = if (languageCode == "ar") "ar" else "en"

    val activeRows = when (currentLayoutMode) {
        KeyboardLayout.NUMERIC -> numericRows
        KeyboardLayout.ALPHABET -> if (keyboardLanguage == "ar") arabicRows else englishRows
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F111A))
            .padding(8.dp)
            .testTag("custom_keyboard")
    ) {
        // Preview Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = currentText.ifEmpty { if (languageCode == "ar") "اكتب هنا..." else "Type here..." },
                color = if (currentText.isEmpty()) Color.Gray else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    .background(Color(0xFF161A26), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Action Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Submit key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor)
                        .clickable { onSubmit() }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (languageCode == "ar") "إدخال" else "Enter",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Close key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF23293F))
                        .clickable { onClose() }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Key Grid
        activeRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { key ->
                    val weight = when (key) {
                        "SHIFT", "[ABC]", "BACKSPACE" -> 1.5f
                        else -> 1f
                    }

                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when (key) {
                                    "SHIFT", "[ABC]" -> if (isShiftActive) accentColor else Color(0xFF1E2333)
                                    "BACKSPACE" -> Color(0xFF291E2A)
                                    else -> Color(0xFF161A26)
                                }
                            )
                            .clickable {
                                when (key) {
                                    "SHIFT" -> {
                                        isShiftActive = !isShiftActive
                                    }
                                    "[ABC]" -> {
                                        currentLayoutMode = KeyboardLayout.ALPHABET
                                    }
                                    "BACKSPACE" -> {
                                        onBackspace()
                                    }
                                    else -> {
                                        val char = if (isShiftActive) key.uppercase(Locale.getDefault()) else key
                                        onKeyClick(char)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (key) {
                            "BACKSPACE" -> {
                                Icon(
                                    imageVector = Icons.Default.Backspace,
                                    contentDescription = "Backspace",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            else -> {
                                Text(
                                    text = if (isShiftActive && key != "SHIFT") key.uppercase(Locale.getDefault()) else key,
                                    color = if (key == "SHIFT" && isShiftActive) Color.Black else Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Row: [123 / ABC], [Space], [Keyboard Language Switch]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Mode Switch Key
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E2333))
                    .clickable {
                        currentLayoutMode = if (currentLayoutMode == KeyboardLayout.ALPHABET) {
                            KeyboardLayout.NUMERIC
                        } else {
                            KeyboardLayout.ALPHABET
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (currentLayoutMode == KeyboardLayout.ALPHABET) "123" else "ABC",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Space key
            Box(
                modifier = Modifier
                    .weight(5f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF161A26))
                    .clickable { onKeyClick(" ") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SpaceBar,
                    contentDescription = "Space",
                    tint = Color.White
                )
            }

            // Language quick switcher key
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E2333))
                    .clickable {
                        // Switch Keyboard Local Lang
                        currentLayoutMode = KeyboardLayout.ALPHABET
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (languageCode == "ar") "EN" else "عربي",
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

enum class KeyboardLayout {
    ALPHABET,
    NUMERIC
}
