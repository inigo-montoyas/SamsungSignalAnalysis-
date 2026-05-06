package com.samsung.networkdiag.core

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    var backendUrl: String
        get() = prefs.getString(Constants.PREF_BACKEND_URL, Constants.DEFAULT_BACKEND_URL)!!
        set(value) = prefs.edit().putString(Constants.PREF_BACKEND_URL, value).apply()

    var lastUploadMs: Long
        get() = prefs.getLong(Constants.PREF_LAST_UPLOAD_MS, 0L)
        set(value) = prefs.edit().putLong(Constants.PREF_LAST_UPLOAD_MS, value).apply()

    var retentionDays: Int
        get() = prefs.getInt(Constants.PREF_RETENTION_DAYS, Constants.RETENTION_DAYS_DEFAULT)
        set(value) = prefs.edit().putInt(Constants.PREF_RETENTION_DAYS, value).apply()

    var monitoringEnabled: Boolean
        get() = prefs.getBoolean(Constants.PREF_MONITORING_ENABLED, false)
        set(value) = prefs.edit().putBoolean(Constants.PREF_MONITORING_ENABLED, value).apply()
}
