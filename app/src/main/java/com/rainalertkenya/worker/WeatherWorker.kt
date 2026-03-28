package com.rainalertkenya.worker

import android.content.Context
import android.location.Location
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.rainalertkenya.data.remote.Result
import com.rainalertkenya.data.remote.WeatherUtils
import com.rainalertkenya.data.repository.WeatherRepository
import com.rainalertkenya.helper.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class WeatherWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val repository = WeatherRepository.getInstance(applicationContext)
                val settings = repository.getSettings()

                if (settings == null || !settings.monitoringEnabled) {
                    return@withContext Result.success()
                }

                if (!settings.notificationsEnabled) {
                    return@withContext Result.success()
                }

                val latitude: Double
                val longitude: Double

                if (settings.useAutoLocation) {
                    val location = getLastKnownLocation()
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                        repository.updateLocation(latitude, longitude)
                    } else {
                        val lastLat = settings.latitude
                        val lastLon = settings.longitude
                        if (lastLat != null && lastLon != null) {
                            latitude = lastLat
                            longitude = lastLon
                        } else {
                            return@withContext Result.failure()
                        }
                    }
                } else {
                    latitude = settings.latitude ?: return@withContext Result.failure()
                    longitude = settings.longitude ?: return@withContext Result.failure()
                }

                when (val result = repository.fetchWeather(latitude, longitude)) {
                    is Result.Success -> {
                        val weatherResponse = result.data
                        val isRaining = WeatherUtils.isRaining(weatherResponse)
                        val isRainPredicted = WeatherUtils.isRainPredicted(weatherResponse)

                        if (isRaining || isRainPredicted) {
                            val currentTime = System.currentTimeMillis()
                            val lastNotified = settings.lastNotified
                            val cooldownPeriod = 30 * 60 * 1000L

                            if (currentTime - lastNotified > cooldownPeriod) {
                                val notificationHelper = NotificationHelper(applicationContext)
                                notificationHelper.showRainAlert(isRainPredicted)
                                repository.updateLastNotified(currentTime)
                            }
                        }
                        Result.success()
                    }
                    is Result.Error -> {
                        Result.retry()
                    }
                    is Result.Loading -> {
                        Result.success()
                    }
                }
            } catch (e: Exception) {
                Result.retry()
            }
        }
    }

    @Suppress("MissingPermission")
    private suspend fun getLastKnownLocation(): Location? = suspendCancellableCoroutine { continuation ->
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(applicationContext)
        val cancellationToken = CancellationTokenSource()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            cancellationToken.token
        ).addOnSuccessListener { location ->
            continuation.resume(location)
        }.addOnFailureListener { exception ->
            continuation.resume(null)
        }

        continuation.invokeOnCancellation {
            cancellationToken.cancel()
        }
    }

    companion object {
        const val WORK_NAME = "weather_check_work"
    }
}
