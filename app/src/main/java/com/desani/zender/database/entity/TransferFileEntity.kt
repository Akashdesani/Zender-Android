package com.desani.zender.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transfer_files")
data class TransferFileEntity(
    @PrimaryKey
    val fileId: String,
    val batchSessionId: String,
    val direction: String,
    val sourceUri: String,
    val originalFileName: String,
    val sanitizedFileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val verifiedChunkOffsetBytes: Long,
    val expectedSha256: String?,
    val calculatedSha256: String?,
    val status: String,
    val peerDeviceId: String,
    val peerDeviceName: String,
    val connectionMethod: String,
    val destinationUri: String?,
    val updatedAtMillis: Long,
    val errorMessage: String?
)
