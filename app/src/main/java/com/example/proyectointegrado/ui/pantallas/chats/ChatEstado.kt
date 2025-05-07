package com.example.proyectointegrado.ui.pantallas.chats

import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Mensaje

data class ChatEstado(
    val mensajes: List<Mensaje> = emptyList(),
    val mensajeTexto: String ="",
    val nombreOtroUsuario: String = ""
)
