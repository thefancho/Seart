package com.example.proyectointegrado.modelo

data class Mensaje(
    val emisorId: String = "",
    val texto: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
