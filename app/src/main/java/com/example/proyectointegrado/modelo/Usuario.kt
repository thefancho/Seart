package com.example.proyectointegrado.modelo

data class Usuario(
    val id: String = "",
    val correo: String = "",
    val nombre: String = "",
    val nombreUsuario: String = "",
    val contraseña: String = "",
    val esArtista: Boolean = false,
    val precioMin: Float? = null,
    val precioMax: Float? = null,
    val tags: List<String>? = null,
    val datosExtras: Map<String, Any>? = null // Datos opcionales que se pueden actualizar después
)