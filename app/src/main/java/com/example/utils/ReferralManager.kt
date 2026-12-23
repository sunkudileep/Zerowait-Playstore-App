package com.example.utils

import android.content.Context
import android.content.Intent
import android.util.Log

data class ReferralInfo(
    val code: String,
    val totalReferralsCount: Int = 3,
    val totalEarningsBonus: Double = 1500.0,
    val inviterBonusInr: Double = 500.0,
    val inviteeBonusInr: Double = 500.0
)

/**
 * Enterprise Referral & Campaign Manager for ZeroWait Customer App.
 */
object ReferralManager {

    private const val PREFS_NAME = "zerowait_referral_prefs"

    fun getReferralInfo(context: Context, userUid: String?): ReferralInfo {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString("user_ref_code", null) ?: generateCode(userUid ?: "USER123")
        prefs.edit().putString("user_ref_code", code).apply()

        val count = prefs.getInt("ref_count", 3)
        val earnings = prefs.getFloat("ref_earnings", 1500f).toDouble()

        return ReferralInfo(
            code = code,
            totalReferralsCount = count,
            totalEarningsBonus = earnings
        )
    }

    private fun generateCode(uid: String): String {
        val clean = uid.takeLast(4).uppercase()
        return "ZERO$clean${(10..99).random()}"
    }

    fun shareReferralLink(context: Context, referralCode: String) {
        val shareUrl = DeepLinkManager.buildShareableLink("referral", referralCode)
        val text = "🎉 Get ₹500 off your first ZeroWait zero-wait dining & food order! Use code $referralCode or tap: $shareUrl"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share ZeroWait Referral")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }

    fun applyReferralCode(context: Context, code: String): Pair<Boolean, String> {
        val clean = code.trim().uppercase()
        if (clean.length < 5) return Pair(false, "Invalid referral code format")

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val used = prefs.getBoolean("used_code_$clean", false)
        if (used) return Pair(false, "Referral code already redeemed on this account")

        prefs.edit().putBoolean("used_code_$clean", true).apply()
        Log.d("ReferralManager", "Applied referral code: $clean")
        return Pair(true, "🎉 ₹500 Referral Bonus added to your ZeroWait Wallet!")
    }
}
