package com.sstechsystem.baseproject.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import javax.inject.Inject

class SessionManager @Inject constructor(context: Context) {

    private val preferences: SharedPreferences = context.getSharedPreferences("AppSession", Context.MODE_PRIVATE)

    fun clearSession() {
        preferences.edit().clear().apply()
    }

    fun setIsLogin(value: Boolean) {
        preferences.edit().putBoolean(Constants.KEY_IS_LOGIN, value).apply()
    }

    fun getIsLogin(): Boolean {
        return preferences.getBoolean(Constants.KEY_IS_LOGIN, false)
    }
}
