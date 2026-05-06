package com.samsung.networkdiag.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.samsung.networkdiag.core.ServiceLocator

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED &&
            ServiceLocator.prefs.monitoringEnabled
        ) {
            NetworkMonitorService.start(context)
        }
    }
}
