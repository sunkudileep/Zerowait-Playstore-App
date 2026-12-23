package com.example.data.location

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

class FakeLocationProvider(
    private val startLat: Double = 12.9716,
    private val startLng: Double = 77.5946
) : LocationProvider {

    private val _currentLocation = MutableStateFlow<LocationData?>(
        LocationData(
            latitude = startLat,
            longitude = startLng,
            speedMs = 4.5f,
            bearing = 90f,
            accuracy = 3.0f,
            altitude = 920.0
        )
    )
    override val currentLocation: StateFlow<LocationData?> = _currentLocation.asStateFlow()

    private val cachedLocations = mutableListOf<LocationData>()

    override fun getLocationUpdates(customIntervalMs: Long?): Flow<LocationData> = flow {
        var currentLat = startLat
        var currentLng = startLng
        var step = 0

        while (true) {
            val interval = customIntervalMs ?: 3000L
            delay(interval)
            step++
            currentLat += 0.0001
            currentLng += 0.00015
            val data = LocationData(
                latitude = currentLat,
                longitude = currentLng,
                speedMs = 5.2f,
                bearing = (step * 10 % 360).toFloat(),
                accuracy = 4.0f,
                altitude = 920.0,
                timestamp = System.currentTimeMillis()
            )
            _currentLocation.value = data
            emit(data)
        }
    }

    override fun cacheLocationOffline(location: LocationData) {
        cachedLocations.add(location)
    }

    override fun getAndClearCachedLocations(): List<LocationData> {
        val list = cachedLocations.toList()
        cachedLocations.clear()
        return list
    }
}
