package com.samsung.networkdiag.monitor

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.telephony.*
import androidx.annotation.RequiresApi
import com.samsung.networkdiag.analysis.RootCauseAnalyzer
import com.samsung.networkdiag.analysis.SetupFailureAnalyzer
import com.samsung.networkdiag.db.EventRepository
import com.samsung.networkdiag.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Targets API 26-30. Uses the deprecated PhoneStateListener API.
 */
@Suppress("DEPRECATION")
class TelephonyMonitorLegacy(
    private val context: Context,
    private val repository: EventRepository
) : TelephonyMonitor {

    private val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateMachine = CallStateMachine()

    @Volatile
    override var latestSnapshot = SignalSnapshot()

    @Volatile
    private var lastNetworkType = "UNKNOWN"

    private val listener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            handleTransition(stateMachine.onCallStateChanged(state))
        }

        override fun onSignalStrengthsChanged(signalStrength: SignalStrength?) {
            if (signalStrength != null) latestSnapshot = extractSnapshot(signalStrength)
        }

        override fun onDataConnectionStateChanged(state: Int, networkType: Int) {
            lastNetworkType = legacyNetworkTypeName(networkType)
        }
    }

    @SuppressLint("MissingPermission")
    override fun start() {
        try {
            telephonyManager.listen(
                listener,
                PhoneStateListener.LISTEN_SIGNAL_STRENGTHS or
                        PhoneStateListener.LISTEN_CALL_STATE or
                        PhoneStateListener.LISTEN_DATA_CONNECTION_STATE
            )
        } catch (_: SecurityException) { }
    }

    override fun stop() {
        telephonyManager.listen(listener, PhoneStateListener.LISTEN_NONE)
    }

    private fun handleTransition(transition: Transition) {
        val snap = latestSnapshot
        val now = System.currentTimeMillis()

        when (transition) {
            is Transition.CallDrop -> scope.launch {
                val hadSwitch = repository.getMostRecentSwitchSince(now - 10_000L) != null
                val rootCause = RootCauseAnalyzer.analyze(
                    snap.rsrp, snap.rsrq, snap.rssnr, snap.cqi, hadSwitch
                )
                repository.saveCallDrop(
                    CallDropEvent(
                        timestampMs = now,
                        networkType = snap.networkType,
                        rsrp = snap.rsrp, rsrq = snap.rsrq,
                        rssnr = snap.rssnr, cqi = snap.cqi,
                        cellId = snap.cellId, mcc = snap.mcc, mnc = snap.mnc,
                        callDurationMs = transition.durationMs,
                        rootCause = rootCause.name
                    )
                )
            }

            is Transition.IncomingSetupFailure,
            is Transition.OutgoingSetupFailure -> scope.launch {
                val durationMs = when (transition) {
                    is Transition.IncomingSetupFailure -> transition.durationMs
                    is Transition.OutgoingSetupFailure -> transition.durationMs
                    else -> 0L
                }
                val direction = if (transition is Transition.IncomingSetupFailure)
                    CallDirection.INCOMING else CallDirection.OUTGOING

                val hadSwitch = repository.getMostRecentSwitchSince(now - 5_000L) != null
                val recentFailures = repository.countFailuresSince(now - 60_000L)
                val isAirplane = Settings.Global.getInt(
                    context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0
                ) == 1
                val serviceState = telephonyManager.serviceState
                val simState = telephonyManager.simState

                val failureType = SetupFailureAnalyzer.analyze(
                    simState = simState,
                    serviceStateCode = serviceState?.state ?: ServiceState.STATE_OUT_OF_SERVICE,
                    isEmergencyOnly = serviceState?.isEmergencyOnly ?: false,
                    isAirplaneMode = isAirplane,
                    isRoaming = telephonyManager.isNetworkRoaming,
                    rsrp = snap.rsrp,
                    durationInStateMs = durationMs,
                    hadRecentNetworkSwitch = hadSwitch,
                    recentFailureCountInWindow = recentFailures
                )

                repository.saveSetupFailure(
                    CallSetupFailureEvent(
                        timestampMs = now,
                        direction = direction.name,
                        causeCategory = failureType.category.name,
                        failureType = failureType.name,
                        rsrp = snap.rsrp,
                        networkType = snap.networkType,
                        serviceState = serviceState?.state?.legacyServiceStateName() ?: "UNKNOWN",
                        simState = simState.legacySimStateName(),
                        durationInStateMs = durationMs,
                        humanReadableLabel = failureType.label
                    )
                )
            }

            else -> Unit
        }
    }

    private fun extractSnapshot(ss: SignalStrength): SignalSnapshot {
        var rsrp: Int? = null
        var rsrq: Int? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val lte = ss.getCellSignalStrengths(CellSignalStrengthLte::class.java).firstOrNull()
                rsrp = lte?.rsrp?.takeIf { it != Int.MAX_VALUE }
                rsrq = lte?.rsrq?.takeIf { it != Int.MAX_VALUE }
            }
        } catch (_: Exception) { }

        return SignalSnapshot(
            rsrp = rsrp, rsrq = rsrq,
            networkType = lastNetworkType,
            serviceStateName = telephonyManager.serviceState?.state?.legacyServiceStateName() ?: "UNKNOWN",
            simStateName = telephonyManager.simState.legacySimStateName()
        )
    }

    private fun legacyNetworkTypeName(type: Int): String = when (type) {
        TelephonyManager.NETWORK_TYPE_LTE -> "LTE"
        TelephonyManager.NETWORK_TYPE_NR -> "NR"
        TelephonyManager.NETWORK_TYPE_UMTS,
        TelephonyManager.NETWORK_TYPE_HSPA,
        TelephonyManager.NETWORK_TYPE_HSPAP -> "UMTS/HSPA"
        TelephonyManager.NETWORK_TYPE_GPRS,
        TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
        else -> "UNKNOWN"
    }
}

private fun Int.legacyServiceStateName() = when (this) {
    ServiceState.STATE_IN_SERVICE -> "IN_SERVICE"
    ServiceState.STATE_OUT_OF_SERVICE -> "OUT_OF_SERVICE"
    ServiceState.STATE_EMERGENCY_ONLY -> "EMERGENCY_ONLY"
    ServiceState.STATE_POWER_OFF -> "POWER_OFF"
    else -> "UNKNOWN"
}

private fun Int.legacySimStateName() = when (this) {
    TelephonyManager.SIM_STATE_READY -> "READY"
    TelephonyManager.SIM_STATE_ABSENT -> "ABSENT"
    TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN_REQUIRED"
    TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK_REQUIRED"
    TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "NETWORK_LOCKED"
    else -> "UNKNOWN"
}
