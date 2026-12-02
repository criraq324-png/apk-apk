package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LauncherViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapsScreen(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val destination by viewModel.mapDestination.collectAsState()
    val navInstructions by viewModel.navInstructions.collectAsState()
    val speed by viewModel.currentSpeed.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var scaleFactor by remember { mutableStateOf(1.0f) }

    // Map offset movement simulation
    var mapOffset by remember { mutableStateOf(Offset(0f, 0f)) }

    LaunchedEffect(destination) {
        if (destination != null) {
            searchQuery = destination ?: ""
            // Animate map offset or scale when destination is set
            while (true) {
                delay(150)
                mapOffset = Offset(
                    (mapOffset.x + (1..3).random() - 2).coerceIn(-100f, 100f),
                    (mapOffset.y + (1..3).random() - 1).coerceIn(-100f, 100f)
                )
            }
        } else {
            mapOffset = Offset(0f, 0f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .testTag("maps_screen")
    ) {
        // 1. Beautiful Custom Interactive Drawn Vector-Style Map Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    // Zoom in/out gesture simulation
                    scaleFactor = if (scaleFactor >= 1.4f) 0.8f else scaleFactor + 0.2f
                }
        ) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2 + mapOffset.x, height / 2 + mapOffset.y)

            // Draw land background details (e.g. green parks)
            drawRect(
                color = Color(0xFF0F1A1B), // Dark greenish forest zone
                topLeft = Offset(center.x - 400 * scaleFactor, center.y - 300 * scaleFactor),
                size = Size(250 * scaleFactor, 200 * scaleFactor)
            )

            drawRect(
                color = Color(0xFF0F1A1B),
                topLeft = Offset(center.x + 300 * scaleFactor, center.y + 100 * scaleFactor),
                size = Size(350 * scaleFactor, 250 * scaleFactor)
            )

            // Draw lake (blue body)
            drawCircle(
                color = Color(0xFF11223A), // Dark elegant blue
                radius = 120f * scaleFactor,
                center = Offset(center.x - 280 * scaleFactor, center.y + 150 * scaleFactor)
            )

            // Draw grid of roads
            val roadColor = Color(0xFF1E2235)
            val roadWidth = 8.dp.toPx() * scaleFactor

            // Draw Main Highways
            drawLine(
                color = roadColor,
                start = Offset(0f, center.y),
                end = Offset(width, center.y),
                strokeWidth = roadWidth * 1.5f
            )

            drawLine(
                color = roadColor,
                start = Offset(center.x, 0f),
                end = Offset(center.x, height),
                strokeWidth = roadWidth * 1.5f
            )

            // Secondary curved scenic roads using Path
            val scenicPath = Path().apply {
                moveTo(center.x - 500f * scaleFactor, center.y - 400f * scaleFactor)
                quadraticTo(
                    center.x - 200f * scaleFactor, center.y - 100f * scaleFactor,
                    center.x + 300f * scaleFactor, center.y - 200f * scaleFactor
                )
                lineTo(width, center.y + 100f * scaleFactor)
            }
            drawPath(
                path = scenicPath,
                color = roadColor,
                style = Stroke(width = roadWidth, cap = StrokeCap.Round)
            )

            // If active destination is set, draw the NEON GLOWING path calculated
            if (destination != null) {
                val routeColor = accentColor
                val routeWidth = 6.dp.toPx() * scaleFactor
                val neonPath = Path().apply {
                    moveTo(center.x, center.y) // Current car location
                    lineTo(center.x, center.y - 150f * scaleFactor)
                    quadraticTo(
                        center.x + 100f * scaleFactor, center.y - 150f * scaleFactor,
                        center.x + 150f * scaleFactor, center.y - 300f * scaleFactor
                    )
                }

                // Neon stroke glow layer
                drawPath(
                    path = neonPath,
                    color = routeColor.copy(alpha = 0.3f),
                    style = Stroke(width = routeWidth * 2f, cap = StrokeCap.Round)
                )

                // Neon core path layer
                drawPath(
                    path = neonPath,
                    color = routeColor,
                    style = Stroke(width = routeWidth, cap = StrokeCap.Round)
                )

                // Destination Pin Marker Circle
                drawCircle(
                    color = Color.Red,
                    radius = 12.dp.toPx(),
                    center = Offset(center.x + 150f * scaleFactor, center.y - 300f * scaleFactor)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(center.x + 150f * scaleFactor, center.y - 300f * scaleFactor)
                )
            }

            // Draw current car arrow pointer
            val arrowPath = Path().apply {
                moveTo(center.x, center.y - 15.dp.toPx())
                lineTo(center.x - 10.dp.toPx(), center.y + 12.dp.toPx())
                lineTo(center.x, center.y + 6.dp.toPx())
                lineTo(center.x + 10.dp.toPx(), center.y + 12.dp.toPx())
                close()
            }
            // Draw GPS halo aura
            drawCircle(
                color = accentColor.copy(alpha = 0.25f),
                radius = 24.dp.toPx() * scaleFactor,
                center = center
            )
            // Draw GPS Arrow core
            drawPath(
                path = arrowPath,
                color = accentColor
            )
        }

        // 2. Map Floating UI Header (Search inputs)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large search input linked to custom keyboard
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clickable {
                            viewModel.openKeyboard(
                                target = "map_search",
                                initialText = searchQuery,
                                onSubmit = { result ->
                                    searchQuery = result
                                    viewModel.searchDestination(result)
                                }
                            )
                        }
                        .testTag("map_search_field"),
                    enabled = false, // Tap to use custom keyboard
                    placeholder = {
                        Text(
                            if (isAr) "أدخل الوجهة (مثال: العمل، المطار)..." else "Enter destination (e.g. Work, Airport)...",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = accentColor
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                viewModel.clearDestination()
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF111422).copy(alpha = 0.9f),
                        unfocusedContainerColor = Color(0xFF111422).copy(alpha = 0.9f),
                        disabledContainerColor = Color(0xFF111422).copy(alpha = 0.9f),
                        focusedIndicatorColor = accentColor,
                        unfocusedIndicatorColor = accentColor.copy(alpha = 0.3f),
                        disabledIndicatorColor = accentColor.copy(alpha = 0.3f),
                        disabledTextColor = Color.White
                    )
                )

                // Quick Destinations Presets (Automotive tap friendly shortcuts)
                val quickPresets = listOf(
                    Pair("Work", if (isAr) "العمل" else "Work"),
                    Pair("Home", if (isAr) "المنزل" else "Home"),
                    Pair("Airport", if (isAr) "المطار" else "Airport")
                )

                quickPresets.forEach { (en, ar) ->
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF111422).copy(alpha = 0.9f))
                            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .clickable {
                                searchQuery = en
                                viewModel.searchDestination(en)
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAr) ar else en,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Map Floating Navigation Sidebar Overlay (Visible only when destination is set)
        AnimatedVisibility(
            visible = destination != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (isAr) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(start = 16.dp, end = 16.dp, top = 90.dp)
                .width(280.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1221).copy(alpha = 0.95f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Turn-by-turn instruction header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = "Turn",
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isAr) "التوجيه النشط" else "Active Guidance",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = destination ?: "",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    // Simulated Turn Instructions
                    Text(
                        text = navInstructions,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )

                    // ETA and remaining distance metrics block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (isAr) "المسافة المتبقية" else "Distance Left", color = Color.Gray, fontSize = 10.sp)
                            Text("4.8 km", color = accentColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (isAr) "وقت الوصول المتوقع" else "Arrival ETA", color = Color.Gray, fontSize = 10.sp)
                            Text("12 Mins", color = accentColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Button(
                        onClick = { viewModel.clearDestination() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1925)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isAr) "إلغاء الملاحة" else "End Trip", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Corner Live Speedometer Gauge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xFF111422).copy(alpha = 0.9f))
                .border(2.dp, accentColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$speed",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "km/h",
                    fontSize = 9.sp,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
