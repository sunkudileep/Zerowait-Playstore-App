package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ZeroDao {
    // --- Cart ---
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity)

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE itemId = :itemId")
    suspend fun deleteCartItem(itemId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // --- Favorites ---
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE restaurantId = :restaurantId")
    suspend fun removeFavorite(restaurantId: String)

    @Query("SELECT EXISTS(SELECT * FROM favorites WHERE restaurantId = :restaurantId)")
    fun isFavorite(restaurantId: String): Flow<Boolean>

    // --- Addresses ---
    @Query("SELECT * FROM addresses")
    fun getAddresses(): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity)

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun deleteAddress(id: Int)

    @Query("UPDATE addresses SET isDefault = (id = :id)")
    suspend fun setDefaultAddress(id: Int)

    // --- Orders ---
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status WHERE orderId = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)

    // --- Dining Tables ---
    @Query("SELECT * FROM dining_tables WHERE restaurantId = :restaurantId")
    fun getDiningTables(restaurantId: String): Flow<List<DiningTableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningTable(table: DiningTableEntity)

    @Query("UPDATE dining_tables SET isAvailable = :isAvailable WHERE tableId = :tableId")
    suspend fun updateTableAvailability(tableId: String, isAvailable: Boolean)

    // --- Dining Reservations ---
    @Query("SELECT * FROM dining_reservations ORDER BY timestamp DESC")
    fun getDiningReservations(): Flow<List<DiningReservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningReservation(reservation: DiningReservationEntity)

    @Query("SELECT * FROM dining_reservations WHERE reservationId = :reservationId")
    suspend fun getDiningReservationById(reservationId: String): DiningReservationEntity?

    @Query("UPDATE dining_reservations SET status = :status WHERE reservationId = :reservationId")
    suspend fun updateDiningReservationStatus(reservationId: String, status: String)

    @Query("UPDATE dining_reservations SET preOrderSummary = :summary, preOrderAmount = :amount WHERE reservationId = :reservationId")
    suspend fun updateDiningPreOrder(reservationId: String, summary: String, amount: Double)

    @Query("UPDATE dining_reservations SET paymentStatus = :paymentStatus, paymentMethod = :paymentMethod WHERE reservationId = :reservationId")
    suspend fun updateDiningPaymentStatus(reservationId: String, paymentStatus: String, paymentMethod: String)
 
    // --- Dining Split Bills ---
    @Query("SELECT * FROM dining_split_bills WHERE reservationId = :reservationId")
    fun getSplitBillsForReservation(reservationId: String): Flow<List<DiningSplitBillEntity>>
 
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitBill(splitBill: DiningSplitBillEntity)
 
    @Query("UPDATE dining_split_bills SET status = :status WHERE splitBillId = :splitBillId")
    suspend fun updateSplitBillStatus(splitBillId: String, status: String)
 
    @Query("DELETE FROM dining_split_bills WHERE reservationId = :reservationId")
    suspend fun deleteSplitBillsForReservation(reservationId: String)

    // --- Dining Waitlists ---
    @Query("SELECT * FROM dining_waitlists WHERE restaurantId = :restaurantId ORDER BY queuePosition ASC")
    fun getWaitlistForRestaurant(restaurantId: String): Flow<List<WaitlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaitlistEntry(entry: WaitlistEntity)

    @Query("DELETE FROM dining_waitlists WHERE id = :id")
    suspend fun deleteWaitlistEntry(id: Int)

    // --- Dining Payments ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningPayment(payment: DiningPaymentEntity)

    // --- Dining Reviews ---
    @Query("SELECT * FROM dining_reviews WHERE restaurantId = :restaurantId ORDER BY timestamp DESC")
    fun getDiningReviews(restaurantId: String): Flow<List<DiningReviewEntity>>

    @Query("SELECT * FROM dining_reviews ORDER BY timestamp DESC")
    fun getAllDiningReviews(): Flow<List<DiningReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningReview(review: DiningReviewEntity)

    // --- Dining Offers ---
    @Query("SELECT * FROM dining_offers WHERE restaurantId = :restaurantId")
    fun getDiningOffers(restaurantId: String): Flow<List<DiningOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningOffer(offer: DiningOfferEntity)

    // --- Dining Notifications ---
    @Query("SELECT * FROM dining_notifications ORDER BY timestamp DESC")
    fun getDiningNotifications(): Flow<List<DiningNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiningNotification(notification: DiningNotificationEntity)

    // --- Room Caching for Restaurant and Menu ---
    @Query("SELECT * FROM cached_restaurants")
    fun getCachedRestaurantsFlow(): Flow<List<CachedRestaurantEntity>>

    @Query("SELECT * FROM cached_restaurants")
    suspend fun getCachedRestaurants(): List<CachedRestaurantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedRestaurants(restaurants: List<CachedRestaurantEntity>)

    @Query("DELETE FROM cached_restaurants")
    suspend fun clearCachedRestaurants()

    @Query("SELECT * FROM cached_menu_items")
    fun getAllCachedMenuItemsFlow(): Flow<List<CachedMenuItemEntity>>

    @Query("SELECT * FROM cached_menu_items WHERE restaurantId = :restaurantId")
    suspend fun getCachedMenuItemsForRestaurant(restaurantId: String): List<CachedMenuItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedMenuItems(menuItems: List<CachedMenuItemEntity>)

    @Query("DELETE FROM cached_menu_items WHERE restaurantId = :restaurantId")
    suspend fun clearCachedMenuItemsForRestaurant(restaurantId: String)

    @Query("DELETE FROM cached_menu_items")
    suspend fun clearAllCachedMenuItems()
}

