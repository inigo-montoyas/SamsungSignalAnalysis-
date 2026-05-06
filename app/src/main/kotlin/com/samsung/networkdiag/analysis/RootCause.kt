package com.samsung.networkdiag.analysis

enum class RootCause(val label: String) {
    WEAK_SIGNAL("Weak signal (RSRP < -110 dBm)"),
    POOR_QUALITY("Poor signal quality (RSRQ < -15 dB)"),
    HANDOVER_FAILURE("Handover failure during call"),
    NETWORK_CONGESTION("Network congestion (SINR < 0 dB)"),
    RADIO_LINK_FAILURE("Radio link failure (CQI ≤ 2)"),
    UNKNOWN("Unknown — insufficient data")
}
