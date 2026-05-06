package com.samsung.networkdiag.model

data class SignalSnapshot(
    val rsrp: Int? = null,
    val rsrq: Int? = null,
    val rssnr: Int? = null,
    val cqi: Int? = null,
    val networkType: String = "UNKNOWN",
    val cellId: String? = null,
    val mcc: String? = null,
    val mnc: String? = null,
    val serviceStateName: String = "UNKNOWN",
    val simStateName: String = "UNKNOWN",
    val capturedAtMs: Long = System.currentTimeMillis()
)
