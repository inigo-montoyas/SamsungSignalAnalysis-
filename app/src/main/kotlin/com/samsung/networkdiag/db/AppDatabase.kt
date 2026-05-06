package com.samsung.networkdiag.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.samsung.networkdiag.core.Constants
import com.samsung.networkdiag.model.CallDropEvent
import com.samsung.networkdiag.model.CallSetupFailureEvent
import com.samsung.networkdiag.model.NetworkSwitchEvent

@Database(
    entities = [CallDropEvent::class, NetworkSwitchEvent::class, CallSetupFailureEvent::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun callDropDao(): CallDropDao
    abstract fun networkSwitchDao(): NetworkSwitchDao
    abstract fun setupFailureDao(): SetupFailureDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, Constants.DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
    }
}
