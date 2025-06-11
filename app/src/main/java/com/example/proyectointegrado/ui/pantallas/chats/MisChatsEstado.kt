package com.example.proyectointegrado.ui.pantallas.chats


import com.example.proyectointegrado.modelo.Chat


data class MisChatsEstado (
    val misChats: List<Chat> = emptyList(),
    val cargando: Boolean = false
)