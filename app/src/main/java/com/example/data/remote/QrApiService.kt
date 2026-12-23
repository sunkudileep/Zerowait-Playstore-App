package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class QrVerificationRequest(
    @Json(name = "qr_code") val qrCode: String,
    @Json(name = "merchant_id") val merchantId: String? = null,
    @Json(name = "order_id") val orderId: String? = null,
    @Json(name = "device_id") val deviceId: String? = null,
    @Json(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "auth_token") val authToken: String? = null
)

@JsonClass(generateAdapter = true)
data class QrVerificationResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String,
    @Json(name = "order_id") val orderId: String? = null,
    @Json(name = "table_number") val tableNumber: String? = null,
    @Json(name = "merchant_name") val merchantName: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "error_code") val errorCode: String? = null
)

interface QrApiService {
    @POST("api/orders/verify-qr")
    suspend fun verifyQrCode(
        @Body request: QrVerificationRequest
    ): Response<QrVerificationResponse>
}
