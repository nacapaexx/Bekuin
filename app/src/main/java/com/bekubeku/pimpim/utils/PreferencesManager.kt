package com.bekubeku.pimpim.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("bekubeku_prefs", Context.MODE_PRIVATE)

    private fun saveUserId(userId: Int) {
        prefs.edit().putInt("user_id", userId).apply()
    }

    fun getUserId(): Int = prefs.getInt("user_id", -1)

    private fun saveUserRole(role: String) {
        prefs.edit().putString("user_role", role).apply()
    }

    fun getUserRole(): String = prefs.getString("user_role", "") ?: ""

    private fun saveUserName(name: String) {
        prefs.edit().putString("user_name", name).apply()
    }

    fun getUserName(): String = prefs.getString("user_name", "") ?: ""

    fun saveUserSession(userId: Int, userName: String, userRole: String) {
        saveUserId(userId)
        saveUserName(userName)
        saveUserRole(userRole)
    }

    fun isFirstLaunch(): Boolean = prefs.getBoolean("first_launch", true)

    fun setFirstLaunchDone() {
        prefs.edit().putBoolean("first_launch", false).apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}