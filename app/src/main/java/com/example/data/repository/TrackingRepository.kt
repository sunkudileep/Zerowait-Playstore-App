package com.example.data.repository

import com.example.data.location.LocationData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TrackingRepository {
    val currentLocation: StateFlow<LocationData?>
    val isSocketConnected: StateFlow<Boolean>
    val socketError: StateFlow<String?>
    
    fun startLiveTracking(orderId: String, riderId: String, jwtToken: String): Flow<LocationData>
    fun stopLiveTracking()
    fun syncOfflineLocations()
}
