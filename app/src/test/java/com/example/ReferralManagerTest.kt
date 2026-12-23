package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.utils.ReferralManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReferralManagerTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun testGetReferralInfoGeneratesCode() {
        val info = ReferralManager.getReferralInfo(context, "USER_ABC123")
        assertTrue(info.code.startsWith("ZERO"))
        assertEquals(3, info.totalReferralsCount)
    }

    @Test
    fun testApplyReferralCodeSuccessAndDuplicatePrevention() {
        val testCode = "ZEROJOIN50"
        val (success1, msg1) = ReferralManager.applyReferralCode(context, testCode)
        assertTrue(success1)
        assertTrue(msg1.contains("Wallet"))

        // Duplicate apply attempt
        val (success2, msg2) = ReferralManager.applyReferralCode(context, testCode)
        assertFalse(success2)
        assertTrue(msg2.contains("already redeemed"))
    }
}
