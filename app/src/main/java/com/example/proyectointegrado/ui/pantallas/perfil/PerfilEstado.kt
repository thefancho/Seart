package com.example.proyectointegrado.ui.pantallas.perfil

import com.example.proyectointegrado.modelo.Usuario

data class PerfilEstado(
    val cargando: Boolean = false,
    val usuario: Usuario? = null,
    val esDueño: Boolean = false
)
