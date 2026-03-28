package com.rainalertkenya.ui.status

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rainalertkenya.data.local.AppSettings
import com.rainalertkenya.data.repository.WeatherRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository.getInstance(application)

    private val _settings = MutableLiveData<AppSettings?>()
    val settings: LiveData<AppSettings?> = _settings

    private val _monitoringStatusText = MutableLiveData<String>()
    val monitoringStatusText: LiveData<String> = _monitoringStatusText

    private val _lastCheckText = MutableLiveData<String>()
    val lastCheckText: LiveData<String> = _lastCheckText

    private val _lastNotificationText = MutableLiveData<String>()
    val lastNotificationText: LiveData<String> = _lastNotificationText

    private val _locationText = MutableLiveData<String>()
    val locationText: LiveData<String> = _locationText

    private val _intervalText = MutableLiveData<String>()
    val intervalText: LiveData<String> = _intervalText

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    init {
        loadStatus()
    }

    private fun loadStatus() {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                _settings.value = settings

                settings?.let {
                    _monitoringStatusText.value = if (it.monitoringEnabled) "Active" else "Inactive"
                    
                    _lastCheckText.value = if (it.lastCheckTime > 0) {
                        dateFormat.format(Date(it.lastCheckTime))
                    } else {
                        "Never"
                    }

                    _lastNotificationText.value = if (it.lastNotified > 0) {
                        dateFormat.format(Date(it.lastNotified))
                    } else {
                        "Never"
                    }

                    _locationText.value = if (it.latitude != null && it.longitude != null) {
                        String.format(Locale.US, "%.4f, %.4f", it.latitude, it.longitude)
                    } else {
                        "Not set"
                    }

                    _intervalText.value = "${it.checkIntervalMinutes} minutes"
                }
            }
        }
    }
}
