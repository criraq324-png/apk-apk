package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PhoneScreen(
    accentColor: Color,
    isAr: Boolean
) {
    var dialedNumber by remember { mutableStateOf("") }
    var activeCallState by remember { mutableStateOf(false) }
    var callTimer by remember { mutableStateOf(0) }

    LaunchedEffect(activeCallState) {
        if (activeCallState) {
            callTimer = 0
            while (activeCallState) {
                delay(1000)
                callTimer++
            }
        }
    }

    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D14))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Column: Keypad (50% width)
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dialer Number Display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color(0xFF111422), RoundedCornerShape(12.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dialedNumber.ifEmpty { if (isAr) "أدخل رقم الهاتف..." else "Enter phone number..." },
                    color = if (dialedNumber.isEmpty()) Color.Gray else Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                if (dialedNumber.isNotEmpty() && !activeCallState) {
                    IconButton(onClick = { dialedNumber = dialedNumber.dropLast(1) }) {
                        Icon(Icons.Default.Backspace, contentDescription = "Back", tint = Color.LightGray)
                    }
                }
            }

            // Keypad Grid with tactile touch zones
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(keys) { key ->
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E2235))
                            .clickable {
                                if (!activeCallState && dialedNumber.length < 15) {
                                    dialedNumber += key
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }
        }

        // Right Column: Active Call Controls (50% width)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF111422), RoundedCornerShape(16.dp))
                .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isAr) "اتصال لاسلكي بالسيارة" else "Bluetooth Smart Call",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            if (activeCallState) {
                // Active Dialing Display
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00FF66).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFF00FF66), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF00FF66), modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = dialedNumber,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = String.format("%02d:%02d", callTimer / 60, callTimer % 60),
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // End Call Button
                Button(
                    onClick = { activeCallState = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "إنهاء المكالمة" else "End Call", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                // Idle State
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.ContactPhone, contentDescription = null, tint = accentColor, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (dialedNumber.isEmpty()) (if (isAr) "أدخل الرقم أولاً" else "Enter number to call") else dialedNumber,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Start Call Button
                Button(
                    onClick = {
                        if (dialedNumber.isNotEmpty()) {
                            activeCallState = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (dialedNumber.isEmpty()) Color.Gray else Color(0xFF00FF66)),
                    enabled = dialedNumber.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "اتصال" else "Call Now", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
