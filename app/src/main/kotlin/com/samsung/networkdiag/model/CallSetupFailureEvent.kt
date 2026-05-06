package com.samsung.networkdiag.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_setup_failures")
data class CallSetupFailureEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val direction: String,          // "OUTGOING" | "INCOMING"
    val causeCategory: String,      // "DEVICE_SIDE" | "NETWORK_SIDE" | "COVERAGE"
    val failureType: String,        // e.g. "NOT_REGISTERED_ON_NETWORK", "SIM_NOT_READY"
    val rsrp: Int?,                 // null when radio is off
    val networkType: String,        // "LTE", "NR", "NONE", etc.
    val serviceState: String,       // "IN_SERVICE", "OUT_OF_SERVICE", "EMERGENCY_ONLY", "POWER_OFF"
    val simState: String,           // "READY", "ABSENT", "PIN_REQUIRED", etc.
    val durationInStateMs: Long,    // how long in RINGING or OFFHOOK before IDLE
    val humanReadableLabel: String, // e.g. "Network · Not assigned on network"
    val isUploaded: Boolean = false
)

enum class CallDirection { OUTGOING, INCOMING }

enum class CauseCategory { DEVICE_SIDE, NETWORK_SIDE, COVERAGE }

enum class SetupFailureType(val category: CauseCategory, val label: String) {
    // Device-side
    SIM_NOT_READY(CauseCategory.DEVICE_SIDE, "Device · SIM not ready"),
    AIRPLANE_MODE(CauseCategory.DEVICE_SIDE, "Device · Airplane mode on"),
    RADIO_OFF(CauseCategory.DEVICE_SIDE, "Device · Radio powered off"),
    IMS_NOT_REGISTERED(CauseCategory.DEVICE_SIDE, "Device · VoLTE not registered"),

    // Network-side
    NOT_REGISTERED_ON_NETWORK(CauseCategory.NETWORK_SIDE, "Network · Not assigned on network"),
    EMERGENCY_ONLY(CauseCategory.NETWORK_SIDE, "Network · Emergency calls only"),
    NETWORK_REJECTION(CauseCategory.NETWORK_SIDE, "Network · Call rejected by carrier"),
    HANDOVER_DURING_SETUP(CauseCategory.NETWORK_SIDE, "Network · Handover during setup"),
    NETWORK_CONGESTION(CauseCategory.NETWORK_SIDE, "Network · Network congested"),

    // Coverage
    NO_COVERAGE(CauseCategory.COVERAGE, "Coverage · No signal"),
    WEAK_SIGNAL(CauseCategory.COVERAGE, "Coverage · Signal too weak"),
    ROAMING_RESTRICTED(CauseCategory.COVERAGE, "Coverage · Roaming restricted"),

    UNKNOWN(CauseCategory.NETWORK_SIDE, "Unknown · Could not determine cause")
}
