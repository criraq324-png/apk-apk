package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.LauncherViewModel

data class YouTubeVideo(
    val id: String,
    val title: String,
    val duration: String,
    val category: String,
    val embedUrl: String = "https://www.youtube.com/embed/$id?autoplay=1&mute=0&controls=1"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeScreen(
    viewModel: LauncherViewModel,
    accentColor: Color,
    isAr: Boolean
) {
    // List of functional real online YouTube video links
    val presetVideos = listOf(
        YouTubeVideo("L_LUpnjgPso", "Chill Synthwave Drive - Neon Skyline Mix", "1:20:00", if (isAr) "موسيقى هادئة" else "Chill Music"),
        YouTubeVideo("tntOCGkgt98", "Real 4K Night Driving - Tokyo Highway Tour", "45:30", if (isAr) "رحلات قيادة" else "Driving Tours"),
        YouTubeVideo("9Ch9g8fW_H0", "Formula 1 Hot Lap - Red Bull Racing Monaco", "03:15", if (isAr) "رياضة سيارات" else "Motorsport"),
        YouTubeVideo("dQw4w9WgXcQ", "Never Gonna Give You Up - High Definition Remaster", "03:32", if (isAr) "كلاسيكيات" else "Classics"),
        YouTubeVideo("3JZ_D3E2hRE", "Tesla Autopilot FSD 12 - San Francisco Streets Test", "15:45", if (isAr) "تقنيات السيارات" else "Automotive Tech")
    )

    var currentVideo by remember { mutableStateOf(presetVideos[0]) }
    var searchQuery by remember { mutableStateOf("") }
    val isKeyboardVisible by viewModel.isKeyboardVisible.collectAsState()

    // Filter list based on search
    val filteredVideos = presetVideos.filter {
        it.title.lowercase().contains(searchQuery.lowercase()) ||
        it.category.lowercase().contains(searchQuery.lowercase())
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D14))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Column: Video List & Search (40% width)
        Column(
            modifier = Modifier
                .weight(1.5f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // High contrast Search Bar with Keyboard binding
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable {
                        viewModel.openKeyboard(
                            target = "youtube_search",
                            initialText = searchQuery,
                            onSubmit = { result -> searchQuery = result }
                        )
                    }
                    .testTag("youtube_search_field"),
                enabled = false, // Let keyboard handle typing cleanly
                placeholder = {
                    Text(
                        if (isAr) "ابحث عن قنوات أو مقاطع فيديو..." else "Search channels or videos...",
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
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF111422),
                    unfocusedContainerColor = Color(0xFF111422),
                    disabledContainerColor = Color(0xFF111422),
                    focusedIndicatorColor = accentColor,
                    unfocusedIndicatorColor = accentColor.copy(alpha = 0.3f),
                    disabledIndicatorColor = accentColor.copy(alpha = 0.3f),
                    disabledTextColor = Color.White
                )
            )

            Text(
                text = if (isAr) "مقاطع فيديو مقترحة للقيادة" else "Recommended Driving Videos",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(start = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredVideos) { video ->
                    val isSelected = video.id == currentVideo.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF1E2235) else Color(0xFF111422))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) accentColor else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { currentVideo = video }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mock Video thumbnail icon
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) accentColor else Color(0xFF1E2235)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isSelected) Color.Black else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = video.category,
                                    color = accentColor.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = video.duration,
                                    color = Color.LightGray,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Live Web Video Player Pane (60% width)
        Column(
            modifier = Modifier
                .weight(2.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Actual Online WebView Stream Player
                OnlineYouTubePlayer(videoUrl = currentVideo.embedUrl)
            }

            // Info Bar below video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111422), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "Playing",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = currentVideo.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 240.dp)
                        )
                        Text(
                            text = if (isAr) "مشغل فيديو السيارة الذكي أونلاين" else "Automotive Online Video Streamer",
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFF0000).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFF0000), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE STREAM",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OnlineYouTubePlayer(videoUrl: String) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                settings.apply {
                    javaScriptEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    domStorageEnabled = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
            }
        },
        update = { webView ->
            webView.loadUrl(videoUrl)
        },
        modifier = Modifier.fillMaxSize()
    )
}
