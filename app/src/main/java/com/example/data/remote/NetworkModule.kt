package com.example.data.remote

import com.example.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val BASE_URL = "https://api.zerowait.app/"

    private class SecurityHeaderInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val originalRequest = chain.request()

            // Enforce HTTPS
            if (!originalRequest.url.isHttps) {
                val httpsUrl = originalRequest.url.newBuilder().scheme("https").build()
                val secureRequest = originalRequest.newBuilder().url(httpsUrl).build()
                return processRequest(chain, secureRequest)
            }

            return processRequest(chain, originalRequest)
        }

        private fun processRequest(chain: Interceptor.Chain, request: okhttp3.Request): Response {
            val builder = request.newBuilder()
                .header("X-Client-Platform", "Android")
                .header("X-Client-Version", BuildConfig.VERSION_NAME)
                .header("X-Security-Policy", "Enterprise-Strict")

            return chain.proceed(builder.build())
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.HEADERS else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
        redactHeader("Cookie")
        redactHeader("Set-Cookie")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(SecurityHeaderInterceptor())
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val qrApiService: QrApiService = retrofit.create(QrApiService::class.java)
}
