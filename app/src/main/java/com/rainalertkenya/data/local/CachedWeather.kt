package com.rainalertkenya.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_weather")
data class CachedWeather(
    @PrimaryKey
    val id: Int = 1,
    val cityName: String = "",
    val temperature: Double = 0.0,
    val feelsLike: Double = 0.0,
    val humidity: Int = 0,
    val pressure: Int = 0,
    val description: String = "",
    val icon: String = "",
    val conditionMain: String = "",
    val rainVolume: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
