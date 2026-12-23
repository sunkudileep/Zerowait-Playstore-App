package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CartItemEntity::class,
        FavoriteEntity::class,
        AddressEntity::class,
        OrderEntity::class,
        DiningTableEntity::class,
        DiningReservationEntity::class,
        WaitlistEntity::class,
        DiningPaymentEntity::class,
        DiningReviewEntity::class,
        DiningOfferEntity::class,
        DiningNotificationEntity::class,
        CachedRestaurantEntity::class,
        CachedMenuItemEntity::class,
        DiningSplitBillEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ZeroDatabase : RoomDatabase() {
    abstract fun zeroDao(): ZeroDao

    companion object {
        @Volatile
        private var INSTANCE: ZeroDatabase? = null

        fun getDatabase(context: Context): ZeroDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZeroDatabase::class.java,
                    "zerowait_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
