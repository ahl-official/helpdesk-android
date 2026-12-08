package com.ahl.helpdesk.data.api

import android.content.Context
import com.ahl.helpdesk.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    private var cookieJar: PersistentCookieJar? = null
    private var apiService: AhlApiService? = null
    val baseUrl: String = BuildConfig.BASE_URL

    fun init(context: Context) {
        val jar = PersistentCookieJar(context.applicationContext)
        cookieJar = jar

        val logging = HttpLoggingInterceptor { message ->
            var sanitized = message
            // Sanitize sensitive header fields
            if (sanitized.startsWith("Cookie:", ignoreCase = true) || sanitized.startsWith("Set-Cookie:", ignoreCase = true)) {
                sanitized = sanitized.substringBefore(":") + ": [REDACTED_SESSION_COOKIE]"
            }
            // Sanitize sensitive body fields (OTP and Phone Numbers)
            if (sanitized.contains("\"otp\"", ignoreCase = true) || sanitized.contains("\"waNumber\"", ignoreCase = true)) {
                sanitized = sanitized.replace(Regex("\"otp\"\\s*:\\s*\"[^\"]+\""), "\"otp\":\"[REDACTED]\"")
                    .replace(Regex("\"waNumber\"\\s*:\\s*\"[^\"]+\""), "\"waNumber\":\"[REDACTED]\"")
            }
            android.util.Log.d("OkHttp", sanitized)
        }.apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(45, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .cookieJar(jar)
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(AhlApiService::class.java)
    }

    fun getService(): AhlApiService {
        return apiService ?: error("NetworkClient not initialized. Call NetworkClient.init(context) in Application / Activity.")
    }

    fun getCookieJar(): PersistentCookieJar? = cookieJar
}
