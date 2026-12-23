package com.example.utils

import java.util.Locale

fun Double.formatIndianCurrency(): String {
    if (this < 0) return "-" + (-this).formatIndianCurrency()
    
    val longAmount = this.toLong()
    val hasDecimal = (this - longAmount) > 0.005
    val formattedDec = if (hasDecimal) {
        val decValue = String.format(Locale.US, "%.2f", this - longAmount)
        if (decValue.length > 2) decValue.substring(1) else "" // ".50", ".99" etc.
    } else {
        ""
    }
    
    val amtStr = longAmount.toString()
    val len = amtStr.length
    if (len <= 3) {
        return "₹$amtStr$formattedDec"
    }
    
    val lastThree = amtStr.substring(len - 3)
    val remaining = amtStr.substring(0, len - 3)
    
    val sb = java.lang.StringBuilder()
    var i = remaining.length - 1
    var count = 0
    while (i >= 0) {
        sb.append(remaining[i])
        count++
        if (count == 2 && i > 0) {
            sb.append(",")
            count = 0
        }
        i--
    }
    val formattedRemaining = sb.reverse().toString()
    return "₹$formattedRemaining,$lastThree$formattedDec"
}

fun formatRupee(amount: Double): String {
    return amount.formatIndianCurrency()
}

fun Number.toInr(): String {
    return this.toDouble().formatIndianCurrency()
}

