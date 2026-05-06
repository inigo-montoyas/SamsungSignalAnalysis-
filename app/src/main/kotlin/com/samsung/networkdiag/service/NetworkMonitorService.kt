package com.samsung.networkdiag.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import com.samsung.networkdiag.core.Constants
import com.samsung.networkdiag.core.ServiceLocator
import com.samsung.networkdiag.model.NetworkSwitchEvent
import com.samsung.networkdiag.monitor.TelephonyMonitor
import com.samsung.networkdiag.monitor.TelephonyMonitorApi31
import com.samsung.networkdiag.monitor.TelephonyMonitorLegacy
import com.samsung.networkdiag.service.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NetworkMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var telephonyMonitor: TelephonyMonitor
    private lateinit var connectivityManager: ConnectivityManager

    private var lastTransportType = "UNKNOWN"

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val newType = networkCapabilities.resolveNetworkTypeName()
            if (newType != lastTransportType && lastTransportType != "UNKNOWN") {
                scope.launch {
                    ServiceLocator.eventRepository.saveNetworkSwitch(
                        NetworkSwitchEvent(
                            timestampMs = System.currentTimeMillis(),
                            fromNetworkType = lastTransportType,
                            toNetworkType = newType,
                            rsrp = telephonyMonitor.latestSnapshot.rsrp
                        )
                    )
                }
            }
            lastTransportType = newType
        }
    }

    override fun onCreate() {
        super.onCreate()
        telephonyMonitor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            TelephonyMonitorApi31(this, ServiceLocator.eventRepository)
        else
            TelephonyMonitorLegacy(this, ServiceLocator.eventRepository)

        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            Constants.NOTIFICATION_ID_MONITOR,
            NotificationHelper.buildMonitorNotification(this)
        )
        telephonyMonitor.start()
        registerNetworkCallback()
        ServiceLocator.prefs.monitoringEnabled = true
        return START_STICKY
    }

    override fun onDestroy() {
        telephonyMonitor.stop()
        try { connectivityManager.unregisterNetworkCallback(networkCallback) } catch (_: Exception) {}
        scope.cancel()
        ServiceLocator.prefs.monitoringEnabled = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerNetworkCallback() {
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()
        try {
            connectivityManager.registerNetworkCallback(request, networkCallback)
        } catch (_: Exception) {}
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, NetworkMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                context.startForegroundService(intent)
            else
                context.startService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NetworkMonitorService::class.java))
        }
    }
}

private fun NetworkCapabilities.resolveNetworkTypeName(): String = when {
    hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
            hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "NR"
    hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "LTE"
    hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
    else -> "UNKNOWN"
}
