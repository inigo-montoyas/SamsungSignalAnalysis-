package com.samsung.networkdiag.api.mapper

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.samsung.networkdiag.BuildConfig
import com.samsung.networkdiag.api.dto.*
import com.samsung.networkdiag.model.CallDropEvent
import com.samsung.networkdiag.model.CallSetupFailureEvent
import com.samsung.networkdiag.model.NetworkSwitchEvent
import java.security.MessageDigest

fun CallDropEvent.toDto() = CallDropEventDto(
    timestampMs = timestampMs,
    networkType = networkType,
    rsrp = rsrp, rsrq = rsrq, rssnr = rssnr, cqi = cqi,
    cellId = cellId, mcc = mcc, mnc = mnc,
    callDurationMs = callDurationMs,
    rootCause = rootCause
)

fun NetworkSwitchEvent.toDto() = NetworkSwitchEventDto(
    timestampMs = timestampMs,
    fromNetworkType = fromNetworkType,
    toNetworkType = toNetworkType,
    rsrp = rsrp,
    triggeredByCallDrop = triggeredByCallDrop
)

fun CallSetupFailureEvent.toDto() = CallSetupFailureEventDto(
    timestampMs = timestampMs,
    direction = direction,
    causeCategory = causeCategory,
    failureType = failureType,
    rsrp = rsrp,
    networkType = networkType,
    serviceState = serviceState,
    simState = simState,
    durationInStateMs = durationInStateMs,
    humanReadableLabel = humanReadableLabel
)

@SuppressLint("HardwareIds")
fun buildBatch(
    context: Context,
    drops: List<CallDropEvent>,
    switches: List<NetworkSwitchEvent>,
    failures: List<CallSetupFailureEvent>
): UploadBatchDto {
    val rawId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    val hashedId = MessageDigest.getInstance("SHA-256")
        .digest(rawId.toByteArray())
        .joinToString("") { "%02x".format(it) }

    return UploadBatchDto(
        deviceId = hashedId,
        deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
        androidVersion = Build.VERSION.SDK_INT,
        appVersion = BuildConfig.VERSION_NAME,
        uploadTimestampMs = System.currentTimeMillis(),
        callDropEvents = drops.map { it.toDto() },
        networkSwitchEvents = switches.map { it.toDto() },
        callSetupFailures = failures.map { it.toDto() }
    )
}
