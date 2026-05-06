package com.samsung.networkdiag.core

object Constants {
    const val CHANNEL_MONITOR = "channel_monitor"
    const val CHANNEL_ALERTS = "channel_alerts"
    const val NOTIFICATION_ID_MONITOR = 1001

    const val DB_NAME = "network_diag.db"

    const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8000"
    const val UPLOAD_BATCH_SIZE = 50
    const val RETENTION_DAYS_DEFAULT = 30

    // Call state timing thresholds (ms)
    const val DROP_MIN_CONNECTED_MS = 3_000L
    const val SETUP_FAILURE_IMMEDIATE_MS = 3_000L
    const val SETUP_FAILURE_TIMEOUT_MS = 45_000L
    const val INCOMING_DROP_THRESHOLD_MS = 2_000L
    const val HANDOVER_CORRELATION_WINDOW_MS = 10_000L
    const val CONGESTION_WINDOW_MS = 60_000L

    // Signal thresholds (dBm)
    const val RSRP_NO_COVERAGE = -120
    const val RSRP_WEAK = -110
    const val RSRP_GOOD = -90
    const val RSRQ_POOR = -15
    const val RSSNR_CONGESTED = 0

    const val PREFS_NAME = "network_diag_prefs"
    const val PREF_BACKEND_URL = "backend_url"
    const val PREF_LAST_UPLOAD_MS = "last_upload_ms"
    const val PREF_RETENTION_DAYS = "retention_days"
    const val PREF_MONITORING_ENABLED = "monitoring_enabled"
}
