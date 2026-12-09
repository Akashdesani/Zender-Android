package com.desani.zender.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val deviceDisplayName: String,
    val themeMode: String, // SYSTEM, LIGHT, DARK
    val defaultDownloadUri: String,
    val soundEnabled: Boolean,
    val vibrationEnabled: Boolean,
    val autoAcceptTrustedPeers: Boolean, // False by default
    val maxFileSizeLimitMb: Long, // Default 4096 MB (4 GB)
    val maxConcurrentTransfers: Int, // Default 2
    val showBilingualErrors: Boolean, // English + Gujarati
    val onboardingCompleted: Boolean
)
