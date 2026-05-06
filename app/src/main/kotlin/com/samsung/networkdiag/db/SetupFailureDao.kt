package com.samsung.networkdiag.db

import androidx.room.*
import com.samsung.networkdiag.model.CallSetupFailureEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface SetupFailureDao {
    @Insert
    suspend fun insert(event: CallSetupFailureEvent): Long

    @Query("SELECT * FROM call_setup_failures ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<CallSetupFailureEvent>>

    @Query("SELECT * FROM call_setup_failures WHERE isUploaded = 0")
    suspend fun getUnuploaded(): List<CallSetupFailureEvent>

    @Query("SELECT * FROM call_setup_failures WHERE timestampMs BETWEEN :start AND :end ORDER BY timestampMs DESC")
    suspend fun getByDateRange(start: Long, end: Long): List<CallSetupFailureEvent>

    @Query("UPDATE call_setup_failures SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("DELETE FROM call_setup_failures WHERE timestampMs < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long)

    @Query("SELECT COUNT(*) FROM call_setup_failures WHERE timestampMs > :sinceMs")
    suspend fun countSince(sinceMs: Long): Int
}
