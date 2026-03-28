package com.rainalertkenya.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rainalertkenya.data.local.AppSettings
import com.rainalertkenya.data.local.CachedWeather
import com.rainalertkenya.data.remote.Result
import com.rainalertkenya.data.remote.WeatherResponse
import com.rainalertkenya.data.repository.WeatherRepository
import com.rainalertkenya.worker.WeatherWorkerManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository.getInstance(application)

    private val _settings = MutableLiveData<AppSettings?>()
    val settings: LiveData<AppSettings?> = _settings

    private val _currentWeather = MutableLiveData<WeatherResponse?>()
    val currentWeather: LiveData<WeatherResponse?> = _currentWeather

    private val _cachedWeather = MutableLiveData<CachedWeather?>()
    val cachedWeather: LiveData<CachedWeather?> = _cachedWeather

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _locationText = MutableLiveData<String>()
    val locationText: LiveData<String> = _locationText

    private val _weatherText = MutableLiveData<String>()
    val weatherText: LiveData<String> = _weatherText

    private val _temperatureText = MutableLiveData<String>()
    val temperatureText: LiveData<String> = _temperatureText

    private val _humidityText = MutableLiveData<String>()
    val humidityText: LiveData<String> = _humidityText

    private val _monitoringStatus = MutableLiveData<Boolean>()
    val monitoringStatus: LiveData<Boolean> = _monitoringStatus

    init {
        initialize()
    }

    private fun initialize() {
        viewModelScope.launch {
            repository.initializeSettings()
            loadSettings()
            loadCachedWeather()
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                _settings.value = settings
                _monitoringStatus.value = settings?.monitoringEnabled ?: false
            }
        }
    }

    private fun loadCachedWeather() {
        viewModelScope.launch {
            repository.cachedWeatherFlow.collectLatest { cached ->
                _cachedWeather.value = cached
                cached?.let {
                    updateWeatherDisplay(it)
                }
            }
        }
    }

    private fun updateWeatherDisplay(cached: CachedWeather) {
        _weatherText.value = cached.description.replaceFirstChar { it.uppercase() }
        _temperatureText.value = "${cached.temperature.toInt()}°C"
        _humidityText.value = "${cached.humidity}%"
        _locationText.value = cached.cityName
    }

    fun fetchWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = repository.fetchWeather(latitude, longitude)) {
                is Result.Success -> {
                    _currentWeather.value = result.data
                    _locationText.value = result.data.cityName ?: "Unknown"
                    _weatherText.value = result.data.weather?.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown"
                    _temperatureText.value = "${result.data.main?.temperature?.toInt() ?: 0}°C"
                    _humidityText.value = "${result.data.main?.humidity ?: 0}%"
                }
                is Result.Error -> {
                    _error.value = result.message
                    repository.getCachedWeather()?.let { updateWeatherDisplay(it) }
                }
                is Result.Loading -> { }
            }

            _isLoading.value = false
        }
    }

    fun toggleMonitoring(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateMonitoringEnabled(enabled)
            _monitoringStatus.value = enabled

            if (enabled) {
                WeatherWorkerManager.startPeriodicWork(getApplication())
            } else {
                WeatherWorkerManager.stopPeriodicWork(getApplication())
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun updateLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            repository.updateLocation(latitude, longitude)
        }
    }
}
