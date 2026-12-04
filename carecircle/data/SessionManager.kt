package com.example.carecircle.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("carecircle_session", Context.MODE_PRIVATE)

    fun saveLogin(name: String) {
        prefs.edit().putString("user_name", name).apply()
    }

    fun userName(): String? = prefs.getString("user_name", null)

    fun isLoggedIn(): Boolean = userName() != null

    fun clear() {
        prefs.edit().clear().apply()
    }
}