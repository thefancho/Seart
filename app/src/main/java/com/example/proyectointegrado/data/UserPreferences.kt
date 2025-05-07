package com.example.proyectointegrado.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {

    private val sharedPref = context.getSharedPreferences("UserPref", Context.MODE_PRIVATE)

    fun saveUserId(userId: String) {
        sharedPref.edit().putString("USER_ID", userId).apply()
    }

    fun getUserId(): String? {
        return sharedPref.getString("USER_ID", null)
    }

    fun deleteUserId() {
        sharedPref.edit().remove("USER_ID").apply()
    }
}