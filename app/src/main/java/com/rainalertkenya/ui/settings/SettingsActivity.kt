package com.rainalertkenya.ui.settings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rainalertkenya.R
import com.rainalertkenya.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupUI()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupUI() {
        binding.radioGroupLocation.setOnCheckedChangeListener { _, checkedId ->
            viewModel.useAutoLocation = checkedId == R.id.rbAutoLocation
            binding.layoutManualLocation.visibility = if (viewModel.useAutoLocation) {
                android.view.View.GONE
            } else {
                android.view.View.VISIBLE
            }
        }

        binding.radioGroupInterval.setOnCheckedChangeListener { _, checkedId ->
            viewModel.checkIntervalMinutes = when (checkedId) {
                R.id.rb15Min -> 15
                R.id.rb60Min -> 60
                else -> 30
            }
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.notificationsEnabled = isChecked
        }

        binding.btnSave.setOnClickListener {
            saveSettings()
        }
    }

    private fun observeViewModel() {
        viewModel.settings.observe(this) { settings ->
            settings?.let {
                binding.rbAutoLocation.isChecked = it.useAutoLocation
                binding.rbManualLocation.isChecked = !it.useAutoLocation
                binding.layoutManualLocation.visibility = if (it.useAutoLocation) {
                    android.view.View.GONE
                } else {
                    android.view.View.VISIBLE
                }

                it.latitude?.let { lat -> binding.etLatitude.setText(lat.toString()) }
                it.longitude?.let { lon -> binding.etLongitude.setText(lon.toString()) }

                when (it.checkIntervalMinutes) {
                    15 -> binding.rb15Min.isChecked = true
                    60 -> binding.rb60Min.isChecked = true
                    else -> binding.rb30Min.isChecked = true
                }

                binding.switchNotifications.isChecked = it.notificationsEnabled
                binding.etApiKey.setText(it.apiKey)
            }
        }

        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
                viewModel.resetSaveSuccess()
                finish()
            }
        }
    }

    private fun saveSettings() {
        if (!binding.rbAutoLocation.isChecked) {
            val latStr = binding.etLatitude.text.toString()
            val lonStr = binding.etLongitude.text.toString()

            if (latStr.isEmpty() || lonStr.isEmpty()) {
                binding.etLatitude.error = "Required"
                binding.etLongitude.error = "Required"
                return
            }

            try {
                viewModel.manualLatitude = latStr.toDouble()
                viewModel.manualLongitude = lonStr.toDouble()
            } catch (e: NumberFormatException) {
                Toast.makeText(this, "Invalid coordinates", Toast.LENGTH_SHORT).show()
                return
            }
        }

        viewModel.apiKey = binding.etApiKey.text.toString().trim()

        if (viewModel.apiKey.isEmpty()) {
            binding.etApiKey.error = "API Key required"
            return
        }

        viewModel.saveSettings()
    }
}
