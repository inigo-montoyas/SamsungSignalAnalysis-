package com.samsung.networkdiag.ui.logs

import androidx.lifecycle.ViewModel
import com.samsung.networkdiag.core.ServiceLocator
import com.samsung.networkdiag.model.CallDropEvent
import com.samsung.networkdiag.model.CallSetupFailureEvent
import com.samsung.networkdiag.model.NetworkSwitchEvent
import kotlinx.coroutines.flow.Flow

class LogsViewModel : ViewModel() {
    private val repo = ServiceLocator.eventRepository

    val drops: Flow<List<CallDropEvent>> = repo.observeDrops()
    val switches: Flow<List<NetworkSwitchEvent>> = repo.observeSwitches()
    val setupFailures: Flow<List<CallSetupFailureEvent>> = repo.observeSetupFailures()
}
