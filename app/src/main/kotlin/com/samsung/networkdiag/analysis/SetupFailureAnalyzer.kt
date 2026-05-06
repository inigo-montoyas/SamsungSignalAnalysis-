package com.samsung.networkdiag.analysis

import android.telephony.ServiceState
import android.telephony.TelephonyManager
import com.samsung.networkdiag.core.Constants
import com.samsung.networkdiag.model.SetupFailureType

object SetupFailureAnalyzer {

    /**
     * Classifies why a call failed to connect, distinguishing between
     * device-side, network-side, and coverage problems.
     *
     * Priority order ensures the most actionable root cause is returned first.
     */
    fun analyze(
        simState: Int,
        serviceStateCode: Int,
        isEmergencyOnly: Boolean,
        isAirplaneMode: Boolean,
        isRoaming: Boolean,
        rsrp: Int?,
        durationInStateMs: Long,
        hadRecentNetworkSwitch: Boolean,
        recentFailureCountInWindow: Int
    ): SetupFailureType {

        // 1. Device-side: radio or SIM completely unavailable
        if (isAirplaneMode) return SetupFailureType.AIRPLANE_MODE
        if (serviceStateCode == ServiceState.STATE_POWER_OFF) return SetupFailureType.RADIO_OFF
        if (simState != TelephonyManager.SIM_STATE_READY) return SetupFailureType.SIM_NOT_READY

        // 2. Coverage: no signal at all
        if (rsrp != null && rsrp < Constants.RSRP_NO_COVERAGE) return SetupFailureType.NO_COVERAGE
        if (serviceStateCode == ServiceState.STATE_OUT_OF_SERVICE && rsrp == null) {
            return if (isRoaming) SetupFailureType.ROAMING_RESTRICTED
            else SetupFailureType.NOT_REGISTERED_ON_NETWORK
        }

        // 3. Network-side: device registered but restricted or rejected
        if (isEmergencyOnly) return SetupFailureType.EMERGENCY_ONLY
        if (hadRecentNetworkSwitch) return SetupFailureType.HANDOVER_DURING_SETUP

        // 4. Coverage: weak signal (registered but marginal)
        if (rsrp != null && rsrp < Constants.RSRP_WEAK) return SetupFailureType.WEAK_SIGNAL

        // 5. Network congestion: good signal, repeated failures
        if (recentFailureCountInWindow >= 2 && rsrp != null && rsrp >= Constants.RSRP_GOOD) {
            return SetupFailureType.NETWORK_CONGESTION
        }

        // 6. Fast rejection with good signal = network-side IMS/SIP reject
        if (durationInStateMs < 2_000L && rsrp != null && rsrp >= Constants.RSRP_GOOD) {
            return SetupFailureType.NETWORK_REJECTION
        }

        // 7. Device registered + good signal + very fast failure = IMS not registered
        if (durationInStateMs < 1_000L && serviceStateCode == ServiceState.STATE_IN_SERVICE) {
            return SetupFailureType.IMS_NOT_REGISTERED
        }

        return SetupFailureType.UNKNOWN
    }
}
