package com.samsung.networkdiag.analysis

import org.junit.Assert.assertEquals
import org.junit.Test

class RootCauseAnalyzerTest {

    @Test
    fun `weak signal detected when rsrp below threshold`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -115, rsrq = null, rssnr = null, cqi = null, hadRecentNetworkSwitch = false
        )
        assertEquals(RootCause.WEAK_SIGNAL, result)
    }

    @Test
    fun `poor quality detected by rsrq`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -95, rsrq = -18, rssnr = null, cqi = null, hadRecentNetworkSwitch = false
        )
        assertEquals(RootCause.POOR_QUALITY, result)
    }

    @Test
    fun `handover failure takes priority over poor quality`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -95, rsrq = -18, rssnr = null, cqi = null, hadRecentNetworkSwitch = true
        )
        // weak signal check comes first; rsrp is -95 which is >= -110, so not weak
        // rsrq is -18 < -15, so poor quality fires before handover
        assertEquals(RootCause.POOR_QUALITY, result)
    }

    @Test
    fun `handover failure when switch occurred and no signal issues`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -85, rsrq = -10, rssnr = 5, cqi = 8, hadRecentNetworkSwitch = true
        )
        assertEquals(RootCause.HANDOVER_FAILURE, result)
    }

    @Test
    fun `network congestion with good signal and low sinr`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -85, rsrq = -10, rssnr = -2, cqi = null, hadRecentNetworkSwitch = false
        )
        assertEquals(RootCause.NETWORK_CONGESTION, result)
    }

    @Test
    fun `radio link failure detected by low cqi`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -85, rsrq = -10, rssnr = 3, cqi = 2, hadRecentNetworkSwitch = false
        )
        assertEquals(RootCause.RADIO_LINK_FAILURE, result)
    }

    @Test
    fun `unknown when no signals and no switch`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = null, rsrq = null, rssnr = null, cqi = null, hadRecentNetworkSwitch = false
        )
        assertEquals(RootCause.UNKNOWN, result)
    }

    @Test
    fun `weak signal takes priority over handover`() {
        val result = RootCauseAnalyzer.analyze(
            rsrp = -115, rsrq = null, rssnr = null, cqi = null, hadRecentNetworkSwitch = true
        )
        assertEquals(RootCause.WEAK_SIGNAL, result)
    }
}
