package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.location.LocationData
import com.example.data.location.RealLocationProvider
import com.example.data.socket.RealtimeSocketManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LocationTrackingService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var locationProvider: RealLocationProvider
    private val socketManager = RealtimeSocketManager()

    private var activeOrderId: String? = null
    private var activeRiderId: String? = null

    companion object {
        const val ACTION_START = "ACTION_START_LOCATION_TRACKING"
        const val ACTION_STOP = "ACTION_STOP_LOCATION_TRACKING"
        const val EXTRA_ORDER_ID = "EXTRA_ORDER_ID"
        const val EXTRA_RIDER_ID = "EXTRA_RIDER_ID"
        const val EXTRA_JWT_TOKEN = "EXTRA_JWT_TOKEN"
        const val EXTRA_SOCKET_URL = "EXTRA_SOCKET_URL"
        private const val NOTIFICATION_ID = 8842
        private const val CHANNEL_ID = "zero_wait_location_tracking"
    }

    override fun onCreate() {
        super.onCreate()
        locationProvider = RealLocationProvider(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                activeOrderId = intent.getStringExtra(EXTRA_ORDER_ID) ?: "ORDER_LIVE"
                activeRiderId = intent.getStringExtra(EXTRA_RIDER_ID) ?: "RIDER_01"
                val jwtToken = intent.getStringExtra(EXTRA_JWT_TOKEN) ?: ""
                val socketUrl = intent.getStringExtra(EXTRA_SOCKET_URL) ?: "https://api.zerowait.app"

                startForegroundServiceNotification()

                if (jwtToken.isNotEmpty()) {
                    socketManager.connect(socketUrl, jwtToken)
                }

                startLocationTracking()
            }
            ACTION_STOP -> {
                stopLocationTracking()
            }
        }
        return START_STICKY
    }

    private fun startForegroundServiceNotification() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ZeroWait Live Order Tracking")
            .setContentText("Sharing real-time delivery GPS location...")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startLocationTracking() {
        serviceScope.launch {
            // First sync any cached offline locations
            val cached = locationProvider.getAndClearCachedLocations()
            if (cached.isNotEmpty()) {
                Log.d("LocationTrackingService", "Syncing ${cached.size} cached offline locations")
                cached.forEach { loc ->
                    activeOrderId?.let { orderId ->
                        activeRiderId?.let { riderId ->
                            socketManager.emitLocationUpdate(orderId, riderId, loc)
                        }
                    }
                }
            }

            locationProvider.getLocationUpdates().collectLatest { location ->
                Log.d("LocationTrackingService", "GPS Update: ${location.latitude}, ${location.longitude}, speed=${location.speedMs} m/s, accuracy=${location.accuracy}m")
                activeOrderId?.let { orderId ->
                    activeRiderId?.let { riderId ->
                        socketManager.emitLocationUpdate(orderId, riderId, location)
                    }
                }
            }
        }
    }

    private fun stopLocationTracking() {
        Log.d("LocationTrackingService", "Stopping location tracking service...")
        socketManager.disconnect()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Delivery Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notification for active delivery location tracking service"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        socketManager.disconnect()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
