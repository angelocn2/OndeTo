package br.com.ondeto.data.manager

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OfflineGpsState(
    val location: Location? = null,
    val isGpsEnabled: Boolean = false,
    val isTracking: Boolean = false,
    val accuracyMeters: Float? = null,
    val speedKmh: Float? = null,
    val altitudeMeters: Double? = null,
    val bearingDegrees: Float? = null
)

class OfflineLocationManager(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val fusedClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    private val _gpsState = MutableStateFlow(OfflineGpsState())
    val gpsState: StateFlow<OfflineGpsState> = _gpsState.asStateFlow()

    private var fusedCallback: LocationCallback? = null
    private var nativeListener: LocationListener? = null

    init {
        // Retrieve last known GPS/Network location immediately upon app startup
        try {
            val lastGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNetwork = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val bestLast = lastGps ?: lastNetwork
            bestLast?.let { updateLocation(it) }
        } catch (_: SecurityException) {}
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        val isGpsOn = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        _gpsState.value = _gpsState.value.copy(
            isGpsEnabled = isGpsOn,
            isTracking = true
        )

        // Try getting last known location immediately
        try {
            val lastGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNetwork = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val bestLast = lastGps ?: lastNetwork
            bestLast?.let { updateLocation(it) }
        } catch (_: SecurityException) {}

        // Set up Fused Location Provider (high accuracy, works with GPS satellites)
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1000L)
            .setMinUpdateDistanceMeters(1f)
            .build()

        fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { updateLocation(it) }
            }
        }

        try {
            fusedClient.requestLocationUpdates(locationRequest, fusedCallback!!, Looper.getMainLooper())
        } catch (_: SecurityException) {
            // Fallback to pure native GPS satellite listener
            fallbackToNativeGps()
        }
    }

    @SuppressLint("MissingPermission")
    private fun fallbackToNativeGps() {
        nativeListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                updateLocation(location)
            }
            override fun onProviderEnabled(provider: String) {
                _gpsState.value = _gpsState.value.copy(isGpsEnabled = true)
            }
            override fun onProviderDisabled(provider: String) {
                _gpsState.value = _gpsState.value.copy(isGpsEnabled = false)
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    1f,
                    nativeListener!!,
                    Looper.getMainLooper()
                )
            }
        } catch (_: SecurityException) {}
    }

    private fun updateLocation(loc: Location) {
        val speedKmh = if (loc.hasSpeed()) loc.speed * 3.6f else null
        val accuracy = if (loc.hasAccuracy()) loc.accuracy else null
        val alt = if (loc.hasAltitude()) loc.altitude else null
        val bearing = if (loc.hasBearing()) loc.bearing else null

        _gpsState.value = _gpsState.value.copy(
            location = loc,
            accuracyMeters = accuracy,
            speedKmh = speedKmh,
            altitudeMeters = alt,
            bearingDegrees = bearing
        )
    }

    fun stopTracking() {
        fusedCallback?.let { fusedClient.removeLocationUpdates(it) }
        fusedCallback = null

        nativeListener?.let { locationManager.removeUpdates(it) }
        nativeListener = null

        _gpsState.value = _gpsState.value.copy(isTracking = false)
    }
}

