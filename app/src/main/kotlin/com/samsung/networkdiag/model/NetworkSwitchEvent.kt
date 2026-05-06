package com.samsung.networkdiag.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "network_switch_events")
data class NetworkSwitchEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val fromNetworkType: String,
    val toNetworkType: String,
    val rsrp: Int?,
    val triggeredByCallDrop: Boolean = false,
    val isUploaded: Boolean = false
)
