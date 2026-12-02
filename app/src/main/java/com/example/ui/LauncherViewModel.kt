package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.content.Intent
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.LauncherSettings
import com.example.data.LauncherRepository
import com.example.data.Shortcut
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = LauncherRepository(db.launcherDao())

    // Language and UI styling configurations
    val settingsState: StateFlow<LauncherSettings> = repository.settings
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LauncherSettings()
        )

    val shortcutsState: StateFlow<List<Shortcut>> = repository.shortcuts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active screen navigation: "home", "youtube", "maps", "obd", "climate", "settings", "phone"
    private val _activeScreen = MutableStateFlow("home")
    val activeScreen: StateFlow<String> = _activeScreen.asStateFlow()

    fun navigateTo(screen: String) {
        _activeScreen.value = screen
        // If switching screens, close keyboard
        hideKeyboard()
    }

    // Music Player State
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    val playlist = listOf(
        Track("Midnight Drive", "Neon Retro", "https://example.com/art1.jpg", 210),
        Track("Desert Highway", "Oasis Pulse", "https://example.com/art2.jpg", 185),
        Track("City Skyline", "Lofi Drift", "https://example.com/art3.jpg", 240)
    )

    val currentTrack = _currentTrackIndex.map { playlist[it] }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = playlist[0]
    )

    private val _trackProgress = MutableStateFlow(0f)
    val trackProgress: StateFlow<Float> = _trackProgress.asStateFlow()

    // Real or Simulated Weather State
    private val _weatherTemp = MutableStateFlow(32)
    val weatherTemp: StateFlow<Int> = _weatherTemp.asStateFlow()

    private val _weatherMinMax = MutableStateFlow(Pair(24, 38))
    val weatherMinMax: StateFlow<Pair<Int, Int>> = _weatherMinMax.asStateFlow()

    private val _weatherStatus = MutableStateFlow("Sunny") // Sunny, Cloudy, Rainy, Stormy, Wind
    val weatherStatus: StateFlow<String> = _weatherStatus.asStateFlow()

    private val _weatherCity = MutableStateFlow("Riyadh")
    val weatherCity: StateFlow<String> = _weatherCity.asStateFlow()

    // Live Speedometer Simulation
    private val _currentSpeed = MutableStateFlow(0)
    val currentSpeed: StateFlow<Int> = _currentSpeed.asStateFlow()

    // Custom Keyboard Binder State
    private val _keyboardInputTarget = MutableStateFlow<String?>("") // Identify target search (e.g. "youtube_search", "map_search", "folder_name")
    val keyboardInputTarget: StateFlow<String?> = _keyboardInputTarget.asStateFlow()

    private val _keyboardText = MutableStateFlow("")
    val keyboardText: StateFlow<String> = _keyboardText.asStateFlow()

    private val _isKeyboardVisible = MutableStateFlow(false)
    val isKeyboardVisible: StateFlow<Boolean> = _isKeyboardVisible.asStateFlow()

    // Custom Callback for Keyboard Submission
    private var onKeyboardSubmitAction: ((String) -> Unit)? = null

    // Voice Control State
    private val _voiceActive = MutableStateFlow(false)
    val voiceActive: StateFlow<Boolean> = _voiceActive.asStateFlow()

    private val _voiceText = MutableStateFlow("")
    val voiceText: StateFlow<String> = _voiceText.asStateFlow()

    private val _voiceFeedback = MutableStateFlow("")
    val voiceFeedback: StateFlow<String> = _voiceFeedback.asStateFlow()

    private val _voiceConfirmationBanner = MutableStateFlow<String?>(null)
    val voiceConfirmationBanner: StateFlow<String?> = _voiceConfirmationBanner.asStateFlow()

    // Maps Navigation State
    private val _mapDestination = MutableStateFlow<String?>(null)
    val mapDestination: StateFlow<String?> = _mapDestination.asStateFlow()

    private val _mapSearchQuery = MutableStateFlow("")
    val mapSearchQuery: StateFlow<String> = _mapSearchQuery.asStateFlow()

    private val _navInstructions = MutableStateFlow("")
    val navInstructions: StateFlow<String> = _navInstructions.asStateFlow()

    // YouTube Streaming State
    private val _youtubeSearchQuery = MutableStateFlow("")
    val youtubeSearchQuery: StateFlow<String> = _youtubeSearchQuery.asStateFlow()

    private val _youtubeVideoUrl = MutableStateFlow<String?>(null)
    val youtubeVideoUrl: StateFlow<String?> = _youtubeVideoUrl.asStateFlow()

    // Folder & Group Customization state
    private val _isEditingShortcuts = MutableStateFlow(false)
    val isEditingShortcuts: StateFlow<Boolean> = _isEditingShortcuts.asStateFlow()

    // Climate Control States
    private val _driverTemp = MutableStateFlow(22.0f)
    val driverTemp: StateFlow<Float> = _driverTemp.asStateFlow()

    private val _passengerTemp = MutableStateFlow(21.5f)
    val passengerTemp: StateFlow<Float> = _passengerTemp.asStateFlow()

    private val _fanSpeed = MutableStateFlow(3)
    val fanSpeed: StateFlow<Int> = _fanSpeed.asStateFlow()

    private val _acMode = MutableStateFlow("face") // face, feet, windshield
    val acMode: StateFlow<String> = _acMode.asStateFlow()

    // Diagnostics State
    private val _diagnosticsScanning = MutableStateFlow(false)
    val diagnosticsScanning: StateFlow<Boolean> = _diagnosticsScanning.asStateFlow()

    private val _diagnosticsReport = MutableStateFlow<List<String>>(emptyList())
    val diagnosticsReport: StateFlow<List<String>> = _diagnosticsReport.asStateFlow()

    // Timer jobs
    private var simulationJob: Job? = null
    private val locationManager by lazy {
        application.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    init {
        startSimulation()
        requestLocationWeather()
    }

    private fun startSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            var speedTarget = 90
            var tick = 0
            while (true) {
                delay(1000)
                tick++

                // Simulate Car Speed (fluctuating realistic speed when driving)
                if (_isPlaying.value || _mapDestination.value != null) {
                    val current = _currentSpeed.value
                    if (current < speedTarget) {
                        _currentSpeed.value = current + (1..4).random()
                    } else if (current > speedTarget) {
                        _currentSpeed.value = current - (1..3).random()
                    }
                    if (tick % 10 == 0) {
                        speedTarget = (60..120).random()
                    }
                } else {
                    // Car stopped
                    if (_currentSpeed.value > 0) {
                        _currentSpeed.value = maxOf(0, _currentSpeed.value - 10)
                    }
                }

                // Simulate track progress
                if (_isPlaying.value) {
                    val currentProgress = _trackProgress.value
                    val duration = currentTrack.value.durationSeconds
                    var nextProgress = currentProgress + (1f / duration)
                    if (nextProgress >= 1f) {
                        nextProgress = 0f
                        nextTrack()
                    }
                    _trackProgress.value = nextProgress
                }

                // Simulate navigation guidelines
                if (_mapDestination.value != null) {
                    val dest = _mapDestination.value ?: ""
                    val steps = when (settingsState.value.languageCode) {
                        "ar" -> listOf(
                            "انعطف يميناً بعد 200 متر نحو $dest",
                            "استمر مستقيماً لمسافة 1.5 كم",
                            "اسلك المخرج الأيمن نحو الطريق السريع",
                            "الوجهة $dest تقع على اليمين بعد 500 متر"
                        )
                        else -> listOf(
                            "Turn right in 200m towards $dest",
                            "Continue straight for 1.5 km",
                            "Take the right exit to Highway 40",
                            "Destination $dest is on your right in 500m"
                        )
                    }
                    val currentStepIndex = (tick / 8) % steps.size
                    _navInstructions.value = steps[currentStepIndex]
                }
            }
        }
    }

    // Language Selector
    fun changeLanguage(langCode: String) {
        viewModelScope.launch {
            val currentSettings = repository.getSettings()
            repository.updateSettings(currentSettings.copy(languageCode = langCode))
        }
    }

    // Color Theme Picker
    fun changeAccentColor(colorHex: String) {
        viewModelScope.launch {
            val currentSettings = repository.getSettings()
            repository.updateSettings(currentSettings.copy(accentColorHex = colorHex))
        }
    }

    // Music control methods
    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun nextTrack() {
        _currentTrackIndex.value = (_currentTrackIndex.value + 1) % playlist.size
        _trackProgress.value = 0f
    }

    fun previousTrack() {
        var prev = _currentTrackIndex.value - 1
        if (prev < 0) prev = playlist.size - 1
        _currentTrackIndex.value = prev
        _trackProgress.value = 0f
    }

    // Custom Keyboard Trigger and Actions
    fun openKeyboard(target: String, initialText: String, onSubmit: (String) -> Unit) {
        _keyboardInputTarget.value = target
        _keyboardText.value = initialText
        onKeyboardSubmitAction = onSubmit
        _isKeyboardVisible.value = true
    }

    fun hideKeyboard() {
        _isKeyboardVisible.value = false
        _keyboardInputTarget.value = null
    }

    fun appendKeyboardText(char: String) {
        _keyboardText.value += char
    }

    fun keyboardBackspace() {
        val current = _keyboardText.value
        if (current.isNotEmpty()) {
            _keyboardText.value = current.substring(0, current.length - 1)
        }
    }

    fun submitKeyboard() {
        val text = _keyboardText.value
        onKeyboardSubmitAction?.invoke(text)
        hideKeyboard()
    }

    fun clearKeyboardText() {
        _keyboardText.value = ""
    }

    // Shortcut Reordering and Modification
    fun toggleEditingShortcuts() {
        _isEditingShortcuts.value = !_isEditingShortcuts.value
    }

    fun addCustomShortcut(nameEn: String, nameAr: String, icon: String) {
        viewModelScope.launch {
            val current = shortcutsState.value
            val nextIndex = current.size
            val newShortcut = Shortcut(
                labelEn = nameEn,
                labelAr = nameAr,
                iconName = icon,
                orderIndex = nextIndex,
                isSystem = false
            )
            repository.insertShortcut(newShortcut)
        }
    }

    fun updateShortcut(shortcut: Shortcut) {
        viewModelScope.launch {
            repository.updateShortcut(shortcut)
        }
    }

    fun deleteShortcut(shortcut: Shortcut) {
        viewModelScope.launch {
            repository.deleteShortcut(shortcut)
            // Re-order remaining shortcuts
            reorderShortcutsAfterDeletion()
        }
    }

    private suspend fun reorderShortcutsAfterDeletion() {
        val remaining = shortcutsState.value
        remaining.forEachIndexed { index, shortcut ->
            repository.updateShortcut(shortcut.copy(orderIndex = index))
        }
    }

    fun swapShortcuts(fromIndex: Int, toIndex: Int) {
        val list = shortcutsState.value.toMutableList()
        if (fromIndex in list.indices && toIndex in list.indices) {
            val item1 = list[fromIndex]
            val item2 = list[toIndex]
            viewModelScope.launch {
                repository.updateShortcut(item1.copy(orderIndex = toIndex))
                repository.updateShortcut(item2.copy(orderIndex = fromIndex))
            }
        }
    }

    // Dynamic Location-based weather retrieval
    @SuppressLint("MissingPermission")
    fun requestLocationWeather() {
        try {
            val hasGps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val hasNetwork = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            val provider = when {
                hasGps -> LocationManager.GPS_PROVIDER
                hasNetwork -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (provider != null) {
                locationManager.requestSingleUpdate(provider, object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        fetchRealWeather(location.latitude, location.longitude)
                    }
                    override fun onStatusChanged(p0: String?, p1: Int, p2: Bundle?) {}
                    override fun onProviderEnabled(p0: String) {}
                    override fun onProviderDisabled(p0: String) {}
                }, null)
            }
        } catch (e: Exception) {
            Log.e("CarLauncher", "Error getting location: ${e.message}")
        }
    }

    private fun fetchRealWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val url = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current_weather=true&daily=temperature_2m_max,temperature_2m_min&timezone=auto"
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                val body = response.body?.string()
                if (body != null) {
                    val json = JSONObject(body)
                    val currentWeather = json.getJSONObject("current_weather")
                    val temp = currentWeather.getDouble("temperature").toInt()
                    val weatherCode = currentWeather.getInt("weathercode")

                    val daily = json.getJSONObject("daily")
                    val maxTemp = daily.getJSONArray("temperature_2m_max").getDouble(0).toInt()
                    val minTemp = daily.getJSONArray("temperature_2m_min").getDouble(0).toInt()

                    val statusStr = when (weatherCode) {
                        0 -> "Sunny"
                        1, 2, 3 -> "Cloudy"
                        45, 48 -> "Fog"
                        51, 53, 55, 61, 63, 65 -> "Rainy"
                        71, 73, 75, 77, 85, 86 -> "Snowy"
                        95, 96, 99 -> "Stormy"
                        else -> "Sunny"
                    }

                    _weatherTemp.value = temp
                    _weatherMinMax.value = Pair(minTemp, maxTemp)
                    _weatherStatus.value = statusStr
                    _weatherCity.value = "Local Location"
                }
            } catch (e: Exception) {
                Log.e("CarLauncher", "Weather fetch error: ${e.message}")
            }
        }
    }

    // Voice Control commands parsing & execution
    fun toggleVoiceRecognition() {
        if (_voiceActive.value) {
            _voiceActive.value = false
        } else {
            _voiceActive.value = true
            _voiceText.value = ""
            _voiceFeedback.value = "جاري الاستماع... / Listening..."
        }
    }

    fun submitVoiceCommand(command: String) {
        _voiceText.value = command
        val cmd = command.lowercase(Locale.getDefault()).trim()
        val isAr = settingsState.value.languageCode == "ar"

        when {
            // Music controls
            cmd.contains("تشغيل") || cmd.contains("play") -> {
                _isPlaying.value = true
                showConfirmation(if (isAr) "تم تشغيل الموسيقى" else "Playing music")
                _voiceFeedback.value = if (isAr) "تم التشغيل" else "Playing"
            }
            cmd.contains("إيقاف") || cmd.contains("pause") || cmd.contains("stop") -> {
                _isPlaying.value = false
                showConfirmation(if (isAr) "تم إيقاف الموسيقى مؤقتاً" else "Music paused")
                _voiceFeedback.value = if (isAr) "تم الإيقاف" else "Paused"
            }
            cmd.contains("التالي") || cmd.contains("next") -> {
                nextTrack()
                showConfirmation(if (isAr) "الأغنية التالية" else "Playing next track")
                _voiceFeedback.value = if (isAr) "تم التخطي" else "Skipped"
            }
            // Navigate commands
            cmd.contains("انتقل") || cmd.contains("اذهب إلى") || cmd.contains("navigate") || cmd.contains("go to") -> {
                val dest = command.split(Regex("(?i)(إلى|الى|to)"))
                val destination = if (dest.size > 1) dest[1].trim() else "Downtown"
                _mapDestination.value = destination
                _activeScreen.value = "maps"
                showConfirmation(if (isAr) "بدء الملاحة إلى $destination" else "Navigating to $destination")
                _voiceFeedback.value = if (isAr) "جاري بدء الملاحة" else "Starting navigation"
            }
            // Open core apps
            cmd.contains("يوتيوب") || cmd.contains("youtube") -> {
                _activeScreen.value = "youtube"
                showConfirmation(if (isAr) "تم فتح يوتيوب" else "Opened YouTube")
                _voiceFeedback.value = if (isAr) "تم الفتح" else "Opened"
            }
            cmd.contains("خرائط") || cmd.contains("الخرائط") || cmd.contains("maps") || cmd.contains("map") -> {
                _activeScreen.value = "maps"
                showConfirmation(if (isAr) "تم فتح الخرائط" else "Opened Maps")
                _voiceFeedback.value = if (isAr) "تم الفتح" else "Opened"
            }
            cmd.contains("إعدادات") || cmd.contains("settings") -> {
                _activeScreen.value = "settings"
                showConfirmation(if (isAr) "تم فتح الإعدادات" else "Opened Settings")
                _voiceFeedback.value = if (isAr) "تم الفتح" else "Opened"
            }
            cmd.contains("المناخ") || cmd.contains("تكييف") || cmd.contains("climate") || cmd.contains("ac") -> {
                _activeScreen.value = "climate"
                showConfirmation(if (isAr) "تم فتح التكييف" else "Opened Climate Control")
                _voiceFeedback.value = if (isAr) "تم الفتح" else "Opened"
            }
            cmd.contains("أعطال") || cmd.contains("obd") || cmd.contains("diagnostics") -> {
                _activeScreen.value = "obd"
                showConfirmation(if (isAr) "تم فتح تشخيص الأعطال" else "Opened Diagnostics")
                _voiceFeedback.value = if (isAr) "تم الفتح" else "Opened"
            }
            // Theme colors
            cmd.contains("أحمر") || cmd.contains("red") -> {
                changeAccentColor("#FF0055")
                showConfirmation(if (isAr) "تغيير اللون إلى النيون الأحمر" else "Accent changed to Neon Red")
                _voiceFeedback.value = if (isAr) "تم التغيير" else "Color changed"
            }
            cmd.contains("أزرق") || cmd.contains("blue") -> {
                changeAccentColor("#00CCFF")
                showConfirmation(if (isAr) "تغيير اللون إلى النيون الأزرق" else "Accent changed to Neon Blue")
                _voiceFeedback.value = if (isAr) "تم التغيير" else "Color changed"
            }
            cmd.contains("أخضر") || cmd.contains("green") -> {
                changeAccentColor("#00FF66")
                showConfirmation(if (isAr) "تغيير اللون إلى النيون الأخضر" else "Accent changed to Neon Green")
                _voiceFeedback.value = if (isAr) "تم التغيير" else "Color changed"
            }
            cmd.contains("وردي") || cmd.contains("magenta") || cmd.contains("pink") -> {
                changeAccentColor("#FF00FF")
                showConfirmation(if (isAr) "تغيير اللون إلى النيون الوردي" else "Accent changed to Neon Magenta")
                _voiceFeedback.value = if (isAr) "تم التغيير" else "Color changed"
            }
            else -> {
                _voiceFeedback.value = if (isAr) "عذراً، لم أفهم الأمر" else "Sorry, command not recognized"
            }
        }
        _voiceActive.value = false
    }

    private fun showConfirmation(message: String) {
        viewModelScope.launch {
            _voiceConfirmationBanner.value = message
            delay(3500)
            _voiceConfirmationBanner.value = null
        }
    }

    // Map actions
    fun searchDestination(dest: String) {
        _mapSearchQuery.value = dest
        _mapDestination.value = dest
    }

    fun clearDestination() {
        _mapDestination.value = null
        _navInstructions.value = ""
    }

    // Climate control actions
    fun changeDriverTemp(delta: Float) {
        _driverTemp.value = (_driverTemp.value + delta).coerceIn(16.0f, 30.0f)
    }

    fun changePassengerTemp(delta: Float) {
        _passengerTemp.value = (_passengerTemp.value + delta).coerceIn(16.0f, 30.0f)
    }

    fun changeFanSpeed(speed: Int) {
        _fanSpeed.value = speed.coerceIn(1, 8)
    }

    fun changeAcMode(mode: String) {
        _acMode.value = mode
    }

    // Diagnostics Scan actions
    fun runDiagnosticsScan() {
        viewModelScope.launch {
            _diagnosticsScanning.value = true
            _diagnosticsReport.value = emptyList()
            delay(3000)
            _diagnosticsScanning.value = false
            _diagnosticsReport.value = when (settingsState.value.languageCode) {
                "ar" -> listOf(
                    "✓ نظام إدارة المحرك: سليم (RPM: OK)",
                    "✓ درجة حرارة المبرد: طبيعية (90°C)",
                    "⚠️ نظام ضغط الإطارات: ضغط منخفض في الإطار الخلفي الأيمن",
                    "✓ جهد البطارية: ممتاز (14.2V)",
                    "✓ نظام المكابح والفرامل: سليم تماماً"
                )
                else -> listOf(
                    "✓ Engine Management System: Healthy",
                    "✓ Coolant Temperature: Stable (90°C)",
                    "⚠️ Tire Pressure Monitoring: Low pressure in Rear-Right tire",
                    "✓ Battery Voltage: Excellent (14.2V)",
                    "✓ Brake System: Optimal status"
                )
            }
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            repository.resetDefaults()
            _activeScreen.value = "home"
            showConfirmation(if (settingsState.value.languageCode == "ar") "تمت إعادة ضبط المصنع" else "Factory reset completed")
        }
    }
}

data class Track(
    val title: String,
    val artist: String,
    val coverUrl: String,
    val durationSeconds: Int
)
