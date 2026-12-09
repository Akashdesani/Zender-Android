package com.desani.zender.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores only non-sensitive metadata about previously paired peers.
 * Ephemeral pairing secrets and session tokens are NEVER persisted in plaintext.
 */
@Entity(tableName = "paired_devices")
data class PairedDeviceEntity(
    @PrimaryKey
    val deviceId: String,
    val displayName: String,
    val lastConnectionMethod: String,
    val tlsCertFingerprintSha256: String,
    val firstPairedAtMillis: Long,
    val lastConnectedAtMillis: Long,
    val totalFilesExchanged: Int,
    val isTrustedPeer: Boolean
)
