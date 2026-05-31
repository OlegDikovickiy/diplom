package ru.netology.nework.data.auth

import android.content.Context

class AuthTokenStorage(
    context: Context,
) {

    private val preferences = context.getSharedPreferences(
        AUTH_PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun getToken(): String? {
        return preferences.getString(KEY_TOKEN, null)
    }

    fun saveToken(token: String) {
        preferences.edit()
            .putString(KEY_TOKEN, token)
            .apply()
    }

    fun getUserId(): Long {
        return preferences.getLong(KEY_USER_ID, 0L)
    }

    fun saveUserId(userId: Long) {
        preferences.edit()
            .putLong(KEY_USER_ID, userId)
            .apply()
    }

    fun clearAuth() {
        preferences.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .apply()
    }

    private companion object {
        const val AUTH_PREFERENCES_NAME = "auth"
        const val KEY_TOKEN = "token"
        const val KEY_USER_ID = "userId"
    }
}