package com.example.utils

import android.net.Uri
import android.util.Log

sealed class DeepLinkDestination {
    data class RestaurantDetail(val restaurantId: String) : DeepLinkDestination()
    data class OrderTracking(val orderId: String) : DeepLinkDestination()
    object Cart : DeepLinkDestination()
    object Wallet : DeepLinkDestination()
    object Offers : DeepLinkDestination()
    data class Referral(val code: String) : DeepLinkDestination()
    data class ReservationDetail(val reservationId: String) : DeepLinkDestination()
    object AiAssistant : DeepLinkDestination()
    object HealthyMarketplace : DeepLinkDestination()
    object QrScanner : DeepLinkDestination()
    object Profile : DeepLinkDestination()
    object Notifications : DeepLinkDestination()
    data class Search(val query: String? = null) : DeepLinkDestination()
    data class Unknown(val rawUri: String) : DeepLinkDestination()
}

// Enterprise DeepLink and Universal App Link Resolver for ZeroWait.
object DeepLinkManager {

    private const val TAG = "DeepLinkManager"
    const val SCHEME_CUSTOM = "zerowait"
    const val HOST_WEB = "zerowait.app"

    fun parseUri(uri: Uri?): DeepLinkDestination? {
        if (uri == null) return null
        Log.d(TAG, "Parsing incoming DeepLink URI: $uri")

        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        val pathSegments = uri.pathSegments ?: emptyList()

        if (scheme == SCHEME_CUSTOM) {
            return when (host) {
                "restaurant" -> {
                    val id = pathSegments.firstOrNull() ?: uri.getQueryParameter("id") ?: "R1"
                    DeepLinkDestination.RestaurantDetail(id)
                }
                "tracking", "order" -> {
                    val orderId = pathSegments.firstOrNull() ?: uri.getQueryParameter("orderId") ?: "ZW-98421"
                    DeepLinkDestination.OrderTracking(orderId)
                }
                "cart" -> DeepLinkDestination.Cart
                "wallet" -> DeepLinkDestination.Wallet
                "offers", "coupons" -> DeepLinkDestination.Offers
                "referral", "refer" -> {
                    val code = pathSegments.firstOrNull() ?: uri.getQueryParameter("code") ?: "ZEROWAIT50"
                    DeepLinkDestination.Referral(code)
                }
                "reservation" -> {
                    val resId = pathSegments.firstOrNull() ?: uri.getQueryParameter("id") ?: "RES-101"
                    DeepLinkDestination.ReservationDetail(resId)
                }
                "ai" -> DeepLinkDestination.AiAssistant
                "healthy" -> DeepLinkDestination.HealthyMarketplace
                "qr" -> DeepLinkDestination.QrScanner
                "profile" -> DeepLinkDestination.Profile
                "notifications" -> DeepLinkDestination.Notifications
                "search" -> DeepLinkDestination.Search(uri.getQueryParameter("q"))
                else -> DeepLinkDestination.Unknown(uri.toString())
            }
        } else if (scheme == "http" || scheme == "https") {
            if (host != null && (host == HOST_WEB || host.endsWith(".$HOST_WEB"))) {
                if (pathSegments.isEmpty()) return DeepLinkDestination.Unknown(uri.toString())

                return when (pathSegments[0].lowercase()) {
                    "restaurant" -> {
                        val id = pathSegments.getOrNull(1) ?: "R1"
                        DeepLinkDestination.RestaurantDetail(id)
                    }
                    "tracking", "order" -> {
                        val orderId = pathSegments.getOrNull(1) ?: "ZW-98421"
                        DeepLinkDestination.OrderTracking(orderId)
                    }
                    "cart" -> DeepLinkDestination.Cart
                    "wallet" -> DeepLinkDestination.Wallet
                    "offers" -> DeepLinkDestination.Offers
                    "referral", "refer" -> {
                        val code = pathSegments.getOrNull(1) ?: uri.getQueryParameter("code") ?: "ZEROWAIT50"
                        DeepLinkDestination.Referral(code)
                    }
                    "reservation" -> {
                        val resId = pathSegments.getOrNull(1) ?: "RES-101"
                        DeepLinkDestination.ReservationDetail(resId)
                    }
                    "ai" -> DeepLinkDestination.AiAssistant
                    "healthy" -> DeepLinkDestination.HealthyMarketplace
                    "qr" -> DeepLinkDestination.QrScanner
                    "profile" -> DeepLinkDestination.Profile
                    "notifications" -> DeepLinkDestination.Notifications
                    "search" -> DeepLinkDestination.Search(uri.getQueryParameter("q"))
                    else -> DeepLinkDestination.Unknown(uri.toString())
                }
            }
        }
        return DeepLinkDestination.Unknown(uri.toString())
    }

    fun destinationToRoute(destination: DeepLinkDestination): String {
        return when (destination) {
            is DeepLinkDestination.RestaurantDetail -> "restaurant_detail/${destination.restaurantId}"
            is DeepLinkDestination.OrderTracking -> "tracking"
            is DeepLinkDestination.Cart -> "cart"
            is DeepLinkDestination.Wallet -> "wallet"
            is DeepLinkDestination.Offers -> "offers"
            is DeepLinkDestination.Referral -> "offers"
            is DeepLinkDestination.ReservationDetail -> "dining_reservations"
            is DeepLinkDestination.AiAssistant -> "home"
            is DeepLinkDestination.HealthyMarketplace -> "healthy_home"
            is DeepLinkDestination.QrScanner -> "mobile_qr_scanner"
            is DeepLinkDestination.Profile -> "profile"
            is DeepLinkDestination.Notifications -> "notifications"
            is DeepLinkDestination.Search -> "search"
            is DeepLinkDestination.Unknown -> "home"
        }
    }

    fun buildShareableLink(type: String, idOrCode: String): String {
        return "https://zerowait.app/$type/$idOrCode"
    }
}
