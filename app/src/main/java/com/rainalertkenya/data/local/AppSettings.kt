package com.rainalertkenya.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 1,
    val monitoringEnabled: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val useAutoLocation: Boolean = true,
    val checkIntervalMinutes: Int = 30,
    val lastNotified: Long = 0L,
    val lastCheckTime: Long = 0L,
    val notificationsEnabled: Boolean = true,
    val apiKey: String = ""
)
