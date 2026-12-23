package com.example.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity

object NotificationHelper {

    const val CHANNEL_ORDERS = "zerowait_orders"
    const val CHANNEL_RESERVATIONS = "zerowait_reservations"
    const val CHANNEL_OFFERS = "zerowait_offers"
    const val CHANNEL_SECURITY = "zerowait_security"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val ordersChannel = NotificationChannel(
                CHANNEL_ORDERS,
                "Order & Delivery Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Live food preparation, driver tracking, and delivery notifications."
                enableLights(true)
                enableVibration(true)
            }

            val reservationsChannel = NotificationChannel(
                CHANNEL_RESERVATIONS,
                "Dining & Reservations",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Table booking confirmations, reminders, and waitlist alerts."
                enableLights(true)
                enableVibration(true)
            }

            val offersChannel = NotificationChannel(
                CHANNEL_OFFERS,
                "Offers & Rewards",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Exclusive discounts, flash sales, and ZeroWait Cash rewards."
            }

            val securityChannel = NotificationChannel(
                CHANNEL_SECURITY,
                "Security & Account",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Login alerts, password changes, and payment confirmations."
            }

            manager.createNotificationChannels(listOf(ordersChannel, reservationsChannel, offersChannel, securityChannel))
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        message: String,
        channelId: String = CHANNEL_ORDERS,
        deepLinkUrl: String? = "zerowait://home",
        actionText: String? = null,
        actionDeepLinkUrl: String? = null
    ) {
        createNotificationChannels(context)

        // Primary tap intent with embedded deep link
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!deepLinkUrl.isNull_or_Blank()) {
                data = Uri.parse(deepLinkUrl)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        // Optional action button (e.g., "Track Order", "View Reservation")
        if (!actionText.isNullOrBlank() && !actionDeepLinkUrl.isNullOrBlank()) {
            val actionIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                data = Uri.parse(actionDeepLinkUrl)
            }
            val actionPendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 10000 + 1).toInt(),
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(com.example.R.mipmap.ic_launcher, actionText, actionPendingIntent)
        }

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            val notificationId = Math.abs((title + message).hashCode())
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun String?.isNull_or_Blank(): Boolean = this == null || this.trim().isEmpty()
}
