package com.example.proyectointegrado.ui.pantallas.perfil

import androidx.annotation.StringRes
import com.example.proyectointegrado.modelo.Usuario

data class PerfilEstado(
    val cargando: Boolean = false,
    val usuario: Usuario? = null,
    val esDueño: Boolean = false,
    val editando: Boolean = false,
    @StringRes val errorMessage: Int? = null,

    )
