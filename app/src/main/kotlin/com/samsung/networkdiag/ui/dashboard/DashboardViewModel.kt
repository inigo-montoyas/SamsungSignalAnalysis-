package com.samsung.networkdiag.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samsung.networkdiag.core.ServiceLocator
import com.samsung.networkdiag.model.CallDropEvent
import com.samsung.networkdiag.model.NetworkSwitchEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class DashboardState(
    val isMonitoring: Boolean = false,
    val dropCount7d: Int = 0,
    val setupFailureCount7d: Int = 0,
    val mostCommonRootCause: String = "—",
    val recentDrops: List<CallDropEvent> = emptyList(),
    val recentSwitches: List<NetworkSwitchEvent> = emptyList()
)

class DashboardViewModel : ViewModel() {

    private val repo = ServiceLocator.eventRepository
    private val prefs = ServiceLocator.prefs

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    init {
        loadStats()
    }

    fun refresh() = loadStats()

    private fun loadStats() = viewModelScope.launch {
        val since7d = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        val drops = repo.countDropsSince(since7d)
        val failures = repo.countFailuresSince(since7d)
        val recentDrops = repo.getRecentDrops(5)
        val topCause = recentDrops.groupingBy { it.rootCause }.eachCount()
            .maxByOrNull { it.value }?.key ?: "—"

        _state.value = DashboardState(
            isMonitoring = prefs.monitoringEnabled,
            dropCount7d = drops,
            setupFailureCount7d = failures,
            mostCommonRootCause = topCause,
            recentDrops = recentDrops
        )
    }

    fun setMonitoring(enabled: Boolean, context: android.content.Context) {
        if (enabled) {
            com.samsung.networkdiag.service.NetworkMonitorService.start(context)
        } else {
            com.samsung.networkdiag.service.NetworkMonitorService.stop(context)
        }
        _state.value = _state.value.copy(isMonitoring = enabled)
    }
}
