package com.example.proyectointegrado.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

//uso del UserPreferences para guardar el id del usuario

class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {

    private val sharedPref = context.getSharedPreferences("UserPref", Context.MODE_PRIVATE)

    //guarda el id en el logueo y registro
    fun saveUserId(userId: String) {
        sharedPref.edit().putString("USER_ID", userId).apply()
    }
    //lo obtiene para usarlo
    fun getUserId(): String? {
        return sharedPref.getString("USER_ID", null)
    }
    //lo borra para el deslogueo
    fun deleteUserId() {
        sharedPref.edit().remove("USER_ID").apply()
    }
}