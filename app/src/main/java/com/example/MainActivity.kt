package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.BorderStroke
import com.example.ui.screens.WebBrowserScreen
import androidx.core.app.ActivityCompat
import com.example.ui.LauncherViewModel
import com.example.ui.components.CustomKeyboard
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.sin

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request standard location permission dynamically for weather & GPS
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ), 101)
        } else {
            viewModel.requestLocationWeather()
        }

        setContent {
            val settings by viewModel.settingsState.collectAsState()
            val accentColor = Color(android.graphics.Color.parseColor(settings.accentColorHex))
            val isAr = settings.languageCode == "ar"

            MyApplicationTheme {
                // Handle Arabic RTL and English LTR layouts dynamically
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF07080F)),
                        containerColor = Color(0xFF07080F)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Main Layout Structure (Vertical Sidebar + Main Screen Area)
                            Row(modifier = Modifier.fillMaxSize()) {
                                // 1. Large Touch-Friendly Navigation Sidebar (20% width)
                                NavigationSidebar(
                                    viewModel = viewModel,
                                    accentColor = accentColor,
                                    isAr = isAr
                                )

                                // 2. Main Content Area (80% width)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(Color(0xFF0B0D14))
                                ) {
                                    MainScreenContent(
                                        viewModel = viewModel,
                                        accentColor = accentColor,
                                        isAr = isAr
                                    )
                                }
                            }

                            // 3. Top Floating Voice Action Confirmation Banner (Glow Alert)
                            VoiceConfirmationBanner(viewModel = viewModel, accentColor = accentColor)

                            // 4. Custom Touch Screen Keyboard Panel (Anchored to bottom)
                            AnimatedKeyboardPanel(viewModel = viewModel, accentColor = accentColor, isAr = isAr)

                            // 5. Intelligent Voice Control System Panel Overlay
                            VoiceAssistantOverlay(viewModel = viewModel, accentColor = accentColor, isAr = isAr)
                        }
                    }
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            viewModel.requestLocationWeather()
        }
    }
}

@Composable
fun NavigationSidebar(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val activeScreen by viewModel.activeScreen.collectAsState()

    val navItems = listOf(
        NavigationItem("home", Icons.Default.Dashboard, if (isAr) "الرئيسية" else "Home"),
        NavigationItem("youtube", Icons.Default.PlayCircle, if (isAr) "يوتيوب" else "YouTube"),
        NavigationItem("maps", Icons.Default.Navigation, if (isAr) "الخرائط" else "Maps"),
        NavigationItem("obd", Icons.Default.Build, if (isAr) "الأعطال" else "OBD"),
        NavigationItem("climate", Icons.Default.Air, if (isAr) "المناخ" else "Climate"),
        NavigationItem("phone", Icons.Default.Phone, if (isAr) "الهاتف" else "Phone"),
        NavigationItem("settings", Icons.Default.Settings, if (isAr) "الإعدادات" else "Settings")
    )

    Column(
        modifier = Modifier
            .width(100.dp)
            .fillMaxHeight()
            .background(Color(0xFF0F111A))
            .border(
                width = if (isAr) 1.dp else 0.dp,
                color = if (isAr) Color.White.copy(alpha = 0.05f) else Color.Transparent
            )
            .border(
                width = if (!isAr) 1.dp else 0.dp,
                color = if (!isAr) Color.White.copy(alpha = 0.05f) else Color.Transparent
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Logo or Launcher Brand
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.1f))
                    .border(1.5.dp, accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Car Logo",
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "CAR LAUNCHER",
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Items Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            navItems.forEach { item ->
                val isSelected = activeScreen == item.id
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { viewModel.navigateTo(item.id) }
                        .testTag("nav_btn_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) accentColor else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = if (isSelected) Color.White else Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bottom Microphone Glowing Assistant Trigger
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1D2E))
                .border(2.dp, accentColor, CircleShape)
                .clickable { viewModel.toggleVoiceRecognition() }
                .testTag("voice_trigger_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Control",
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun MainScreenContent(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val activeScreen by viewModel.activeScreen.collectAsState()

    when (activeScreen) {
        "home" -> DashboardScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr,
            onNavigate = { viewModel.navigateTo(it) }
        )
        "youtube" -> YouTubeScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        "maps" -> MapsScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        "obd" -> DiagnosticsScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        "climate" -> ClimateScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        "phone" -> PhoneScreen(
            accentColor = accentColor,
            isAr = isAr
        )
        "settings" -> SettingsScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        "browser" -> WebBrowserScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            isAr = isAr
        )
        else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("System Error: Screen not found", color = Color.Red)
        }
    }
}

@Composable
fun VoiceConfirmationBanner(
    viewModel: LauncherViewModel,
    accentColor: Color
) {
    val bannerText by viewModel.voiceConfirmationBanner.collectAsState()

    AnimatedVisibility(
        visible = bannerText != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111422))
                .border(2.dp, accentColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = Color(0xFF00FF66),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = bannerText ?: "",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AnimatedKeyboardPanel(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val isKeyboardVisible by viewModel.isKeyboardVisible.collectAsState()
    val text by viewModel.keyboardText.collectAsState()

    AnimatedVisibility(
        visible = isKeyboardVisible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F111A))
                .border(width = 1.dp, color = accentColor.copy(alpha = 0.2f))
        ) {
            CustomKeyboard(
                accentColor = accentColor,
                currentText = text,
                onKeyClick = { viewModel.appendKeyboardText(it) },
                onBackspace = { viewModel.keyboardBackspace() },
                onSubmit = { viewModel.submitKeyboard() },
                onClose = { viewModel.hideKeyboard() },
                languageCode = if (isAr) "ar" else "en"
            )
        }
    }
}

// Stateful interactive Speech simulation overlay (Voice Assistant)
@Composable
fun VoiceAssistantOverlay(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val active by viewModel.voiceActive.collectAsState()
    val text by viewModel.voiceText.collectAsState()
    val feedback by viewModel.voiceFeedback.collectAsState()

    // Oscillating sine-wave animation for voice sound waves
    val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")
    val phaseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Manual test commands allowing users to tap and trigger actions instantly
    val mockCommands = listOf(
        Pair("تشغيل الموسيقى", "Play music"),
        Pair("إيقاف مؤقت", "Pause music"),
        Pair("اذهب إلى المطار", "Navigate to Airport"),
        Pair("افتح يوتيوب", "Open YouTube"),
        Pair("تغيير اللون إلى أخضر", "Change color to green"),
        Pair("تغيير اللون إلى أحمر", "Change color to red")
    )

    if (active) {
        Dialog(onDismissRequest = { viewModel.toggleVoiceRecognition() }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0F111A).copy(alpha = 0.98f),
                border = BorderStroke(1.5.dp, accentColor),
                modifier = Modifier
                    .width(480.dp)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isAr) "المساعد الصوتي الذكي للسيارة" else "Car Vocal Assistant AI",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    // Wave form simulation
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(Color(0xFF161928), RoundedCornerShape(12.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val waveWidth = size.width
                            val waveHeight = size.height
                            val wavePath = Path()

                            wavePath.moveTo(0f, waveHeight / 2)
                            for (x in 0..waveWidth.toInt() step 5) {
                                val normalizedX = x.toFloat() / waveWidth
                                val sineVal = sin(normalizedX * 4 * Math.PI + phaseOffset)
                                val y = (waveHeight / 2) + (sineVal * 20.dp.toPx()).toFloat()
                                wavePath.lineTo(x.toFloat(), y)
                            }

                            drawPath(
                                path = wavePath,
                                color = accentColor,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Captured text block
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (text.isEmpty()) (if (isAr) "تكلم الآن..." else "Listening... Speak now.") else "\"$text\"",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = feedback,
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Divider(color = Color.White.copy(alpha = 0.08f))

                    // Simulated click commands for perfect compatibility & fast testing
                    Text(
                        text = if (isAr) "أو انقر لتجربة الأوامر الصوتية السريعة:" else "Or tap to simulate testing vocal commands:",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(130.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(mockCommands) { (ar, en) ->
                            val cmd = if (isAr) ar else en
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E2235))
                                    .clickable { viewModel.submitVoiceCommand(cmd) }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cmd,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.toggleVoiceRecognition() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1925)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isAr) "إلغاء المساعد" else "Cancel Assistant", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val id: String,
    val icon: ImageVector,
    val label: String
)
