package com.example.proyectointegrado.ui.pantallas.registro

import androidx.annotation.StringRes

data class RegistroEstado (
    val cargandoRegistro: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    val esArtista: Boolean = false,
    val intentoRegistro: Int = 0
)