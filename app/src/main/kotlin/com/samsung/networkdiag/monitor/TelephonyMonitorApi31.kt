package com.samsung.networkdiag.monitor

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.telephony.*
import android.telephony.TelephonyCallback.*
import androidx.annotation.RequiresApi
import com.samsung.networkdiag.analysis.RootCauseAnalyzer
import com.samsung.networkdiag.analysis.SetupFailureAnalyzer
import com.samsung.networkdiag.db.EventRepository
import com.samsung.networkdiag.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@RequiresApi(Build.VERSION_CODES.S)
class TelephonyMonitorApi31(
    private val context: Context,
    private val repository: EventRepository
) : TelephonyMonitor {

    private val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val executor = Executors.newSingleThreadExecutor()
    private val stateMachine = CallStateMachine()

    @Volatile
    override var latestSnapshot = SignalSnapshot()

    @Volatile
    private var lastNetworkType = "UNKNOWN"

    private val callback = object : TelephonyCallback(),
        CallStateListener,
        SignalStrengthsListener,
        DisplayInfoListener {

        override fun onCallStateChanged(state: Int) {
            handleTransition(stateMachine.onCallStateChanged(state))
        }

        override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
            latestSnapshot = extractSnapshot(signalStrength)
        }

        override fun onDisplayInfoChanged(telephonyDisplayInfo: TelephonyDisplayInfo) {
            lastNetworkType = resolveNetworkType(telephonyDisplayInfo)
        }
    }

    @SuppressLint("MissingPermission")
    override fun start() {
        try {
            telephonyManager.registerTelephonyCallback(executor, callback)
        } catch (e: SecurityException) {
            // Permission not granted; monitoring disabled
        }
    }

    override fun stop() {
        telephonyManager.unregisterTelephonyCallback(callback)
        executor.shutdown()
    }

    private fun handleTransition(transition: Transition) {
        val snap = latestSnapshot
        val now = System.currentTimeMillis()

        when (transition) {
            is Transition.CallDrop -> scope.launch {
                val hadSwitch = repository.getMostRecentSwitchSince(
                    now - 10_000L
                ) != null

                val rootCause = RootCauseAnalyzer.analyze(
                    snap.rsrp, snap.rsrq, snap.rssnr, snap.cqi, hadSwitch
                )

                repository.saveCallDrop(
                    CallDropEvent(
                        timestampMs = now,
                        networkType = snap.networkType,
                        rsrp = snap.rsrp,
                        rsrq = snap.rsrq,
                        rssnr = snap.rssnr,
                        cqi = snap.cqi,
                        cellId = snap.cellId,
                        mcc = snap.mcc,
                        mnc = snap.mnc,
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
                        serviceState = serviceState?.state?.toServiceStateName() ?: "UNKNOWN",
                        simState = simState.toSimStateName(),
                        durationInStateMs = durationMs,
                        humanReadableLabel = failureType.label
                    )
                )
            }

            else -> Unit
        }
    }

    @SuppressLint("MissingPermission")
    private fun extractSnapshot(ss: SignalStrength): SignalSnapshot {
        var rsrp: Int? = null
        var rsrq: Int? = null
        var rssnr: Int? = null
        var cqi: Int? = null
        var cellId: String? = null
        var mcc: String? = null
        var mnc: String? = null

        try {
            val lte = ss.getCellSignalStrengths(CellSignalStrengthLte::class.java).firstOrNull()
            if (lte != null) {
                rsrp = lte.rsrp.takeIf { it != Int.MAX_VALUE }
                rsrq = lte.rsrq.takeIf { it != Int.MAX_VALUE }
                rssnr = lte.rssnr.takeIf { it != Int.MAX_VALUE }
                cqi = lte.cqi.takeIf { it != Int.MAX_VALUE }
            }

            val nr = ss.getCellSignalStrengths(CellSignalStrengthNr::class.java).firstOrNull()
            if (nr != null && rsrp == null) {
                rsrp = nr.ssRsrp.takeIf { it != Int.MAX_VALUE }
                rsrq = nr.ssRsrq.takeIf { it != Int.MAX_VALUE }
                rssnr = nr.ssSinr.takeIf { it != Int.MAX_VALUE }
            }

            val cells = telephonyManager.allCellInfo
            cells?.firstOrNull()?.let { cell ->
                when (cell) {
                    is CellInfoLte -> {
                        cellId = cell.cellIdentity.toString()
                        mcc = cell.cellIdentity.mccString
                        mnc = cell.cellIdentity.mncString
                    }
                    is CellInfoNr -> {
                        cellId = cell.cellIdentity.toString()
                        mcc = (cell.cellIdentity as? CellIdentityNr)?.mccString
                        mnc = (cell.cellIdentity as? CellIdentityNr)?.mncString
                    }
                    else -> Unit
                }
            }
        } catch (_: Exception) { }

        return SignalSnapshot(
            rsrp = rsrp, rsrq = rsrq, rssnr = rssnr, cqi = cqi,
            networkType = lastNetworkType,
            cellId = cellId, mcc = mcc, mnc = mnc,
            serviceStateName = telephonyManager.serviceState?.state?.toServiceStateName() ?: "UNKNOWN",
            simStateName = telephonyManager.simState.toSimStateName()
        )
    }

    private fun resolveNetworkType(info: TelephonyDisplayInfo): String = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                info.overrideNetworkType == TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_SA -> "NR_SA"
        info.overrideNetworkType == TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA -> "NR_NSA"
        info.networkType == TelephonyManager.NETWORK_TYPE_LTE -> "LTE"
        info.networkType == TelephonyManager.NETWORK_TYPE_UMTS -> "UMTS"
        info.networkType == TelephonyManager.NETWORK_TYPE_HSPA ||
                info.networkType == TelephonyManager.NETWORK_TYPE_HSPAP -> "HSPA"
        else -> "UNKNOWN"
    }
}

private fun Int.toServiceStateName() = when (this) {
    ServiceState.STATE_IN_SERVICE -> "IN_SERVICE"
    ServiceState.STATE_OUT_OF_SERVICE -> "OUT_OF_SERVICE"
    ServiceState.STATE_EMERGENCY_ONLY -> "EMERGENCY_ONLY"
    ServiceState.STATE_POWER_OFF -> "POWER_OFF"
    else -> "UNKNOWN"
}

private fun Int.toSimStateName() = when (this) {
    TelephonyManager.SIM_STATE_READY -> "READY"
    TelephonyManager.SIM_STATE_ABSENT -> "ABSENT"
    TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN_REQUIRED"
    TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK_REQUIRED"
    TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "NETWORK_LOCKED"
    TelephonyManager.SIM_STATE_NOT_READY -> "NOT_READY"
    else -> "UNKNOWN"
}
