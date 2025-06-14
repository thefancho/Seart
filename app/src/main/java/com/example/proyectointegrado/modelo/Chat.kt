package com.example.proyectointegrado.modelo

//modelo del chat
data class Chat(
    val id: String = "",
    val participantes: List<String> = listOf(),
    val ultimoMensaje: String = "",
    val timestamp: Long = System.currentTimeMillis()
)