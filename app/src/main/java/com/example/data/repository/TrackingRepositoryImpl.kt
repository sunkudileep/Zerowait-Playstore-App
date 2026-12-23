package com.example.data.repository

import android.util.Log
import com.example.data.location.LocationData
import com.example.data.location.LocationProvider
import com.example.data.socket.RealtimeSocketManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class TrackingRepositoryImpl(
    private val locationProvider: LocationProvider,
    private val socketManager: RealtimeSocketManager,
    private val socketUrl: String = "https://api.zerowait.app"
) : TrackingRepository {

    override val currentLocation: StateFlow<LocationData?> = locationProvider.currentLocation
    override val isSocketConnected: StateFlow<Boolean> = socketManager.isConnected
    override val socketError: StateFlow<String?> = socketManager.lastSocketError

    private var activeOrderId: String? = null
    private var activeRiderId: String? = null

    override fun startLiveTracking(
        orderId: String,
        riderId: String,
        jwtToken: String
    ): Flow<LocationData> {
        activeOrderId = orderId
        activeRiderId = riderId

        if (jwtToken.isNotEmpty()) {
            socketManager.connect(socketUrl, jwtToken)
        }

        return locationProvider.getLocationUpdates().onEach { location ->
            // Stream to socket
            if (activeOrderId != null && activeRiderId != null) {
                socketManager.emitLocationUpdate(
                    orderId = activeOrderId!!,
                    riderId = activeRiderId!!,
                    location = location
                )
            }
        }
    }

    override fun syncOfflineLocations() {
        val cached = locationProvider.getAndClearCachedLocations()
        if (cached.isNotEmpty() && activeOrderId != null && activeRiderId != null) {
            Log.d("TrackingRepositoryImpl", "Syncing ${cached.size} offline GPS fixes...")
            cached.forEach { loc ->
                socketManager.emitLocationUpdate(
                    orderId = activeOrderId!!,
                    riderId = activeRiderId!!,
                    location = loc
                )
            }
        }
    }

    override fun stopLiveTracking() {
        socketManager.disconnect()
        activeOrderId = null
        activeRiderId = null
    }
}
