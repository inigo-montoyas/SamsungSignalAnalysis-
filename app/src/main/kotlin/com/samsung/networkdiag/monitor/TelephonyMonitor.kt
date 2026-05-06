package com.samsung.networkdiag.monitor

import android.content.Context
import android.os.Build
import com.samsung.networkdiag.db.EventRepository
import com.samsung.networkdiag.model.SignalSnapshot

interface TelephonyMonitor {
    fun start()
    fun stop()
    val latestSnapshot: SignalSnapshot
}

fun TelephonyMonitor.Companion.create(
    context: Context,
    repository: EventRepository
): TelephonyMonitor =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        TelephonyMonitorApi31(context, repository)
    else
        TelephonyMonitorLegacy(context, repository)

// Needed for companion object extension
fun interface TelephonyMonitorFactory {
    fun create(context: Context, repository: EventRepository): TelephonyMonitor
}
