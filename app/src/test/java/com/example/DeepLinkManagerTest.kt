package com.example

import android.net.Uri
import com.example.utils.DeepLinkDestination
import com.example.utils.DeepLinkManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeepLinkManagerTest {

    @Test
    fun testParseCustomSchemeRestaurant() {
        val uri = Uri.parse("zerowait://restaurant/R101")
        val destination = DeepLinkManager.parseUri(uri)
        assertTrue(destination is DeepLinkDestination.RestaurantDetail)
        assertEquals("R101", (destination as DeepLinkDestination.RestaurantDetail).restaurantId)
    }

    @Test
    fun testParseCustomSchemeTracking() {
        val uri = Uri.parse("zerowait://tracking/ZW-8899")
        val destination = DeepLinkManager.parseUri(uri)
        assertTrue(destination is DeepLinkDestination.OrderTracking)
        assertEquals("ZW-8899", (destination as DeepLinkDestination.OrderTracking).orderId)
    }

    @Test
    fun testParseCustomSchemeWallet() {
        val uri = Uri.parse("zerowait://wallet")
        val destination = DeepLinkManager.parseUri(uri)
        assertEquals(DeepLinkDestination.Wallet, destination)
    }

    @Test
    fun testParseUniversalWebLinkReferral() {
        val uri = Uri.parse("https://zerowait.app/referral/ZERO9988")
        val destination = DeepLinkManager.parseUri(uri)
        assertTrue(destination is DeepLinkDestination.Referral)
        assertEquals("ZERO9988", (destination as DeepLinkDestination.Referral).code)
    }

    @Test
    fun testDestinationToRoute() {
        val dest = DeepLinkDestination.RestaurantDetail("REST_123")
        val route = DeepLinkManager.destinationToRoute(dest)
        assertEquals("restaurant_detail/REST_123", route)
    }
}
