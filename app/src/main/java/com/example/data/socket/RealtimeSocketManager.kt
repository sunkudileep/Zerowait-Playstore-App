package com.example.data.socket

import android.util.Log
import com.example.data.location.LocationData
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

class RealtimeSocketManager {

    private var socket: Socket? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _lastSocketError = MutableStateFlow<String?>(null)
    val lastSocketError: StateFlow<String?> = _lastSocketError.asStateFlow()

    private val _incomingDriverLocation = MutableStateFlow<LocationData?>(null)
    val incomingDriverLocation: StateFlow<LocationData?> = _incomingDriverLocation.asStateFlow()

    private val _trackingStatus = MutableStateFlow<String>("IDLE")
    val trackingStatus: StateFlow<String> = _trackingStatus.asStateFlow()

    fun connect(serverUrl: String, jwtToken: String) {
        if (socket != null && socket!!.connected()) return

        try {
            val options = IO.Options().apply {
                forceNew = true
                reconnection = true
                reconnectionAttempts = 15
                reconnectionDelay = 1000L
                reconnectionDelayMax = 5000L
                query = "token=$jwtToken"
                auth = mapOf("token" to jwtToken)
            }

            socket = IO.socket(serverUrl, options)

            socket?.on(Socket.EVENT_CONNECT) {
                Log.d("RealtimeSocketManager", "Socket connected successfully to $serverUrl")
                _isConnected.value = true
                _lastSocketError.value = null
            }

            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.w("RealtimeSocketManager", "Socket disconnected")
                _isConnected.value = false
            }

            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val errorMsg = args.firstOrNull()?.toString() ?: "Unknown socket connection error"
                Log.e("RealtimeSocketManager", "Socket connection error: $errorMsg")
                _isConnected.value = false
                _lastSocketError.value = errorMsg
            }

            // Backend listener events
            socket?.on("driver_location_updated") { args ->
                try {
                    val json = args.firstOrNull() as? JSONObject
                    if (json != null) {
                        val lat = json.getDouble("latitude")
                        val lng = json.getDouble("longitude")
                        val speed = json.optDouble("speed", 0.0).toFloat()
                        val bearing = json.optDouble("bearing", 0.0).toFloat()
                        val accuracy = json.optDouble("accuracy", 5.0).toFloat()
                        val timestamp = json.optLong("timestamp", System.currentTimeMillis())

                        _incomingDriverLocation.value = LocationData(
                            latitude = lat,
                            longitude = lng,
                            speedMs = speed,
                            bearing = bearing,
                            accuracy = accuracy,
                            timestamp = timestamp
                        )
                    }
                } catch (e: Exception) {
                    Log.e("RealtimeSocketManager", "Error parsing driver_location_updated event", e)
                }
            }

            socket?.on("tracking_started") {
                _trackingStatus.value = "ACTIVE"
            }

            socket?.on("tracking_stopped") {
                _trackingStatus.value = "STOPPED"
            }

            socket?.connect()
        } catch (e: Exception) {
            Log.e("RealtimeSocketManager", "Failed to initialize socket client", e)
            _lastSocketError.value = e.message
        }
    }

    fun emitLocationUpdate(
        orderId: String,
        riderId: String,
        location: LocationData
    ) {
        if (socket == null || !socket!!.connected()) {
            Log.w("RealtimeSocketManager", "Socket not connected. Update buffered.")
            return
        }

        try {
            val data = JSONObject().apply {
                put("order_id", orderId)
                put("driver_id", riderId)
                put("latitude", location.latitude)
                put("longitude", location.longitude)
                put("speed", location.speedMs)
                put("bearing", location.bearing)
                put("accuracy", location.accuracy)
                put("altitude", location.altitude)
                put("timestamp", location.timestamp)
            }

            socket?.emit("location:update", data)
            Log.d("RealtimeSocketManager", "Emitted location:update for order $orderId")
        } catch (e: Exception) {
            Log.e("RealtimeSocketManager", "Failed to emit location update", e)
        }
    }

    fun disconnect() {
        try {
            socket?.disconnect()
            socket?.off()
            socket = null
            _isConnected.value = false
        } catch (e: Exception) {
            Log.e("RealtimeSocketManager", "Error disconnecting socket", e)
        }
    }
}
