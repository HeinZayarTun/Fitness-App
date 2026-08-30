package com.example.fitnessapp
import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

    companion object {
        const val USER_TOKEN = "user_token"
        const val USER_ID = "user_id"
        const val USER_NAME = "user_name"
        const val USER_EMAIL = "user_email"
        const val USER_HEIGHT = "user_height"
        const val USER_WEIGHT = "user_weight"
        const val IS_LOGGED_IN = "is_logged_in"
    }

    fun saveAuthToken(token: String) = prefs.edit().putString(USER_TOKEN, token).apply()
    fun saveUserEmail(email: String) = prefs.edit().putString(USER_EMAIL, email).apply()
    fun saveUserHeight(height: Float) = prefs.edit().putFloat(USER_HEIGHT, height).apply()
    fun saveUserWeight(weight: Float) = prefs.edit().putFloat(USER_WEIGHT, weight).apply()

    fun saveUserData(user: User) {
        prefs.edit().apply {
            putInt(USER_ID, user.id) // Make sure ID is saved
            putString(USER_NAME, user.username)
            putString(USER_EMAIL, user.email)
            putFloat(USER_HEIGHT, user.height)
            putFloat(USER_WEIGHT, user.weight)
            putBoolean(IS_LOGGED_IN, true)
            apply()
        }
    }


    // Get methods
    fun getAuthToken(): String? = prefs.getString(USER_TOKEN, null)
    fun getUserEmail(): String? = prefs.getString(USER_EMAIL, null)
    fun getUserId(): Int = prefs.getInt(USER_ID, -1)
    fun isLoggedIn(): Boolean = prefs.getBoolean(IS_LOGGED_IN, false)
    fun getHeight(): Float = prefs.getFloat(USER_HEIGHT, 0f)
    fun getWeight(): Float = prefs.getFloat(USER_WEIGHT, 0f)

    // Clear session
    fun clearSession() = prefs.edit().clear().apply()
    fun logout() = prefs.edit().clear().apply()

}