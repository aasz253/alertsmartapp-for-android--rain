package com.rainalertkenya.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rainalertkenya.R
import com.rainalertkenya.databinding.ActivityMainBinding
import com.rainalertkenya.helper.LocationHelper
import com.rainalertkenya.helper.PermissionHelper
import com.rainalertkenya.ui.settings.SettingsActivity
import com.rainalertkenya.ui.status.StatusActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var locationHelper: LocationHelper

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            onLocationPermissionGranted()
        } else {
            Toast.makeText(this, R.string.error_permission_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationHelper = LocationHelper.getInstance(this)

        setupUI()
        observeViewModel()
        checkPermissionsAndFetchWeather()
    }

    private fun setupUI() {
        binding.btnToggleMonitoring.setOnClickListener {
            val isCurrentlyEnabled = viewModel.monitoringStatus.value ?: false
            viewModel.toggleMonitoring(!isCurrentlyEnabled)
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnStatus.setOnClickListener {
            startActivity(Intent(this, StatusActivity::class.java))
        }

        binding.btnRefresh.setOnClickListener {
            checkPermissionsAndFetchWeather()
        }
    }

    private fun observeViewModel() {
        viewModel.monitoringStatus.observe(this) { isEnabled ->
            updateMonitoringUI(isEnabled)
        }

        viewModel.locationText.observe(this) { location ->
            binding.tvLocation.text = location
        }

        viewModel.weatherText.observe(this) { weather ->
            binding.tvWeatherCondition.text = weather
        }

        viewModel.temperatureText.observe(this) { temp ->
            binding.tvTemperature.text = temp
        }

        viewModel.humidityText.observe(this) { humidity ->
            binding.tvHumidity.text = humidity
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun updateMonitoringUI(isEnabled: Boolean) {
        if (isEnabled) {
            binding.btnToggleMonitoring.text = getString(R.string.stop_monitoring)
            binding.btnToggleMonitoring.setBackgroundColor(getColor(R.color.status_inactive))
            binding.tvMonitoringStatus.text = getString(R.string.monitoring_active)
            binding.tvMonitoringStatus.setTextColor(getColor(R.color.status_active))
            binding.ivStatusIndicator.setColorFilter(getColor(R.color.status_active))
        } else {
            binding.btnToggleMonitoring.text = getString(R.string.start_monitoring)
            binding.btnToggleMonitoring.setBackgroundColor(getColor(R.color.primary))
            binding.tvMonitoringStatus.text = getString(R.string.monitoring_stopped)
            binding.tvMonitoringStatus.setTextColor(getColor(R.color.status_inactive))
            binding.ivStatusIndicator.setColorFilter(getColor(R.color.status_inactive))
        }
    }

    private fun checkPermissionsAndFetchWeather() {
        PermissionHelper.checkLocationPermission(this, object : PermissionHelper.PermissionCallback {
            override fun onLocationPermissionGranted() {
                fetchLocationAndWeather()
            }

            override fun onLocationPermissionDenied() {
                Toast.makeText(this@MainActivity, R.string.error_permission_denied, Toast.LENGTH_LONG).show()
            }

            override fun onNotificationPermissionGranted() {}
            override fun onNotificationPermissionDenied() {}
        })
    }

    private fun fetchLocationAndWeather() {
        binding.progressBar.visibility = View.VISIBLE

        locationHelper.getLastKnownLocation(object : LocationHelper.LocationCallbackListener {
            override fun onLocationReceived(latitude: Double, longitude: Double) {
                viewModel.updateLocation(latitude, longitude)
                viewModel.fetchWeather(latitude, longitude)
            }

            override fun onLocationError(error: String) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@MainActivity, error, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun onLocationPermissionGranted() {
        fetchLocationAndWeather()
    }

    override fun onResume() {
        super.onResume()
        checkPermissionsAndFetchWeather()
    }
}
