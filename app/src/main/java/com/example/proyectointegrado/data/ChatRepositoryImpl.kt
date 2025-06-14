package com.example.proyectointegrado.data

import android.util.Log
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Mensaje
import com.example.proyectointegrado.repository.ChatRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

//implementacion de el repositorio de chats de firebase

class ChatRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
) : ChatRepository {

    //crea un chat si no exixte
    override suspend fun createChatIfNotExists(userId1: String, userId2: String): Respuesta<String> {
        return try {
            val chatRef = db.collection("chats")
            val existingChatQuery = chatRef
                .whereArrayContains("participantes", userId1)
                .get()
                .await()

            val existingChat = existingChatQuery.documents.find { doc ->
                val participants = doc.get("participantes") as List<String>
                userId2 in participants
            }

            if (existingChat != null) {
                Respuesta.Exito(existingChat.id)
            } else {
                val newChat = hashMapOf(
                    "participantes" to listOf(userId1, userId2),
                    "mensajes" to emptyList<Mensaje>(),
                    "ultimaMensaje" to "",
                    "timestamp" to System.currentTimeMillis()
                )

                val newChatRef = chatRef.add(newChat).await()
                Respuesta.Exito(newChatRef.id)
            }
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene una lista de todos los chats de un usuario
    override suspend fun getUserChats(userId: String): Respuesta<List<Chat>> {
        return try {
            val querySnapshot = db.collection("chats")
                .whereArrayContains("participantes", userId)
                .get()
                .await()

            Log.d("Firestore", "Número de chats encontrados: ${querySnapshot.documents.size}")

            val chats = querySnapshot.documents.map { doc ->
                Chat(
                    id = doc.id,
                    participantes = doc.get("participantes") as List<String>,
                    ultimoMensaje = doc.getString("ultimaMensaje") ?: "",
                    timestamp = doc.getLong("timestamp") ?: 0
                )
            }
            Respuesta.Exito(chats)
        } catch (e: Exception) {
            Log.e("Firestore", "Error al obtener chats: ${e.message}")
            Respuesta.Fracaso(e)
        }
    }
    //obtiene un chat en concreto por id
    override suspend fun obtenerChat(chatId: String): Respuesta<Chat> {
        return try {
            val chatDoc = db.collection("chats").document(chatId).get().await()
            val participantes = chatDoc.get("participantes") as? List<String> ?: emptyList()

            val chat = Chat(
                id = chatId,
                participantes = participantes,
                ultimoMensaje = chatDoc.getString("ultimaMensaje") ?: "",
                timestamp = chatDoc.getLong("timestamp") ?: 0
            )

            Respuesta.Exito(chat)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //crea un mensaje en un chat
    override suspend fun enviarMensaje(chatId: String, mensaje: Mensaje): Respuesta<Unit> {
        return try {
            val chatRef = db.collection("chats").document(chatId)
            chatRef.update("mensajes", FieldValue.arrayUnion(mensaje)).await()
            chatRef.update("ultimaMensaje", mensaje.texto)
            chatRef.update("timestamp", mensaje.timestamp)

            Respuesta.Exito(Unit)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene la lista de mensajes de un chat
    override suspend fun obtenerMensajes(chatId: String): Respuesta<List<Mensaje>> {
        return try {
            val chatDoc = db.collection("chats").document(chatId).get().await()
            val mensajes = chatDoc.get("mensajes") as? List<HashMap<String, Any>> ?: emptyList()

            val listaMensajes = mensajes.map { mensajeMap ->
                Mensaje(
                    texto = mensajeMap["texto"] as String,
                    timestamp = mensajeMap["timestamp"] as Long,
                    emisorId = mensajeMap["emisorId"] as String
                )
            }

            Respuesta.Exito(listaMensajes)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
}

