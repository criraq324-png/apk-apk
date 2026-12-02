package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onStart

class LauncherRepository(private val launcherDao: LauncherDao) {

    val settings: Flow<LauncherSettings?> = launcherDao.getSettingsFlow()
        .onStart {
            // Seed settings if not exists
            if (launcherDao.getSettings() == null) {
                launcherDao.saveSettings(LauncherSettings())
            }
        }

    val shortcuts: Flow<List<Shortcut>> = launcherDao.getAllShortcuts()
        .onStart {
            // Seed shortcuts if empty
            val current = launcherDao.getAllShortcuts().firstOrNull()
            if (current.isNullOrEmpty()) {
                val defaults = listOf(
                    Shortcut(labelEn = "YouTube", labelAr = "يوتيوب", iconName = "youtube", orderIndex = 0, isSystem = true),
                    Shortcut(labelEn = "Offline Maps", labelAr = "خرائط أوفلاين", iconName = "maps", orderIndex = 1, isSystem = true),
                    Shortcut(labelEn = "OBD Diagnostics", labelAr = "تشخيصات السيارة", iconName = "obd", orderIndex = 2, isSystem = true),
                    Shortcut(labelEn = "Climate", labelAr = "التكييف والمناخ", iconName = "climate", orderIndex = 3, isSystem = true),
                    Shortcut(labelEn = "Phone Dialer", labelAr = "الهاتف", iconName = "phone", orderIndex = 4, isSystem = true),
                    Shortcut(labelEn = "Web Browser", labelAr = "المتصفح", iconName = "browser", orderIndex = 5, isSystem = true)
                )
                launcherDao.insertShortcuts(defaults)
            }
        }

    suspend fun getSettings(): LauncherSettings {
        return launcherDao.getSettings() ?: LauncherSettings().also {
            launcherDao.saveSettings(it)
        }
    }

    suspend fun updateSettings(settings: LauncherSettings) {
        launcherDao.saveSettings(settings)
    }

    suspend fun insertShortcut(shortcut: Shortcut) {
        launcherDao.insertShortcut(shortcut)
    }

    suspend fun updateShortcut(shortcut: Shortcut) {
        launcherDao.updateShortcut(shortcut)
    }

    suspend fun deleteShortcut(shortcut: Shortcut) {
        launcherDao.deleteShortcut(shortcut)
    }

    suspend fun resetDefaults() {
        launcherDao.deleteAllShortcuts()
        val defaults = listOf(
            Shortcut(labelEn = "YouTube", labelAr = "يوتيوب", iconName = "youtube", orderIndex = 0, isSystem = true),
            Shortcut(labelEn = "Offline Maps", labelAr = "خرائط أوفلاين", iconName = "maps", orderIndex = 1, isSystem = true),
            Shortcut(labelEn = "OBD Diagnostics", labelAr = "تشخيصات السيارة", iconName = "obd", orderIndex = 2, isSystem = true),
            Shortcut(labelEn = "Climate", labelAr = "التكييف والمناخ", iconName = "climate", orderIndex = 3, isSystem = true),
            Shortcut(labelEn = "Phone Dialer", labelAr = "الهاتف", iconName = "phone", orderIndex = 4, isSystem = true),
            Shortcut(labelEn = "Web Browser", labelAr = "المتصفح", iconName = "browser", orderIndex = 5, isSystem = true)
        )
        launcherDao.insertShortcuts(defaults)
        launcherDao.saveSettings(LauncherSettings())
    }
}
