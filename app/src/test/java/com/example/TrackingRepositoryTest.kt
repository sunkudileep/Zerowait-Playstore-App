package com.example

import com.example.data.location.FakeLocationProvider
import com.example.data.repository.TrackingRepositoryImpl
import com.example.data.socket.RealtimeSocketManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class TrackingRepositoryTest {

    private lateinit var fakeLocationProvider: FakeLocationProvider
    private lateinit var socketManager: RealtimeSocketManager
    private lateinit var trackingRepository: TrackingRepositoryImpl

    @Before
    fun setUp() {
        fakeLocationProvider = FakeLocationProvider(startLat = 12.9716, startLng = 77.5946)
        socketManager = RealtimeSocketManager()
        trackingRepository = TrackingRepositoryImpl(
            locationProvider = fakeLocationProvider,
            socketManager = socketManager
        )
    }

    @Test
    fun testInitialLocationIsNotNull() = runBlocking {
        val location = fakeLocationProvider.currentLocation.value
        assertNotNull(location)
        assertEquals(12.9716, location!!.latitude, 0.0001)
        assertEquals(77.5946, location.longitude, 0.0001)
    }

    @Test
    fun testOfflineCachingAndClear() {
        val testData = com.example.data.location.LocationData(
            latitude = 12.9800,
            longitude = 77.6000,
            speedMs = 3.5f,
            bearing = 45f,
            accuracy = 2.5f
        )
        fakeLocationProvider.cacheLocationOffline(testData)
        val cached = fakeLocationProvider.getAndClearCachedLocations()
        
        assertEquals(1, cached.size)
        assertEquals(12.9800, cached[0].latitude, 0.0001)

        val cleared = fakeLocationProvider.getAndClearCachedLocations()
        assertEquals(0, cleared.size)
    }
}
