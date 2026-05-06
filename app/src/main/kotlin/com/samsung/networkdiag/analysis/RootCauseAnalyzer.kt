package com.samsung.networkdiag.analysis

import com.samsung.networkdiag.core.Constants

object RootCauseAnalyzer {

    /**
     * Determines the most likely reason an established call was dropped.
     * Rules are evaluated in priority order (most severe / most specific first).
     */
    fun analyze(
        rsrp: Int?,
        rsrq: Int?,
        rssnr: Int?,
        cqi: Int?,
        hadRecentNetworkSwitch: Boolean
    ): RootCause = when {
        rsrp != null && rsrp < Constants.RSRP_WEAK -> RootCause.WEAK_SIGNAL
        rsrq != null && rsrq < Constants.RSRQ_POOR -> RootCause.POOR_QUALITY
        hadRecentNetworkSwitch -> RootCause.HANDOVER_FAILURE
        rssnr != null && rssnr < Constants.RSSNR_CONGESTED
                && rsrp != null && rsrp >= Constants.RSRP_GOOD -> RootCause.NETWORK_CONGESTION
        cqi != null && cqi <= 2 -> RootCause.RADIO_LINK_FAILURE
        else -> RootCause.UNKNOWN
    }
}
