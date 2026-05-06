package com.samsung.networkdiag.api

import android.content.Context
import com.samsung.networkdiag.api.mapper.buildBatch
import com.samsung.networkdiag.core.AppPreferences
import com.samsung.networkdiag.core.Constants
import com.samsung.networkdiag.db.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class UploadResult {
    data class Success(val totalUploaded: Int) : UploadResult()
    data class Error(val message: String) : UploadResult()
}

class UploadRepository(
    private val context: Context,
    private val eventRepo: EventRepository,
    private val apiService: ApiService,
    private val prefs: AppPreferences
) {
    suspend fun uploadPending(): UploadResult = withContext(Dispatchers.IO) {
        try {
            val drops = eventRepo.getUnuploadedDrops()
            val switches = eventRepo.getUnuploadedSwitches()
            val failures = eventRepo.getUnuploadedFailures()

            if (drops.isEmpty() && switches.isEmpty() && failures.isEmpty()) {
                return@withContext UploadResult.Success(0)
            }

            var totalUploaded = 0

            // Chunk into batches of UPLOAD_BATCH_SIZE
            val dropChunks = drops.chunked(Constants.UPLOAD_BATCH_SIZE)
            val switchChunks = switches.chunked(Constants.UPLOAD_BATCH_SIZE)
            val failureChunks = failures.chunked(Constants.UPLOAD_BATCH_SIZE)

            val maxChunks = maxOf(dropChunks.size, switchChunks.size, failureChunks.size)
            for (i in 0 until maxChunks) {
                val batchDrops = dropChunks.getOrElse(i) { emptyList() }
                val batchSwitches = switchChunks.getOrElse(i) { emptyList() }
                val batchFailures = failureChunks.getOrElse(i) { emptyList() }

                val batch = buildBatch(context, batchDrops, batchSwitches, batchFailures)
                val response = apiService.uploadBatch(batch)

                if (response.isSuccessful) {
                    if (batchDrops.isNotEmpty()) eventRepo.markDropsUploaded(batchDrops.map { it.id })
                    if (batchSwitches.isNotEmpty()) eventRepo.markSwitchesUploaded(batchSwitches.map { it.id })
                    if (batchFailures.isNotEmpty()) eventRepo.markFailuresUploaded(batchFailures.map { it.id })
                    totalUploaded += batchDrops.size + batchSwitches.size + batchFailures.size
                } else {
                    return@withContext UploadResult.Error("HTTP ${response.code()}: ${response.message()}")
                }
            }

            prefs.lastUploadMs = System.currentTimeMillis()
            UploadResult.Success(totalUploaded)
        } catch (e: Exception) {
            UploadResult.Error(e.message ?: "Unknown network error")
        }
    }
}
