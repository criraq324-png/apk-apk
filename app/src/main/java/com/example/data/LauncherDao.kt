package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {
    @Query("SELECT * FROM shortcuts ORDER BY orderIndex ASC")
    fun getAllShortcuts(): Flow<List<Shortcut>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortcut(shortcut: Shortcut)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortcuts(shortcuts: List<Shortcut>)

    @Update
    suspend fun updateShortcut(shortcut: Shortcut)

    @Delete
    suspend fun deleteShortcut(shortcut: Shortcut)

    @Query("DELETE FROM shortcuts")
    suspend fun deleteAllShortcuts()

    @Query("SELECT * FROM launcher_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<LauncherSettings?>

    @Query("SELECT * FROM launcher_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): LauncherSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: LauncherSettings)
}
