package com.example.data.location

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val speedMs: Float = 0f,
    val bearing: Float = 0f,
    val accuracy: Float = 5f,
    val altitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val isMock: Boolean = false,
    val orderId: String? = null,
    val riderId: String? = null
)

interface LocationProvider {
    val currentLocation: StateFlow<LocationData?>
    fun getLocationUpdates(customIntervalMs: Long? = null): Flow<LocationData>
    fun cacheLocationOffline(location: LocationData)
    fun getAndClearCachedLocations(): List<LocationData>
}
