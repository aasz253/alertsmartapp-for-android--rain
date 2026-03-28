package com.rainalertkenya.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("coord") val coordinates: Coordinates?,
    @SerializedName("weather") val weather: List<WeatherCondition>?,
    @SerializedName("main") val main: MainWeatherData?,
    @SerializedName("rain") val rain: RainData?,
    @SerializedName("snow") val snow: SnowData?,
    @SerializedName("clouds") val clouds: CloudsData?,
    @SerializedName("dt") val timestamp: Long?,
    @SerializedName("sys") val sys: SysData?,
    @SerializedName("timezone") val timezone: Int?,
    @SerializedName("id") val cityId: Int?,
    @SerializedName("name") val cityName: String?,
    @SerializedName("cod") val code: Int?
)

data class Coordinates(
    @SerializedName("lon") val longitude: Double?,
    @SerializedName("lat") val latitude: Double?
)

data class WeatherCondition(
    @SerializedName("id") val id: Int?,
    @SerializedName("main") val main: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("icon") val icon: String?
)

data class MainWeatherData(
    @SerializedName("temp") val temperature: Double?,
    @SerializedName("feels_like") val feelsLike: Double?,
    @SerializedName("temp_min") val tempMin: Double?,
    @SerializedName("temp_max") val tempMax: Double?,
    @SerializedName("pressure") val pressure: Int?,
    @SerializedName("humidity") val humidity: Int?,
    @SerializedName("sea_level") val seaLevel: Int?,
    @SerializedName("grnd_level") val groundLevel: Int?
)

data class RainData(
    @SerializedName("1h") val oneHour: Double?,
    @SerializedName("3h") val threeHour: Double?
)

data class SnowData(
    @SerializedName("1h") val oneHour: Double?,
    @SerializedName("3h") val threeHour: Double?
)

data class CloudsData(
    @SerializedName("all") val cloudiness: Int?
)

data class SysData(
    @SerializedName("type") val type: Int?,
    @SerializedName("id") val id: Int?,
    @SerializedName("country") val country: String?,
    @SerializedName("sunrise") val sunrise: Long?,
    @SerializedName("sunset") val sunset: Long?
)
