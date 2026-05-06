package com.samsung.networkdiag.db

import com.samsung.networkdiag.model.CallDropEvent
import com.samsung.networkdiag.model.CallSetupFailureEvent
import com.samsung.networkdiag.model.NetworkSwitchEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class EventRepository(
    private val callDropDao: CallDropDao,
    private val networkSwitchDao: NetworkSwitchDao,
    private val setupFailureDao: SetupFailureDao
) {
    // --- Observe (UI) ---
    fun observeDrops(): Flow<List<CallDropEvent>> = callDropDao.observeAll()
    fun observeSwitches(): Flow<List<NetworkSwitchEvent>> = networkSwitchDao.observeAll()
    fun observeSetupFailures(): Flow<List<CallSetupFailureEvent>> = setupFailureDao.observeAll()

    // --- Write ---
    suspend fun saveCallDrop(event: CallDropEvent) = withContext(Dispatchers.IO) {
        callDropDao.insert(event)
    }

    suspend fun saveNetworkSwitch(event: NetworkSwitchEvent) = withContext(Dispatchers.IO) {
        networkSwitchDao.insert(event)
    }

    suspend fun saveSetupFailure(event: CallSetupFailureEvent) = withContext(Dispatchers.IO) {
        setupFailureDao.insert(event)
    }

    // --- Upload batch queries ---
    suspend fun getUnuploadedDrops() = withContext(Dispatchers.IO) { callDropDao.getUnuploaded() }
    suspend fun getUnuploadedSwitches() = withContext(Dispatchers.IO) { networkSwitchDao.getUnuploaded() }
    suspend fun getUnuploadedFailures() = withContext(Dispatchers.IO) { setupFailureDao.getUnuploaded() }

    suspend fun markDropsUploaded(ids: List<Long>) = withContext(Dispatchers.IO) { callDropDao.markUploaded(ids) }
    suspend fun markSwitchesUploaded(ids: List<Long>) = withContext(Dispatchers.IO) { networkSwitchDao.markUploaded(ids) }
    suspend fun markFailuresUploaded(ids: List<Long>) = withContext(Dispatchers.IO) { setupFailureDao.markUploaded(ids) }

    // --- Range queries (export) ---
    suspend fun getDropsInRange(start: Long, end: Long) = withContext(Dispatchers.IO) {
        callDropDao.getByDateRange(start, end)
    }

    suspend fun getSwitchesInRange(start: Long, end: Long) = withContext(Dispatchers.IO) {
        networkSwitchDao.getByDateRange(start, end)
    }

    suspend fun getFailuresInRange(start: Long, end: Long) = withContext(Dispatchers.IO) {
        setupFailureDao.getByDateRange(start, end)
    }

    // --- Correlation helper ---
    suspend fun getMostRecentSwitchSince(sinceMs: Long): NetworkSwitchEvent? =
        withContext(Dispatchers.IO) { networkSwitchDao.getMostRecentSince(sinceMs) }

    // --- Pruning ---
    suspend fun pruneOldEvents(retentionDays: Int) = withContext(Dispatchers.IO) {
        val cutoffMs = System.currentTimeMillis() - retentionDays * 24 * 60 * 60 * 1000L
        callDropDao.deleteOlderThan(cutoffMs)
        networkSwitchDao.deleteOlderThan(cutoffMs)
        setupFailureDao.deleteOlderThan(cutoffMs)
    }

    // --- Dashboard stats ---
    suspend fun countDropsSince(sinceMs: Long) = withContext(Dispatchers.IO) {
        callDropDao.countSince(sinceMs)
    }

    suspend fun countFailuresSince(sinceMs: Long) = withContext(Dispatchers.IO) {
        setupFailureDao.countSince(sinceMs)
    }

    suspend fun getRecentDrops(limit: Int = 5) = withContext(Dispatchers.IO) {
        callDropDao.getRecent(limit)
    }
}
