package com.samsung.networkdiag.db

import androidx.room.*
import com.samsung.networkdiag.model.CallDropEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDropDao {
    @Insert
    suspend fun insert(event: CallDropEvent): Long

    @Query("SELECT * FROM call_drop_events ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<CallDropEvent>>

    @Query("SELECT * FROM call_drop_events ORDER BY timestampMs DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<CallDropEvent>

    @Query("SELECT * FROM call_drop_events WHERE isUploaded = 0")
    suspend fun getUnuploaded(): List<CallDropEvent>

    @Query("SELECT * FROM call_drop_events WHERE timestampMs BETWEEN :start AND :end ORDER BY timestampMs DESC")
    suspend fun getByDateRange(start: Long, end: Long): List<CallDropEvent>

    @Query("UPDATE call_drop_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("DELETE FROM call_drop_events WHERE timestampMs < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long)

    @Query("SELECT COUNT(*) FROM call_drop_events WHERE timestampMs > :sinceMs")
    suspend fun countSince(sinceMs: Long): Int
}
