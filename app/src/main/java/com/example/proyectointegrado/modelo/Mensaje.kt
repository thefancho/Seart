package com.example.proyectointegrado.modelo

//modelo del mensaje

data class Mensaje(
    val emisorId: String = "",
    val texto: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
