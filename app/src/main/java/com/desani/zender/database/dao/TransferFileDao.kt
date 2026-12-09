package com.desani.zender.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.desani.zender.database.entity.TransferFileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferFileDao {
    @Query("SELECT * FROM transfer_files ORDER BY updatedAtMillis DESC")
    fun observeTransferQueue(): Flow<List<TransferFileEntity>>

    @Query("SELECT * FROM transfer_files WHERE fileId = :fileId LIMIT 1")
    suspend fun getFileById(fileId: String): TransferFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransferFile(entity: TransferFileEntity)

    @Query("UPDATE transfer_files SET verifiedChunkOffsetBytes = :offsetBytes, status = :status, updatedAtMillis = :timestamp WHERE fileId = :fileId")
    suspend fun updateProgress(fileId: String, offsetBytes: Long, status: String, timestamp: Long)

    @Query("UPDATE transfer_files SET status = 'PAUSED', errorMessage = :reason WHERE status IN ('IN_PROGRESS', 'CONNECTING', 'HANDSHAKING')")
    suspend fun recoverIncompleteQueueOnStartup(reason: String): Int

    @Query("DELETE FROM transfer_files WHERE status IN ('COMPLETED', 'CANCELLED')")
    suspend fun clearCompletedAndCancelled()
}
