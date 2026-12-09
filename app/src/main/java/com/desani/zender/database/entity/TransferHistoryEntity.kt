package com.desani.zender.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transfer_history")
data class TransferHistoryEntity(
    @PrimaryKey
    val sessionId: String,
    val direction: String,
    val fileName: String,
    val fileSizeBytes: Long,
    val mimeType: String,
    val startedAtMillis: Long,
    val completedAtMillis: Long?,
    val status: String,
    val peerDeviceName: String,
    val peerDeviceId: String,
    val sha256Checksum: String,
    val connectionMethod: String,
    val bytesTransferred: Long,
    val averageSpeedBytesPerSec: Long,
    val savedUriOrPath: String?,
    val failureReason: String?
)
