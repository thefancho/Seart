package com.example.proyectointegrado.ui.pantallas.artistas

import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Usuario

data class ArtistasEstado(
    val artistas: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val tipoBusqueda:String = "Usuario",
    val estadoBusqueda:String = "",
)
