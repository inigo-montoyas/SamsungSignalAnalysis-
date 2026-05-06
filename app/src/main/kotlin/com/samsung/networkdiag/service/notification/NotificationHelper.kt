package com.samsung.networkdiag.service.notification

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.samsung.networkdiag.R
import com.samsung.networkdiag.core.Constants
import com.samsung.networkdiag.ui.MainActivity

object NotificationHelper {

    fun buildMonitorNotification(context: Context): Notification {
        val tapIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, Constants.CHANNEL_MONITOR)
            .setContentTitle(context.getString(R.string.notif_monitor_title))
            .setContentText(context.getString(R.string.notif_monitor_body))
            .setSmallIcon(R.drawable.ic_signal)
            .setOngoing(true)
            .setContentIntent(tapIntent)
            .build()
    }
}
