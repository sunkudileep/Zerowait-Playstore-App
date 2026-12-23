package com.example.di

import android.content.Context
import com.example.data.location.LocationProvider
import com.example.data.location.RealLocationProvider
import com.example.data.repository.TrackingRepository
import com.example.data.repository.TrackingRepositoryImpl
import com.example.data.socket.RealtimeSocketManager

object TrackingModule {

    @Volatile
    private var locationProviderInstance: LocationProvider? = null

    @Volatile
    private var socketManagerInstance: RealtimeSocketManager? = null

    @Volatile
    private var repositoryInstance: TrackingRepository? = null

    fun provideLocationProvider(context: Context): LocationProvider {
        return locationProviderInstance ?: synchronized(this) {
            locationProviderInstance ?: RealLocationProvider(context.applicationContext).also {
                locationProviderInstance = it
            }
        }
    }

    fun provideRealtimeSocketManager(): RealtimeSocketManager {
        return socketManagerInstance ?: synchronized(this) {
            socketManagerInstance ?: RealtimeSocketManager().also {
                socketManagerInstance = it
            }
        }
    }

    fun provideTrackingRepository(context: Context): TrackingRepository {
        return repositoryInstance ?: synchronized(this) {
            val locProvider = provideLocationProvider(context)
            val socketManager = provideRealtimeSocketManager()
            repositoryInstance ?: TrackingRepositoryImpl(locProvider, socketManager).also {
                repositoryInstance = it
            }
        }
    }
}
