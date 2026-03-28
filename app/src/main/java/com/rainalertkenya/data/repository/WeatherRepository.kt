package com.rainalertkenya.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.rainalertkenya.data.local.AppDatabase
import com.rainalertkenya.data.local.AppSettings
import com.rainalertkenya.data.local.CachedWeather
import com.rainalertkenya.data.remote.Result
import com.rainalertkenya.data.remote.RetrofitClient
import com.rainalertkenya.data.remote.WeatherResponse
import com.rainalertkenya.data.remote.WeatherUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class WeatherRepository(private val context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val settingsDao = database.appSettingsDao()
    private val weatherDao = database.cachedWeatherDao()

    val settingsFlow: Flow<AppSettings?> = settingsDao.getSettings()
    val cachedWeatherFlow: Flow<CachedWeather?> = weatherDao.getCachedWeather()

    suspend fun initializeSettings() {
        val existing = settingsDao.getSettingsOnce()
        if (existing == null) {
            settingsDao.insertSettings(AppSettings())
        }
    }

    suspend fun getSettings(): AppSettings? {
        return settingsDao.getSettingsOnce()
    }

    suspend fun updateMonitoringEnabled(enabled: Boolean) {
        settingsDao.updateMonitoringEnabled(enabled)
    }

    suspend fun updateLocation(latitude: Double, longitude: Double) {
        settingsDao.updateLocation(latitude, longitude)
    }

    suspend fun updateLastNotified(timestamp: Long) {
        settingsDao.updateLastNotified(timestamp)
    }

    suspend fun updateLastCheckTime(timestamp: Long) {
        settingsDao.updateLastCheckTime(timestamp)
    }

    suspend fun updateCheckInterval(intervalMinutes: Int) {
        settingsDao.updateCheckInterval(intervalMinutes)
    }

    suspend fun updateAutoLocation(auto: Boolean) {
        settingsDao.updateAutoLocation(auto)
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        settingsDao.updateNotificationsEnabled(enabled)
    }

    suspend fun updateApiKey(apiKey: String) {
        settingsDao.updateApiKey(apiKey)
    }

    suspend fun saveSettings(settings: AppSettings) {
        settingsDao.insertSettings(settings)
    }

    suspend fun getCachedWeather(): CachedWeather? {
        return weatherDao.getCachedWeatherOnce()
    }

    suspend fun cacheWeather(weatherResponse: WeatherResponse) {
        val cached = CachedWeather(
            id = 1,
            cityName = WeatherUtils.getCityName(weatherResponse),
            temperature = WeatherUtils.getTemperature(weatherResponse),
            feelsLike = WeatherUtils.getFeelsLike(weatherResponse),
            humidity = WeatherUtils.getHumidity(weatherResponse),
            pressure = WeatherUtils.getPressure(weatherResponse),
            description = WeatherUtils.getWeatherDescription(weatherResponse),
            icon = WeatherUtils.getWeatherIcon(weatherResponse),
            conditionMain = weatherResponse.weather?.firstOrNull()?.main ?: "",
            rainVolume = WeatherUtils.getRainVolume(weatherResponse),
            timestamp = System.currentTimeMillis()
        )
        weatherDao.insertWeather(cached)
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return withContext(Dispatchers.IO) {
            try {
                if (!isNetworkAvailable()) {
                    val cached = weatherDao.getCachedWeatherOnce()
                    if (cached != null && isCacheValid(cached.timestamp)) {
                        return@withContext Result.error("No internet. Showing cached data.", Exception("No network"))
                    }
                    return@withContext Result.error("No internet connection", Exception("No network"))
                }

                val settings = settingsDao.getSettingsOnce()
                val apiKey = settings?.apiKey ?: ""

                if (apiKey.isEmpty()) {
                    return@withContext Result.error("API key not configured. Please add your OpenWeatherMap API key in Settings.", Exception("No API key"))
                }

                val response = RetrofitClient.weatherApiService.getCurrentWeather(
                    latitude = latitude,
                    longitude = longitude,
                    apiKey = apiKey
                )

                if (response.isSuccessful) {
                    val weatherResponse = response.body()
                    if (weatherResponse != null) {
                        cacheWeather(weatherResponse)
                        settingsDao.updateLastCheckTime(System.currentTimeMillis())
                        Result.success(weatherResponse)
                    } else {
                        Result.error("Empty response from weather API", Exception("Empty body"))
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        401 -> "Invalid API key"
                        404 -> "Location not found"
                        429 -> "API rate limit exceeded"
                        else -> "Weather API error: ${response.code()}"
                    }
                    Result.error(errorMessage, Exception("API error ${response.code()}"))
                }
            } catch (e: Exception) {
                val cached = weatherDao.getCachedWeatherOnce()
                if (cached != null && isCacheValid(cached.timestamp)) {
                    Result.error("Showing cached data: ${e.message}", e)
                } else {
                    Result.error("Failed to fetch weather: ${e.message}", e)
                }
            }
        }
    }

    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun isCacheValid(timestamp: Long): Boolean {
        val cacheValidityMs = 30 * 60 * 1000L
        return System.currentTimeMillis() - timestamp < cacheValidityMs
    }

    companion object {
        @Volatile
        private var INSTANCE: WeatherRepository? = null

        fun getInstance(context: Context): WeatherRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = WeatherRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
