package com.example.proyectointegrado.ui.pantallas.chats

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Respuesta

data class MisChatsEstado (
    val misChats: List<Chat> = emptyList(),
    val cargando: Boolean = false
)