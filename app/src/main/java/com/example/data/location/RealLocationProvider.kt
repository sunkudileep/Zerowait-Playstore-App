package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONArray
import org.json.JSONObject

class RealLocationProvider(private val context: Context) : LocationProvider {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val sharedPrefs = context.getSharedPreferences("location_cache", Context.MODE_PRIVATE)

    private val _currentLocation = MutableStateFlow<LocationData?>(null)
    override val currentLocation: StateFlow<LocationData?> = _currentLocation.asStateFlow()

    private var currentIntervalMs: Long = 3000L

    @SuppressLint("MissingPermission")
    override fun getLocationUpdates(customIntervalMs: Long?): Flow<LocationData> = callbackFlow {
        val intervalToUse = customIntervalMs ?: currentIntervalMs

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            intervalToUse
        ).apply {
            setMinUpdateIntervalMillis(2000L)
            setMinUpdateDistanceMeters(5.0f)
            setGranularity(Granularity.GRANULARITY_FINE)
            setWaitForAccurateLocation(true)
        }.build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.locations.forEach { location ->
                    val isMock = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        location.isMock
                    } else {
                        @Suppress("DEPRECATION")
                        location.isFromMockProvider
                    }

                    if (isMock) {
                        Log.w("RealLocationProvider", "Mock GPS location rejected for security!")
                        return@forEach
                    }

                    val trackingLocation = LocationData(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        speedMs = location.speed,
                        bearing = location.bearing,
                        accuracy = location.accuracy,
                        altitude = if (location.hasAltitude()) location.altitude else 0.0,
                        timestamp = location.time,
                        isMock = false
                    )

                    _currentLocation.value = trackingLocation

                    // Cache location offline
                    cacheLocationOffline(trackingLocation)

                    // Adjust adaptive interval based on speed (m/s)
                    adjustAdaptiveInterval(location.speed)

                    trySend(trackingLocation)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            callback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }

    private fun adjustAdaptiveInterval(speedMs: Float) {
        // Speed > 20 km/h (5.5 m/s) -> Fast 2-3s interval
        // Walking 1-5.5 m/s -> 5s interval
        // Idle < 1 m/s -> 15-20s interval
        currentIntervalMs = when {
            speedMs > 5.5f -> 2500L
            speedMs > 1.0f -> 5000L
            else -> 15000L
        }
    }

    override fun cacheLocationOffline(location: LocationData) {
        try {
            val pendingListJson = sharedPrefs.getString("cached_locations", "[]") ?: "[]"
            val array = JSONArray(pendingListJson)
            val obj = JSONObject().apply {
                put("lat", location.latitude)
                put("lng", location.longitude)
                put("speed", location.speedMs)
                put("bearing", location.bearing)
                put("accuracy", location.accuracy)
                put("altitude", location.altitude)
                put("time", location.timestamp)
            }
            array.put(obj)
            sharedPrefs.edit().putString("cached_locations", array.toString()).apply()
        } catch (e: Exception) {
            Log.e("RealLocationProvider", "Failed to cache location offline", e)
        }
    }

    override fun getAndClearCachedLocations(): List<LocationData> {
        val result = mutableListOf<LocationData>()
        try {
            val pendingListJson = sharedPrefs.getString("cached_locations", "[]") ?: "[]"
            val array = JSONArray(pendingListJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    LocationData(
                        latitude = obj.getDouble("lat"),
                        longitude = obj.getDouble("lng"),
                        speedMs = obj.getDouble("speed").toFloat(),
                        bearing = obj.getDouble("bearing").toFloat(),
                        accuracy = obj.optDouble("accuracy", 5.0).toFloat(),
                        altitude = obj.optDouble("altitude", 0.0),
                        timestamp = obj.getLong("time"),
                        isMock = false
                    )
                )
            }
            sharedPrefs.edit().remove("cached_locations").apply()
        } catch (e: Exception) {
            Log.e("RealLocationProvider", "Error retrieving cached locations", e)
        }
        return result
    }
}
