package com.example.proyectointegrado.modelo

import com.example.proyectointegrado.R

// modelo de usuario

data class Usuario(
    val id: String = "",
    val email: String = "",
    val nombre: String = "",
    val nombreUsuario: String = "",
    val contraseña: String = "",
    val esArtista: Boolean = false,
    val precioMin: Float? = null,
    val precioMax: Float? = null,
    val tags: List<String>? = null,
    val datosExtras: Map<String, Any> = mapOf("fotoPerfil" to "https://firebasestorage.googleapis.com/v0/b/proyecto-integrado-seart.firebasestorage.app/o/imagenes_perfil%2Favatar-predeterminado.jpg?alt=media&token=e1499eef-a5a6-4709-9dea-21f42d1bfc2b")
)