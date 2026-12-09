package com.desani.zender.domain.model

data class TransferFileItem(
    val id: String,
    val uriString: String,
    val fileName: String,
    val sanitizedFileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val category: FileCategory,
    val relativePath: String = "",
    val sha256Checksum: String? = null,
    val bytesTransferred: Long = 0L,
    val status: TransferStatus = TransferStatus.QUEUED,
    val speedBytesPerSec: Long = 0L,
    val etaSeconds: Long = -1L,
    val errorMessage: String? = null,
    val savedUriString: String? = null
) {
    val progressPercent: Int
        get() = if (sizeBytes <= 0L) {
            if (status == TransferStatus.COMPLETED) 100 else 0
        } else {
            ((bytesTransferred.toDouble() / sizeBytes.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        }
}
