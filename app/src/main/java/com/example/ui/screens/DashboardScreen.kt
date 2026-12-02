package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Shortcut
import com.example.ui.LauncherViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DashboardScreen(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean,
    onNavigate: (String) -> Unit
) {
    val shortcuts by viewModel.shortcutsState.collectAsState()
    val isEditing by viewModel.isEditingShortcuts.collectAsState()

    // Dialog flags
    var showAddShortcutDialog by remember { mutableStateOf(false) }
    var showFolderDialogItem by remember { mutableStateOf<Shortcut?>(null) }
    var folderNameInput by remember { mutableStateOf("") }
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D14))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Column: Clock, Weather, live Speedometer (35% width)
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Widget 1: Speedometer Gauge + Clock
            SpeedometerAndClockWidget(viewModel, accentColor, isAr)

            // Widget 2: Weather Info
            WeatherWidget(viewModel, accentColor, isAr)
        }

        // Right Column: Music & Shortcuts Grid (65% width)
        Column(
            modifier = Modifier
                .weight(2.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Widget 3: Music Player Widget
            MusicPlayerWidget(viewModel, accentColor, isAr, onNavigate)

            // Widget 4: Customizable Shortcuts Grid Header and List
            ShortcutsGridWidget(
                shortcuts = shortcuts,
                isEditing = isEditing,
                accentColor = accentColor,
                isAr = isAr,
                onAddClick = { showAddShortcutDialog = true },
                onCreateFolderClick = { showCreateFolderDialog = true },
                onEditToggle = { viewModel.toggleEditingShortcuts() },
                onShortcutClick = { shortcut ->
                    if (shortcut.iconName == "folder") {
                        showFolderDialogItem = shortcut
                    } else {
                        val route = when (shortcut.iconName) {
                            "youtube" -> "youtube"
                            "maps" -> "maps"
                            "climate" -> "climate"
                            "obd" -> "obd"
                            "phone" -> "phone"
                            "browser" -> "browser"
                            "settings" -> "settings"
                            else -> "home"
                        }
                        onNavigate(route)
                    }
                },
                onMoveLeft = { index -> viewModel.swapShortcuts(index, index - 1) },
                onMoveRight = { index -> viewModel.swapShortcuts(index, index + 1) },
                onDelete = { shortcut -> viewModel.deleteShortcut(shortcut) }
            )
        }
    }

    // Add Shortcut Dialog
    if (showAddShortcutDialog) {
        AddShortcutDialog(
            isAr = isAr,
            accentColor = accentColor,
            onDismiss = { showAddShortcutDialog = false },
            onAdd = { labelEn, labelAr, icon ->
                viewModel.addCustomShortcut(labelEn, labelAr, icon)
                showAddShortcutDialog = false
            }
        )
    }

    // Create Folder Dialog
    if (showCreateFolderDialog) {
        CreateFolderDialog(
            isAr = isAr,
            accentColor = accentColor,
            onDismiss = { showCreateFolderDialog = false },
            onSave = { folderTitle ->
                viewModel.addCustomShortcut(folderTitle, folderTitle, "folder")
                showCreateFolderDialog = false
            }
        )
    }

    // Folder View Dialog
    showFolderDialogItem?.let { folder ->
        FolderViewDialog(
            folder = folder,
            shortcuts = shortcuts,
            isAr = isAr,
            accentColor = accentColor,
            onDismiss = { showFolderDialogItem = null },
            onShortcutClick = { shortcut ->
                val route = when (shortcut.iconName) {
                    "youtube" -> "youtube"
                    "maps" -> "maps"
                    "climate" -> "climate"
                    "obd" -> "obd"
                    "phone" -> "phone"
                    "browser" -> "browser"
                    "settings" -> "settings"
                    else -> "home"
                }
                onNavigate(route)
                showFolderDialogItem = null
            },
            onRemoveFromFolder = { shortcut ->
                viewModel.updateShortcut(shortcut.copy(folderName = null))
            },
            onAddToFolderList = shortcuts.filter { it.folderName == null && it.id != folder.id && it.iconName != "folder" },
            onAddToFolder = { shortcut ->
                viewModel.updateShortcut(shortcut.copy(folderName = folder.labelEn))
            }
        )
    }
}

@Composable
fun ColumnScope.SpeedometerAndClockWidget(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val speed by viewModel.currentSpeed.collectAsState()
    var timeString by remember { mutableStateOf("") }
    var dateString by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM", Locale(if (isAr) "ar" else "en"))
        while (true) {
            val now = Calendar.getInstance().time
            timeString = timeFormat.format(now)
            dateString = dateFormat.format(now)
            delay(1000)
        }
    }

    // Infinite float for speedometer neon glowing effect
    val infiniteTransition = rememberInfiniteTransition(label = "neon")
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1.3f)
            .background(Color(0xFF111422), RoundedCornerShape(16.dp))
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Speedometer Arc Gauge
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    // Draw outer dim arc background
                    drawArc(
                        color = Color(0xFF1B1E30),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Draw progress speed arc
                    val speedMax = 220f
                    val sweepAngle = (speed.toFloat() / speedMax) * 270f
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor.copy(alpha = 0.4f), accentColor, accentColor),
                            center = Offset(size.width / 2, size.height / 2)
                        ),
                        startAngle = 135f,
                        sweepAngle = sweepAngle.coerceAtMost(270f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Draw glowing pointer
                    val angleRad = Math.toRadians((135f + sweepAngle).toDouble())
                    val radius = (size.width / 2) - strokeWidth
                    val x = (size.width / 2) + radius * cos(angleRad).toFloat()
                    val y = (size.height / 2) + radius * sin(angleRad).toFloat()
                    drawCircle(
                        color = accentColor,
                        radius = 6.dp.toPx() * glowIntensity,
                        center = Offset(x, y)
                    )
                }

                // Text in center of dial
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$speed",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (isAr) "كم/س" else "km/h",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Digital Clock
            Text(
                text = timeString,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.testTag("home_clock")
            )

            Text(
                text = dateString,
                fontSize = 12.sp,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ColumnScope.WeatherWidget(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    val temp by viewModel.weatherTemp.collectAsState()
    val minMax by viewModel.weatherMinMax.collectAsState()
    val status by viewModel.weatherStatus.collectAsState()
    val city by viewModel.weatherCity.collectAsState()

    val weatherIcon = when (status) {
        "Sunny" -> Icons.Default.WbSunny
        "Cloudy" -> Icons.Default.Cloud
        "Rainy" -> Icons.Default.Thunderstorm
        "Snowy" -> Icons.Default.AcUnit
        else -> Icons.Default.WbCloudy
    }

    val weatherStatusLocalized = when (status) {
        "Sunny" -> if (isAr) "مشمس" else "Sunny"
        "Cloudy" -> if (isAr) "غائم جزئياً" else "Partly Cloudy"
        "Rainy" -> if (isAr) "ممطر" else "Rainy"
        "Snowy" -> if (isAr) "تساقط ثلوج" else "Snowy"
        else -> if (isAr) "غائم" else "Overcast"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(0.7f)
            .background(Color(0xFF111422), RoundedCornerShape(16.dp))
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (isAr) "الطقس الحالي" else "Current Weather",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = city,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$temp°C",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "↓${minMax.first}° ↑${minMax.second}°",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = status,
                    tint = accentColor,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = weatherStatusLocalized,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun MusicPlayerWidget(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean,
    onNavigate: (String) -> Unit
) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val track by viewModel.currentTrack.collectAsState()
    val progress by viewModel.trackProgress.collectAsState()

    // Animation for spinning vinyl album art
    val rotationAngle by animateFloatAsState(
        targetValue = if (isPlaying) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_spin"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(105.dp)
            .background(Color(0xFF111422), RoundedCornerShape(16.dp))
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art Vinyl Disc drawing
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF07080F))
                    .border(2.dp, accentColor.copy(alpha = 0.3f), CircleShape)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                // Vinyl grooves
                Canvas(modifier = Modifier.fillMaxSize().rotate(if (isPlaying) rotationAngle else 0f)) {
                    drawCircle(color = Color(0xFF151824), radius = size.width / 2.2f, style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = Color(0xFF212536), radius = size.width / 3f, style = Stroke(width = 1.dp.toPx()))
                    // Inner vinyl sticker
                    drawCircle(color = accentColor, radius = size.width / 5f)
                    // Core spindle hole
                    drawCircle(color = Color(0xFF07080F), radius = size.width / 15f)
                }
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Music",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Metadata & Seeker & Play controls
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Large music controller play/pause buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { viewModel.previousTrack() }) {
                            Icon(
                                imageVector = if (isAr) Icons.Default.SkipNext else Icons.Default.SkipPrevious,
                                contentDescription = "Prev",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Play/Pause Floating Circle Button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .clickable { viewModel.togglePlayPause() }
                                .testTag("play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(onClick = { viewModel.nextTrack() }) {
                            Icon(
                                imageVector = if (isAr) Icons.Default.SkipPrevious else Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Custom Linear Progress Seeker
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accentColor,
                    trackColor = Color(0xFF1B1E30)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val currentSec = (progress * track.durationSeconds).toInt()
                    val totalSec = track.durationSeconds
                    Text(
                        text = String.format("%02d:%02d", currentSec / 60, currentSec % 60),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = String.format("%02d:%02d", totalSec / 60, totalSec % 60),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun ColumnScope.ShortcutsGridWidget(
    shortcuts: List<Shortcut>,
    isEditing: Boolean,
    accentColor: Color,
    isAr: Boolean,
    onAddClick: () -> Unit,
    onCreateFolderClick: () -> Unit,
    onEditToggle: () -> Unit,
    onShortcutClick: (Shortcut) -> Unit,
    onMoveLeft: (Int) -> Unit,
    onMoveRight: (Int) -> Unit,
    onDelete: (Shortcut) -> Unit
) {
    // We display top-level shortcuts (folderName == null)
    val topLevelShortcuts = shortcuts.filter { it.folderName == null }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .background(Color(0xFF111422), RoundedCornerShape(16.dp))
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "تطبيقات القيادة والترفيه" else "Automotive Shortcuts",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isEditing) {
                        // Create Folder Button
                        Button(
                            onClick = onCreateFolderClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF21253C)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "Folder", modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "مجلد جديد" else "New Folder", fontSize = 11.sp, color = Color.White)
                        }

                        // Add Custom App Button
                        Button(
                            onClick = onAddClick,
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp), tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "إضافة اختصار" else "Add Shortcut", fontSize = 11.sp, color = Color.Black)
                        }
                    }

                    // Edit button
                    Button(
                        onClick = onEditToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEditing) Color(0xFFE91E63) else Color(0xFF1F2338)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = if (isEditing) (if (isAr) "حفظ" else "Save") else (if (isAr) "تخصيص" else "Edit"),
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Short Cut Grid Layout (2 rows, flexible columns)
            if (topLevelShortcuts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (isAr) "لا توجد تطبيقات مضافة" else "No shortcuts added yet", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(topLevelShortcuts) { index, shortcut ->
                        val iconVector = when (shortcut.iconName) {
                            "youtube" -> Icons.Default.PlayCircle
                            "maps" -> Icons.Default.Navigation
                            "climate" -> Icons.Default.Air
                            "obd" -> Icons.Default.Build
                            "phone" -> Icons.Default.Phone
                            "browser" -> Icons.Default.Language
                            "settings" -> Icons.Default.Settings
                            "voice" -> Icons.Default.Mic
                            "folder" -> Icons.Default.Folder
                            "camera" -> Icons.Default.Videocam
                            "calendar" -> Icons.Default.CalendarToday
                            "calculator" -> Icons.Default.Calculate
                            else -> Icons.Default.Apps
                        }

                        // Check if this item is grouped into another folder in local
                        Box(
                            modifier = Modifier
                                .height(82.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF181C2E))
                                .border(
                                    width = 1.dp,
                                    color = if (isEditing) Color(0xFFE91E63).copy(alpha = 0.5f) else accentColor.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (!isEditing) {
                                        onShortcutClick(shortcut)
                                    }
                                }
                                .padding(6.dp)
                                .testTag("shortcut_item_${shortcut.iconName}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Close button if editing
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isEditing) {
                                        // Move controls
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (index > 0) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowBack,
                                                    contentDescription = "Move back",
                                                    tint = Color.LightGray,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { onMoveLeft(index) }
                                                )
                                            }
                                            if (index < topLevelShortcuts.size - 1) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = "Move forward",
                                                    tint = Color.LightGray,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { onMoveRight(index) }
                                                )
                                            }
                                        }

                                        // Delete button
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFE91E63),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onDelete(shortcut) }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }

                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = shortcut.labelEn,
                                    tint = if (shortcut.iconName == "folder") Color(0xFFFFC107) else accentColor,
                                    modifier = Modifier.size(28.dp)
                                )

                                Text(
                                    text = if (isAr) shortcut.labelAr else shortcut.labelEn,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Add Shortcut Dialog Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddShortcutDialog(
    isAr: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleAr by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("browser") }

    val icons = listOf(
        Pair("browser", Icons.Default.Language),
        Pair("phone", Icons.Default.Phone),
        Pair("camera", Icons.Default.Videocam),
        Pair("calendar", Icons.Default.CalendarToday),
        Pair("calculator", Icons.Default.Calculate),
        Pair("climate", Icons.Default.Air),
        Pair("obd", Icons.Default.Build)
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF141724),
            modifier = Modifier
                .width(420.dp)
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isAr) "إضافة اختصار جديد للسيارة" else "Add New Car Shortcut",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                TextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text("English Title") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E2235),
                        unfocusedContainerColor = Color(0xFF1E2235),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("العنوان باللغة العربية") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E2235),
                        unfocusedContainerColor = Color(0xFF1E2235),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (isAr) "اختر الأيقونة المناسبة:" else "Select Custom Icon:",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    icons.forEach { (name, iconVector) ->
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedIcon == name) accentColor else Color(0xFF1E2235))
                                .clickable { selectedIcon = name }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = name,
                                tint = if (selectedIcon == name) Color.Black else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isAr) "إلغاء" else "Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (titleEn.isNotBlank() && titleAr.isNotBlank()) {
                                onAdd(titleEn, titleAr, selectedIcon)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Text(if (isAr) "إضافة" else "Add", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Create Folder Dialog Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateFolderDialog(
    isAr: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var folderTitle by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF141724),
            modifier = Modifier
                .width(360.dp)
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isAr) "إنشاء مجلد للتطبيقات" else "Create Shortcuts Folder",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                TextField(
                    value = folderTitle,
                    onValueChange = { folderTitle = it },
                    label = { Text(if (isAr) "اسم المجلد" else "Folder Name") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E2235),
                        unfocusedContainerColor = Color(0xFF1E2235),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isAr) "إلغاء" else "Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (folderTitle.isNotBlank()) {
                                onSave(folderTitle)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Text(if (isAr) "إنشاء" else "Create", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Folder View Details and items management Composable
@Composable
fun FolderViewDialog(
    folder: Shortcut,
    shortcuts: List<Shortcut>,
    isAr: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onShortcutClick: (Shortcut) -> Unit,
    onRemoveFromFolder: (Shortcut) -> Unit,
    onAddToFolderList: List<Shortcut>,
    onAddToFolder: (Shortcut) -> Unit
) {
    val folderItems = shortcuts.filter { it.folderName == folder.labelEn }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF111422),
            modifier = Modifier
                .width(460.dp)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (isAr) "مجلد: " else "Folder: "} ${if (isAr) folder.labelAr else folder.labelEn}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Grid of items in this folder
                Text(
                    text = if (isAr) "التطبيقات داخل المجلد:" else "Apps in this Folder:",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                if (folderItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Color(0xFF1E2235), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isAr) "المجلد فارغ حالياً" else "Folder is empty", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(folderItems) { _, shortcut ->
                            val iconVector = when (shortcut.iconName) {
                                "youtube" -> Icons.Default.PlayCircle
                                "maps" -> Icons.Default.Navigation
                                "climate" -> Icons.Default.Air
                                "obd" -> Icons.Default.Build
                                "phone" -> Icons.Default.Phone
                                "browser" -> Icons.Default.Language
                                "settings" -> Icons.Default.Settings
                                else -> Icons.Default.Apps
                            }

                            Box(
                                modifier = Modifier
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E2235))
                                    .clickable { onShortcutClick(shortcut) }
                                    .padding(4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        Icon(
                                            imageVector = Icons.Default.RemoveCircle,
                                            contentDescription = "Remove from folder",
                                            tint = Color(0xFFE91E63),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onRemoveFromFolder(shortcut) }
                                        )
                                    }

                                    Icon(iconVector, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = if (isAr) shortcut.labelAr else shortcut.labelEn,
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Option to add items to this folder
                if (onAddToFolderList.isNotEmpty()) {
                    Divider(color = Color(0xFF242B44))
                    Text(
                        text = if (isAr) "إضافة تطبيقات للمجلد:" else "Add Shortcuts to Folder:",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 110.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(onAddToFolderList) { _, shortcut ->
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF242B44))
                                    .clickable { onAddToFolder(shortcut) }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isAr) shortcut.labelAr else shortcut.labelEn,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
