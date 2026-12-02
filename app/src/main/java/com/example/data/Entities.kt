package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shortcuts")
data class Shortcut(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val labelEn: String,
    val labelAr: String,
    val iconName: String, // "youtube", "maps", "settings", "music", "browser", "weather", "phone", "voice", "folder", "obd", "climate", "diagnostic"
    val orderIndex: Int,
    val folderName: String? = null, // If non-null, this belongs to a folder
    val isSystem: Boolean = false
)

@Entity(tableName = "launcher_settings")
data class LauncherSettings(
    @PrimaryKey val id: Int = 1,
    val accentColorHex: String = "#00FFFF", // Default Cyan Neon
    val languageCode: String = "ar", // "ar" or "en"
    val voiceEnabled: Boolean = true,
    val temperatureUnit: String = "C" // "C" or "F"
)
