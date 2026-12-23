package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String,
    val isVeg: Boolean,
    val restaurantId: String,
    val restaurantName: String,
    val customization: String = ""
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val restaurantId: String,
    val restaurantName: String,
    val rating: Double,
    val cuisine: String,
    val imageUrl: String
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // Home, Work, Other
    val addressLine: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val restaurantName: String,
    val totalAmount: Double,
    val status: String, // CONFIRMED, PREPARING, PICKED_UP, ON_THE_WAY, DELIVERED
    val timestamp: Long,
    val itemsSummary: String // e.g., "Burger x2, Fries x1"
)

// === Fastest Dining Entities ===

@Entity(tableName = "dining_tables")
data class DiningTableEntity(
    @PrimaryKey val tableId: String,
    val restaurantId: String,
    val tableNumber: String,
    val capacity: Int,
    val isAvailable: Boolean,
    val seatingPreference: String // Indoor, Outdoor, Window, Family, Private Room
)

@Entity(tableName = "dining_reservations")
data class DiningReservationEntity(
    @PrimaryKey val reservationId: String,
    val restaurantId: String,
    val restaurantName: String,
    val imageUrl: String,
    val date: String,
    val time: String,
    val guestsCount: Int,
    val seatingPreference: String, // Indoor, Outdoor, Window, Family, Private Room
    val specialOccasion: String, // Birthday, Anniversary, Business, Other
    val specialNotes: String,
    val status: String, // BOOKING_CONFIRMED, TABLE_PREPARED, TABLE_READY, CUSTOMER_CHECKED_IN, DINING_COMPLETED, CANCELLED
    val preOrderSummary: String = "",
    val preOrderAmount: Double = 0.0,
    val paymentStatus: String = "PENDING", // PENDING, PAID
    val paymentMethod: String = "",
    val queuePosition: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dining_waitlists")
data class WaitlistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val restaurantId: String,
    val restaurantName: String,
    val queuePosition: Int,
    val estimatedWaitTimeMins: Int,
    val userName: String,
    val status: String, // WAITING, SEATED, CANCELLED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dining_payments")
data class DiningPaymentEntity(
    @PrimaryKey val paymentId: String,
    val reservationId: String,
    val amount: Double,
    val paymentMethod: String, // UPI, Google Pay, PhonePe, Paytm, BHIM, Card, Net Banking
    val paymentStatus: String, // SUCCESS, FAILED
    val gstInvoiceNo: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dining_reviews")
data class DiningReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val restaurantId: String,
    val restaurantName: String,
    val rating: Double,
    val foodRating: Double,
    val serviceRating: Double,
    val ambienceRating: Double,
    val cleanlinessRating: Double,
    val waitRating: Double,
    val reviewText: String,
    val recommendedDishes: String = "",
    val userName: String = "Guest Rider",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dining_offers")
data class DiningOfferEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val title: String,
    val description: String,
    val code: String,
    val discountPercent: Int
)

@Entity(tableName = "dining_notifications")
data class DiningNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

// === Caching Entities for Offline Support ===

@Entity(tableName = "cached_restaurants")
data class CachedRestaurantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val logoUrl: String,
    val cuisine: String,
    val rating: Double,
    val reviewsCount: Int,
    val distance: Double,
    val eta: String,
    val prepTime: String,
    val deliveryFee: Double,
    val discountText: String,
    val isPremium: Boolean,
    val isFastDelivery: Boolean,
    val latitude: Double,
    val longitude: Double,
    val isOpen: Boolean = true,
    val isActive: Boolean = true,
    val isVerified: Boolean = true,
    val acceptingOrders: Boolean = true,
    val minOrderAmount: Double = 99.0,
    val isFeatured: Boolean = false,
    val restaurantType: String = "Both",
    val deliveryRadius: Double = 6.0
)

@Entity(tableName = "cached_menu_items")
data class CachedMenuItemEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val isVeg: Boolean,
    val isBestSeller: Boolean = false,
    val prepTime: String = "15 mins",
    val calories: Int = 0,
    val discount: Double = 0.0,
    val category: String = "Main Course",
    val isAvailable: Boolean = true,
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false,
    val variantsJson: String = "",
    val addOnsJson: String = ""
)

@Entity(tableName = "dining_split_bills")
data class DiningSplitBillEntity(
    @PrimaryKey val splitBillId: String, // e.g., reservationId_inviteePhone or similar unique ID
    val reservationId: String,
    val inviteeName: String,
    val inviteePhone: String,
    val assignedAmount: Double,
    val referralCode: String,
    val status: String, // PENDING, PAID
    val assignedItems: String = "" // e.g., "Pizza x1, Drinks x1"
)

