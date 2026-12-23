package com.example.utils

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

class GeofenceManager(private val context: Context) {

    private val geofencingClient = LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        // Set FLAG_MUTABLE because Geofencing API needs to append triggering details
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    /**
     * Checks if location permissions are granted.
     */
    fun hasLocationPermissions(): Boolean {
        val fineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocation && coarseLocation
    }

    /**
     * Checks if background location is granted (required for background geofencing on Android 10+).
     */
    fun hasBackgroundLocationPermission(): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            return true
        }
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Registers a geofence for a pending dining reservation.
     * @param reservationId Unique identifier for the geofence request ID
     * @param latitude Venue center latitude
     * @param longitude Venue center longitude
     * @param radius Radius in meters (default 100 meters)
     */
    fun registerGeofence(
        reservationId: String,
        latitude: Double,
        longitude: Double,
        radius: Float = 100f
    ) {
        if (!hasLocationPermissions()) {
            Log.w("GeofenceManager", "Cannot register geofence: Location permissions not granted.")
            return
        }

        try {
            // Build the Geofence object
            val geofence = Geofence.Builder()
                .setRequestId(reservationId)
                .setCircularRegion(latitude, longitude, radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_DWELL)
                .setLoiteringDelay(15000) // 15 seconds dwell time
                .build()

            // Build GeofencingRequest
            val request = GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER or GeofencingRequest.INITIAL_TRIGGER_DWELL)
                .addGeofence(geofence)
                .build()

            // Register with GeofencingClient
            geofencingClient.addGeofences(request, geofencePendingIntent).run {
                addOnSuccessListener {
                    Log.d("GeofenceManager", "Geofence registered successfully for reservation $reservationId at coordinates ($latitude, $longitude) with radius ${radius}m!")
                }
                addOnFailureListener { e ->
                    Log.e("GeofenceManager", "Failed to register geofence for reservation $reservationId", e)
                }
            }
        } catch (e: SecurityException) {
            Log.e("GeofenceManager", "SecurityException during geofence registration", e)
        }
    }

    /**
     * Removes an active geofence.
     */
    fun removeGeofence(reservationId: String) {
        geofencingClient.removeGeofences(listOf(reservationId)).run {
            addOnSuccessListener {
                Log.d("GeofenceManager", "Geofence removed successfully for reservation $reservationId")
            }
            addOnFailureListener { e ->
                Log.e("GeofenceManager", "Failed to remove geofence for reservation $reservationId", e)
            }
        }
    }

    /**
     * Helper to manually trigger check-in simulation (for testing/debug purposes in Emulator).
     */
    fun simulateArrivalTrigger(reservationId: String) {
        Log.d("GeofenceManager", "Simulating GPS arrival proximity trigger for reservation: $reservationId")
        val receiver = GeofenceBroadcastReceiver()
        receiver.processAutoCheckIn(context, reservationId)
    }
}
