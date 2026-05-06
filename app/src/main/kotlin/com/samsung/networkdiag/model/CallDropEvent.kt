package com.samsung.networkdiag.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_drop_events")
data class CallDropEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val networkType: String,       // "LTE", "NR", "NR_NSA", "UMTS", "UNKNOWN"
    val rsrp: Int?,                // dBm, null if unavailable
    val rsrq: Int?,                // dB, null if unavailable
    val rssnr: Int?,               // dB, null if unavailable
    val cqi: Int?,                 // 0-15, null if unavailable
    val cellId: String?,
    val mcc: String?,
    val mnc: String?,
    val callDurationMs: Long,
    val rootCause: String,         // RootCause enum name
    val isUploaded: Boolean = false
)
