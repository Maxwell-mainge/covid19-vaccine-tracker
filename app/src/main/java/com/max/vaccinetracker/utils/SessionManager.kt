package com.max.vaccinetracker.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("VaccineTrackerSession", Context.MODE_PRIVATE)

    fun saveUserSession(userId: String, name: String, role: String) {
        prefs.edit().apply {
            putString("user_id", userId)
            putString("user_name", name)
            putString("user_role", role)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun getUserId(): String? = prefs.getString("user_id", null)
    fun getUserName(): String? = prefs.getString("user_name", null)
    fun getUserRole(): String? = prefs.getString("user_role", "USER")
    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun logout() {
        prefs.edit().clear().apply()
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
    }
}