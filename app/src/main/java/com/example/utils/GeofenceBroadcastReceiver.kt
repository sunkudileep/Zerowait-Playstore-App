package com.example.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import com.example.data.ZeroDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("GeofenceReceiver", "Geofence event received in broadcast receiver!")

        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        if (geofencingEvent == null) {
            Log.e("GeofenceReceiver", "GeofencingEvent is null")
            return
        }

        if (geofencingEvent.hasError()) {
            val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
            Log.e("GeofenceReceiver", "Geofencing error: $errorMessage")
            return
        }

        val geofenceTransition = geofencingEvent.geofenceTransition

        // Check for enter or dwell transitions
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER || 
            geofenceTransition == Geofence.GEOFENCE_TRANSITION_DWELL) {
            
            val triggeringGeofences = geofencingEvent.triggeringGeofences ?: emptyList()
            Log.d("GeofenceReceiver", "Triggered geofences count: ${triggeringGeofences.size}")

            for (geofence in triggeringGeofences) {
                val reservationId = geofence.requestId
                Log.d("GeofenceReceiver", "Geofence triggered for reservationId: $reservationId")
                
                // Process the check-in asynchronously
                processAutoCheckIn(context, reservationId)
            }
        } else {
            Log.d("GeofenceReceiver", "Geofence transition other than ENTER/DWELL: $geofenceTransition")
        }
    }

    fun processAutoCheckIn(context: Context, reservationId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ZeroDatabase.getDatabase(context)
                val dao = db.zeroDao()
                
                val reservation = dao.getDiningReservationById(reservationId)
                if (reservation != null) {
                    if (reservation.status != "CUSTOMER_CHECKED_IN" && reservation.status != "DINING_COMPLETED" && reservation.status != "CANCELLED") {
                        // Update status in the database
                        dao.updateDiningReservationStatus(reservationId, "CUSTOMER_CHECKED_IN")
                        Log.d("GeofenceReceiver", "Successfully checked in reservation $reservationId via Geofencing!")
                        
                        // Send system notification
                        NotificationHelper.showNotification(
                            context = context,
                            title = "Auto Checked-In! 📍",
                            message = "Welcome to ${reservation.restaurantName}! Your table check-in has been automatically verified via GPS proximity."
                        )
                    } else {
                        Log.d("GeofenceReceiver", "Reservation $reservationId is already checked in or closed (status: ${reservation.status}).")
                    }
                } else {
                    Log.e("GeofenceReceiver", "Reservation with ID $reservationId not found in database.")
                }
            } catch (e: Exception) {
                Log.e("GeofenceReceiver", "Error in processAutoCheckIn coroutine", e)
            }
        }
    }
}
