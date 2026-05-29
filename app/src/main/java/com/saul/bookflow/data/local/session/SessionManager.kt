package com.saul.bookflow.data.local.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("bookflow_session", Context.MODE_PRIVATE)

    fun saveUserSession(userId: Int, username: String, email: String) {
        prefs.edit()
            .putInt("user_id", userId)
            .putString("username", username)
            .putString("email", email)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun getUserId(): Int {
        return prefs.getInt("user_id", -1)
    }

    fun getUsername(): String {
        return prefs.getString("username", "") ?: ""
    }

    fun getEmail(): String {
        return prefs.getString("email", "") ?: ""
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}