package com.rainalertkenya.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rainalertkenya.data.local.AppSettings
import com.rainalertkenya.data.repository.WeatherRepository
import com.rainalertkenya.worker.WeatherWorkerManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository.getInstance(application)

    private val _settings = MutableLiveData<AppSettings?>()
    val settings: LiveData<AppSettings?> = _settings

    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    var useAutoLocation: Boolean = true
    var manualLatitude: Double = 0.0
    var manualLongitude: Double = 0.0
    var checkIntervalMinutes: Int = 30
    var notificationsEnabled: Boolean = true
    var apiKey: String = ""

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                _settings.value = settings
                settings?.let {
                    useAutoLocation = it.useAutoLocation
                    manualLatitude = it.latitude ?: 0.0
                    manualLongitude = it.longitude ?: 0.0
                    checkIntervalMinutes = it.checkIntervalMinutes
                    notificationsEnabled = it.notificationsEnabled
                    apiKey = it.apiKey
                }
            }
        }
    }

    fun saveSettings() {
        viewModelScope.launch {
            val currentSettings = repository.getSettings()
            val updatedSettings = currentSettings?.copy(
                useAutoLocation = useAutoLocation,
                latitude = if (!useAutoLocation) manualLatitude else currentSettings.latitude,
                longitude = if (!useAutoLocation) manualLongitude else currentSettings.longitude,
                checkIntervalMinutes = checkIntervalMinutes,
                notificationsEnabled = notificationsEnabled,
                apiKey = apiKey
            ) ?: AppSettings(
                useAutoLocation = useAutoLocation,
                latitude = manualLatitude,
                longitude = manualLongitude,
                checkIntervalMinutes = checkIntervalMinutes,
                notificationsEnabled = notificationsEnabled,
                apiKey = apiKey
            )

            repository.saveSettings(updatedSettings)

            if (updatedSettings.monitoringEnabled) {
                WeatherWorkerManager.updatePeriodicWork(getApplication(), checkIntervalMinutes)
            }

            _saveSuccess.value = true
        }
    }

    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }
}
