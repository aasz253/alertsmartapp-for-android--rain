package com.rainalertkenya.helper

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var locationCallback: LocationCallback? = null

    interface LocationCallbackListener {
        fun onLocationReceived(latitude: Double, longitude: Double)
        fun onLocationError(error: String)
    }

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(listener: LocationCallbackListener) {
        if (!hasLocationPermission()) {
            listener.onLocationError("Location permission not granted")
            return
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(5000)
            .setMaxUpdateDelayMillis(15000)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    listener.onLocationReceived(location.latitude, location.longitude)
                    stopLocationUpdates()
                } ?: run {
                    listener.onLocationError("Unable to get location")
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(listener: LocationCallbackListener) {
        if (!hasLocationPermission()) {
            listener.onLocationError("Location permission not granted")
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    listener.onLocationReceived(location.latitude, location.longitude)
                } else {
                    getCurrentLocation(listener)
                }
            }
            .addOnFailureListener { e ->
                listener.onLocationError(e.message ?: "Failed to get location")
            }
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
            locationCallback = null
        }
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        @Volatile
        private var INSTANCE: LocationHelper? = null

        fun getInstance(context: Context): LocationHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = LocationHelper(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
