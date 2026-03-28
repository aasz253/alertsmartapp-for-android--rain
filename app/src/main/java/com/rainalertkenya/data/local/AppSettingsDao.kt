package com.rainalertkenya.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {
    
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettings(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: AppSettings)

    @Query("UPDATE app_settings SET monitoringEnabled = :enabled WHERE id = 1")
    suspend fun updateMonitoringEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET latitude = :lat, longitude = :lon WHERE id = 1")
    suspend fun updateLocation(lat: Double, lon: Double)

    @Query("UPDATE app_settings SET lastNotified = :timestamp WHERE id = 1")
    suspend fun updateLastNotified(timestamp: Long)

    @Query("UPDATE app_settings SET lastCheckTime = :timestamp WHERE id = 1")
    suspend fun updateLastCheckTime(timestamp: Long)

    @Query("UPDATE app_settings SET checkIntervalMinutes = :interval WHERE id = 1")
    suspend fun updateCheckInterval(interval: Int)

    @Query("UPDATE app_settings SET useAutoLocation = :auto WHERE id = 1")
    suspend fun updateAutoLocation(auto: Boolean)

    @Query("UPDATE app_settings SET notificationsEnabled = :enabled WHERE id = 1")
    suspend fun updateNotificationsEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET apiKey = :apiKey WHERE id = 1")
    suspend fun updateApiKey(apiKey: String)
}
