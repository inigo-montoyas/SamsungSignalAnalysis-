package com.samsung.networkdiag.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samsung.networkdiag.api.UploadResult
import com.samsung.networkdiag.core.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    data class Success(val count: Int) : UploadState()
    data class Error(val message: String) : UploadState()
}

class SettingsViewModel : ViewModel() {

    private val prefs = ServiceLocator.prefs
    private val uploader = ServiceLocator.uploadRepository
    private val exporter = ServiceLocator.logExporter

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState

    val backendUrl: String get() = prefs.backendUrl
    val retentionDays: Int get() = prefs.retentionDays

    fun saveBackendUrl(url: String) { prefs.backendUrl = url }
    fun saveRetentionDays(days: Int) { prefs.retentionDays = days }

    fun uploadNow() = viewModelScope.launch {
        _uploadState.value = UploadState.Loading
        _uploadState.value = when (val result = uploader.uploadPending()) {
            is UploadResult.Success -> UploadState.Success(result.totalUploaded)
            is UploadResult.Error -> UploadState.Error(result.message)
        }
    }

    fun exportCsv(context: Context, onReady: (android.content.Intent) -> Unit) =
        viewModelScope.launch {
            val intent = exporter.exportCsv()
            onReady(intent)
        }

    fun exportJson(context: Context, onReady: (android.content.Intent) -> Unit) =
        viewModelScope.launch {
            val intent = exporter.exportJson()
            onReady(intent)
        }

    fun clearAllData() = viewModelScope.launch {
        ServiceLocator.eventRepository.pruneOldEvents(0)
    }
}
