package com.nadiub.app.data.remote

import com.google.gson.GsonBuilder
import com.nadiub.app.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    var userToken: String = BuildConfig.SUPABASE_KEY

    // Flag yang bisa diobservasi UI ketika token expired
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired

    fun resetSessionExpired() {
        _sessionExpired.value = false
    }

    private fun buildOkHttpClient(token: String): OkHttpClient {
        val authInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("apikey", BuildConfig.SUPABASE_KEY)
                .header("Authorization", "Bearer $token")
                .header("Content-Type", "application/json")
                .build()
            val response = chain.proceed(request)
            // Hanya trigger sessionExpired jika:
            // 1. Response 401
            // 2. Bukan dari endpoint auth (login/register)
            // agar proses login dengan password salah tidak trigger dialog
            val isAuthEndpoint = request.url.toString().contains("/auth/v1/")
            if (response.code == 401 && !isAuthEndpoint) {
                _sessionExpired.value = true
            }
            response
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val gsonNoNulls = GsonBuilder().create()

    val instance: ApiService
        get() = buildRetrofit(
            baseUrl = BuildConfig.SUPABASE_URL + "/rest/v1/",
            token = userToken
        )

    val authInstance: ApiService by lazy {
        buildRetrofit(
            baseUrl = BuildConfig.SUPABASE_URL + "/auth/v1/",
            token = BuildConfig.SUPABASE_KEY
        )
    }

    private fun buildRetrofit(baseUrl: String, token: String): ApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(buildOkHttpClient(token))
            .addConverterFactory(GsonConverterFactory.create(gsonNoNulls))
            .build()
            .create(ApiService::class.java)
    }
}