package com.rainalertkenya.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WeatherWorkerManager {

    private const val DEFAULT_INTERVAL_MINUTES = 30L

    fun startPeriodicWork(context: Context, intervalMinutes: Int = DEFAULT_INTERVAL_MINUTES.toInt()) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<WeatherWorker>(
            intervalMinutes.toLong(),
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .addTag(WeatherWorker.WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WeatherWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    fun stopPeriodicWork(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WeatherWorker.WORK_NAME)
    }

    fun updatePeriodicWork(context: Context, intervalMinutes: Int) {
        stopPeriodicWork(context)
        startPeriodicWork(context, intervalMinutes)
    }

    fun runImmediateCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = androidx.work.OneTimeWorkRequestBuilder<WeatherWorker>()
            .setConstraints(constraints)
            .addTag("immediate_weather_check")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
