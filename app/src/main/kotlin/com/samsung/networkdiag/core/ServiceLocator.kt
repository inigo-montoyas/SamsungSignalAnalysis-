package com.samsung.networkdiag.core

import android.content.Context
import com.samsung.networkdiag.api.NetworkClient
import com.samsung.networkdiag.api.UploadRepository
import com.samsung.networkdiag.db.AppDatabase
import com.samsung.networkdiag.db.EventRepository
import com.samsung.networkdiag.export.LogExporter

object ServiceLocator {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val prefs: AppPreferences by lazy { AppPreferences(appContext) }

    val database: AppDatabase by lazy { AppDatabase.create(appContext) }

    val eventRepository: EventRepository by lazy {
        EventRepository(database.callDropDao(), database.networkSwitchDao(), database.setupFailureDao())
    }

    val networkClient: NetworkClient by lazy { NetworkClient(prefs) }

    val uploadRepository: UploadRepository by lazy {
        UploadRepository(appContext, eventRepository, networkClient.apiService, prefs)
    }

    val logExporter: LogExporter by lazy { LogExporter(appContext, eventRepository) }
}
