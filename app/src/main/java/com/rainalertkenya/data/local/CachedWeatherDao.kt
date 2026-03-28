package com.rainalertkenya.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedWeatherDao {

    @Query("SELECT * FROM cached_weather WHERE id = 1")
    fun getCachedWeather(): Flow<CachedWeather?>

    @Query("SELECT * FROM cached_weather WHERE id = 1")
    suspend fun getCachedWeatherOnce(): CachedWeather?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: CachedWeather)

    @Query("DELETE FROM cached_weather")
    suspend fun clearCache()
}
