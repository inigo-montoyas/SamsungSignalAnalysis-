package com.samsung.networkdiag.core

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(
                NotificationChannel(
                    Constants.CHANNEL_MONITOR,
                    "Network Monitor",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { description = "Persistent monitoring service" }
            )

            manager.createNotificationChannel(
                NotificationChannel(
                    Constants.CHANNEL_ALERTS,
                    "Call Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Call drop and setup failure notifications" }
            )
        }
    }
}
