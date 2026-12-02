package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LauncherViewModel

@Composable
fun ClimateScreen(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val driverTemp by viewModel.driverTemp.collectAsState()
    val passengerTemp by viewModel.passengerTemp.collectAsState()
    val fanSpeed by viewModel.fanSpeed.collectAsState()
    val acMode by viewModel.acMode.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D14))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Column: Driver Temp (30% width)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF111422), RoundedCornerShape(16.dp))
                .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isAr) "درجة حرارة السائق" else "Driver Cabin",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            // Warm temperature indicator color
            val driverTempColor = if (driverTemp > 24f) Color(0xFFFF5252) else if (driverTemp < 20f) Color(0xFF00CCFF) else Color.White

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Increase Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2235))
                        .clickable { viewModel.changeDriverTemp(0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(28.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = String.format("%.1f°C", driverTemp),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = driverTempColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Decrease Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2235))
                        .clickable { viewModel.changeDriverTemp(-0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            Text(
                text = if (driverTemp > 22f) (if (isAr) "تدفئة نشطة" else "Active Heating") else (if (isAr) "تبريد نشط" else "Active A/C"),
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Middle Column: Fan Speed & AC Modes (40% width)
        Column(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fan speed controller
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF111422), RoundedCornerShape(16.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isAr) "سرعة المروحة وقوة الدفع" else "Fan Speed Intensity",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Fan speed indicator bars
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..8) {
                            val isActive = i <= fanSpeed
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isActive) accentColor else Color(0xFF1E2235))
                                    .clickable { viewModel.changeFanSpeed(i) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.changeFanSpeed(fanSpeed - 1) }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(28.dp))
                        }

                        Text(
                            text = "${if (isAr) "المستوى " else "Speed "} $fanSpeed",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(onClick = { viewModel.changeFanSpeed(fanSpeed + 1) }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }

            // Air Flow Modes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF111422), RoundedCornerShape(16.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isAr) "وضعية توزيع الهواء" else "Air Distribution Mode",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf(
                            Triple("face", Icons.Default.Air, if (isAr) "الوجه" else "Face"),
                            Triple("feet", Icons.Default.AirlineSeatLegroomNormal, if (isAr) "الأقدام" else "Feet"),
                            Triple("windshield", Icons.Default.Waves, if (isAr) "الزجاج" else "Defrost")
                        )

                        modes.forEach { (modeId, icon, label) ->
                            val isSelected = acMode == modeId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) accentColor else Color(0xFF1E2235))
                                    .clickable { viewModel.changeAcMode(modeId) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isSelected) Color.Black else Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Passenger Temp (30% width)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF111422), RoundedCornerShape(16.dp))
                .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isAr) "درجة حرارة المرافق" else "Passenger Cabin",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            val passengerTempColor = if (passengerTemp > 24f) Color(0xFFFF5252) else if (passengerTemp < 20f) Color(0xFF00CCFF) else Color.White

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Increase Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2235))
                        .clickable { viewModel.changePassengerTemp(0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(28.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = String.format("%.1f°C", passengerTemp),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = passengerTempColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Decrease Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2235))
                        .clickable { viewModel.changePassengerTemp(-0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            Text(
                text = if (isAr) "التحكم التلقائي AUTO" else "AUTO Sync Active",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
