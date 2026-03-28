package com.rainalertkenya.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rainalertkenya.data.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val repository = WeatherRepository.getInstance(context)
                val settings = repository.getSettings()

                if (settings != null && settings.monitoringEnabled) {
                    WeatherWorkerManager.startPeriodicWork(context, settings.checkIntervalMinutes)
                }
            }
        }
    }
}
