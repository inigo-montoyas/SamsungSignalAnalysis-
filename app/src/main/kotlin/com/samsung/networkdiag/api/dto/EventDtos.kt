package com.samsung.networkdiag.api.dto

import com.google.gson.annotations.SerializedName

data class CallDropEventDto(
    @SerializedName("timestamp_ms") val timestampMs: Long,
    @SerializedName("network_type") val networkType: String,
    val rsrp: Int?,
    val rsrq: Int?,
    val rssnr: Int?,
    val cqi: Int?,
    @SerializedName("cell_id") val cellId: String?,
    val mcc: String?,
    val mnc: String?,
    @SerializedName("call_duration_ms") val callDurationMs: Long,
    @SerializedName("root_cause") val rootCause: String
)

data class NetworkSwitchEventDto(
    @SerializedName("timestamp_ms") val timestampMs: Long,
    @SerializedName("from_network") val fromNetworkType: String,
    @SerializedName("to_network") val toNetworkType: String,
    val rsrp: Int?,
    @SerializedName("triggered_by_drop") val triggeredByCallDrop: Boolean
)

data class CallSetupFailureEventDto(
    @SerializedName("timestamp_ms") val timestampMs: Long,
    val direction: String,
    @SerializedName("cause_category") val causeCategory: String,
    @SerializedName("failure_type") val failureType: String,
    val rsrp: Int?,
    @SerializedName("network_type") val networkType: String,
    @SerializedName("service_state") val serviceState: String,
    @SerializedName("sim_state") val simState: String,
    @SerializedName("duration_in_state_ms") val durationInStateMs: Long,
    @SerializedName("human_readable_label") val humanReadableLabel: String
)

data class UploadBatchDto(
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("device_model") val deviceModel: String,
    @SerializedName("android_version") val androidVersion: Int,
    @SerializedName("app_version") val appVersion: String,
    @SerializedName("upload_timestamp_ms") val uploadTimestampMs: Long,
    @SerializedName("call_drop_events") val callDropEvents: List<CallDropEventDto>,
    @SerializedName("network_switch_events") val networkSwitchEvents: List<NetworkSwitchEventDto>,
    @SerializedName("call_setup_failures") val callSetupFailures: List<CallSetupFailureEventDto>
)

data class UploadResponseDto(
    @SerializedName("batch_id") val batchId: String,
    @SerializedName("received_at") val receivedAt: String,
    @SerializedName("event_count") val eventCount: Int
)
