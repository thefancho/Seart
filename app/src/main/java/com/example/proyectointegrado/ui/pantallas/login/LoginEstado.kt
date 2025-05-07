package com.example.proyectointegrado.ui.pantallas.login

import androidx.annotation.StringRes

data class LoginEstado (
    val email: String = "",
    val password: String = "",
    val passwordVisible:Boolean=false,
    val loginPermitido: Boolean = false,
    val cargandoLogin: Boolean = false,
    val loginExitoso: Boolean = false,
    val intentosLogin: Int = 0,
    @StringRes
    val errorMessage: Int? = null
)