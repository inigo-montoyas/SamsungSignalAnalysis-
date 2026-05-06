package com.samsung.networkdiag.db

import androidx.room.*
import com.samsung.networkdiag.model.NetworkSwitchEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface NetworkSwitchDao {
    @Insert
    suspend fun insert(event: NetworkSwitchEvent): Long

    @Query("SELECT * FROM network_switch_events ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<NetworkSwitchEvent>>

    @Query("SELECT * FROM network_switch_events WHERE isUploaded = 0")
    suspend fun getUnuploaded(): List<NetworkSwitchEvent>

    @Query("SELECT * FROM network_switch_events WHERE timestampMs BETWEEN :start AND :end ORDER BY timestampMs DESC")
    suspend fun getByDateRange(start: Long, end: Long): List<NetworkSwitchEvent>

    @Query("SELECT * FROM network_switch_events WHERE timestampMs > :sinceMs ORDER BY timestampMs DESC LIMIT 1")
    suspend fun getMostRecentSince(sinceMs: Long): NetworkSwitchEvent?

    @Query("UPDATE network_switch_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("DELETE FROM network_switch_events WHERE timestampMs < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long)
}
