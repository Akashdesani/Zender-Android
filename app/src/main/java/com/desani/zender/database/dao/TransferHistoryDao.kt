package com.desani.zender.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.desani.zender.database.entity.TransferHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferHistoryDao {
    @Query("SELECT * FROM transfer_history ORDER BY startedAtMillis DESC")
    fun observeAllHistory(): Flow<List<TransferHistoryEntity>>

    @Query("SELECT * FROM transfer_history ORDER BY startedAtMillis DESC LIMIT :limit")
    fun observeRecentHistory(limit: Int = 10): Flow<List<TransferHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entity: TransferHistoryEntity)

    @Query("UPDATE transfer_history SET status = 'FAILED', failureReason = :reason WHERE status IN ('IN_PROGRESS', 'CONNECTING', 'HANDSHAKING')")
    suspend fun markInterruptedTransfersAsFailed(reason: String): Int

    @Query("DELETE FROM transfer_history WHERE sessionId = :sessionId")
    suspend fun deleteById(sessionId: String)

    @Query("DELETE FROM transfer_history")
    suspend fun clearAllHistory()
}
