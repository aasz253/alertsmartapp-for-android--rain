package com.rainalertkenya.ui.status

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rainalertkenya.R
import com.rainalertkenya.databinding.ActivityStatusBinding

class StatusActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatusBinding
    private val viewModel: StatusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.status)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun observeViewModel() {
        viewModel.monitoringStatusText.observe(this) { status ->
            binding.tvMonitoringValue.text = status
            val color = if (status == "Active") R.color.status_active else R.color.status_inactive
            binding.tvMonitoringValue.setTextColor(getColor(color))
        }

        viewModel.lastCheckText.observe(this) { text ->
            binding.tvLastCheckValue.text = text
        }

        viewModel.lastNotificationText.observe(this) { text ->
            binding.tvLastNotificationValue.text = text
        }

        viewModel.locationText.observe(this) { text ->
            binding.tvLocationValue.text = text
        }

        viewModel.intervalText.observe(this) { text ->
            binding.tvIntervalValue.text = text
        }
    }
}
