package com.example.proyectointegrado.repository

import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Mensaje
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Usuario
import kotlinx.coroutines.tasks.await

interface ChatRepository {

    suspend fun createChatIfNotExists(userId1: String, userId2: String): Respuesta<String>

    suspend fun getUserChats(userId: String): Respuesta<List<Chat>>

    suspend fun obtenerChat(chatId: String): Respuesta<Chat>

    suspend fun enviarMensaje(chatId: String, mensaje: Mensaje): Respuesta<Unit>

    suspend fun obtenerMensajes(chatId: String): Respuesta<List<Mensaje>>
}