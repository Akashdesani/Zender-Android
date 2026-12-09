package com.desani.zender.data.preferences

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.desani.zender.database.dao.AppSettingsDao
import com.desani.zender.database.entity.AppSettingsEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.zenderDataStore: DataStore<Preferences> by preferencesDataStore(name = "zender_preferences")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appSettingsDao: AppSettingsDao
) {
    private object Keys {
        val DEVICE_NAME = stringPreferencesKey("device_display_name")
        val THEME_MODE = stringPreferencesKey("theme_mode") // SYSTEM, LIGHT, DARK
        val DOWNLOAD_DIRECTORY = stringPreferencesKey("default_download_directory")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val AUTO_ACCEPT_ENABLED = booleanPreferencesKey("auto_accept_enabled") // Disabled by default
        val MAX_FILE_SIZE_MB = longPreferencesKey("max_file_size_mb")
        val MAX_CONCURRENT_TRANSFERS = intPreferencesKey("max_concurrent_transfers")
        val BILINGUAL_ERRORS = booleanPreferencesKey("bilingual_gujarati_english_errors")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settingsFlow: Flow<AppSettingsEntity> = context.zenderDataStore.data.map { prefs ->
        val defaultName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".trim()
        AppSettingsEntity(
            id = 1,
            deviceDisplayName = prefs[Keys.DEVICE_NAME] ?: defaultName,
            themeMode = prefs[Keys.THEME_MODE] ?: "DARK",
            defaultDownloadUri = prefs[Keys.DOWNLOAD_DIRECTORY] ?: "/storage/emulated/0/Download/Zender",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            autoAcceptTrustedPeers = prefs[Keys.AUTO_ACCEPT_ENABLED] ?: false, // Explicitly disabled by default
            maxFileSizeLimitMb = prefs[Keys.MAX_FILE_SIZE_MB] ?: 4096L,
            maxConcurrentTransfers = prefs[Keys.MAX_CONCURRENT_TRANSFERS] ?: 2,
            showBilingualErrors = prefs[Keys.BILINGUAL_ERRORS] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun updateDeviceName(name: String) {
        val clean = name.trim().take(36).ifEmpty { "Zender Android" }
        context.zenderDataStore.edit { it[Keys.DEVICE_NAME] = clean }
        syncToRoom()
    }

    suspend fun updateThemeMode(mode: String) {
        context.zenderDataStore.edit { it[Keys.THEME_MODE] = mode }
        syncToRoom()
    }

    suspend fun updateDownloadDirectory(path: String) {
        context.zenderDataStore.edit { it[Keys.DOWNLOAD_DIRECTORY] = path }
        syncToRoom()
    }

    suspend fun updateSoundAndVibration(sound: Boolean, vibration: Boolean) {
        context.zenderDataStore.edit {
            it[Keys.SOUND_ENABLED] = sound
            it[Keys.VIBRATION_ENABLED] = vibration
        }
        syncToRoom()
    }

    suspend fun updateAutoAccept(enabled: Boolean) {
        context.zenderDataStore.edit { it[Keys.AUTO_ACCEPT_ENABLED] = enabled }
        syncToRoom()
    }

    suspend fun updateTransferLimits(maxFileSizeMb: Long, maxConcurrent: Int) {
        context.zenderDataStore.edit {
            it[Keys.MAX_FILE_SIZE_MB] = maxFileSizeMb.coerceIn(10L, 32_768L)
            it[Keys.MAX_CONCURRENT_TRANSFERS] = maxConcurrent.coerceIn(1, 4)
        }
        syncToRoom()
    }

    suspend fun updateBilingualErrors(enabled: Boolean) {
        context.zenderDataStore.edit { it[Keys.BILINGUAL_ERRORS] = enabled }
        syncToRoom()
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        context.zenderDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
        syncToRoom()
    }

    private suspend fun syncToRoom() {
        runCatching {
            settingsFlow.collect { entity ->
                appSettingsDao.upsertSettings(entity)
                return@collect
            }
        }
    }
}
