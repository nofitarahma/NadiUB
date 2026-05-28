package com.nadiub.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.nadiub.app.data.remote.RetrofitClient

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("nadi_ub_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "access_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
    }

    fun saveSession(token: String, userId: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .apply()
        // Langsung update token di RetrofitClient
        RetrofitClient.userToken = token
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun isLoggedIn(): Boolean = getToken() != null

    fun clearSession() {
        prefs.edit().clear().apply()
        // Reset ke anon key saat logout
        RetrofitClient.userToken = com.nadiub.app.BuildConfig.SUPABASE_KEY
    }
}