package com.example.proyectointegrado.ui.pantallas.chats

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Mensaje
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val usuarioRepository : UsuarioRepository,
    private val chatRepository: ChatRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(ChatEstado())
    val estado: StateFlow<ChatEstado> = _estado.asStateFlow()


    fun cargarMensajes(chatId: String) {
        viewModelScope.launch {
            when (val resultado = chatRepository.obtenerMensajes(chatId)) {
                is Respuesta.Exito -> {
                    _estado.update { it.copy(mensajes = resultado.dato ?: emptyList()) }
                }
                is Respuesta.Fracaso -> {
                    Log.e("ChatViewModel", "Error al cargar mensajes: ${resultado.e.message}")
                }
                Respuesta.Cargando -> {}
            }
        }
    }

    fun actualizarMensajeTexto(nuevoTexto: String) {
        _estado.update { it.copy(mensajeTexto = nuevoTexto) }
    }

    fun enviarMensaje(chatId: String) {
        viewModelScope.launch {
            val userIdActual = obtenerUserIdActual()
            val nuevoMensaje = Mensaje(
                texto = _estado.value.mensajeTexto,
                timestamp = System.currentTimeMillis(),
                emisorId = userIdActual
            )

            when (chatRepository.enviarMensaje(chatId, nuevoMensaje)) {
                is Respuesta.Exito -> {
                    _estado.update { it.copy(mensajes = it.mensajes + nuevoMensaje, mensajeTexto = "") }
                }
                is Respuesta.Fracaso -> {
                    Log.e("ChatViewModel", "Error al enviar mensaje")
                }
                Respuesta.Cargando -> {}
            }
        }
    }

    fun obtenerUserIdActual(): String {
        return userPreferences.getUserId() ?: "UsuarioDesconocido"
    }
    //obtiene el nombre del otro para mostrarlo
    fun obtenerNombreOtroUsuario(chatId: String) {
        viewModelScope.launch {
            when (val resultadoChat = chatRepository.obtenerChat(chatId)) {
                is Respuesta.Exito -> {
                    val otroUsuarioId = resultadoChat.dato?.participantes?.find { it != obtenerUserIdActual() }

                    if (otroUsuarioId != null) {
                        when (val resultadoNombre = usuarioRepository.getUserNameById(otroUsuarioId)) {
                            is Respuesta.Exito -> {
                                _estado.update { it.copy(nombreOtroUsuario = resultadoNombre.dato ?: "Desconocido") }
                            }
                            is Respuesta.Fracaso -> {
                                Log.e("ChatViewModel", "Error al obtener el nombre: ${resultadoNombre.e.message}")
                            }

                            Respuesta.Cargando -> {}
                        }
                    }
                }
                is Respuesta.Fracaso -> {
                    Log.e("ChatViewModel", "Error al obtener el chat: ${resultadoChat.e.message}")
                }

                Respuesta.Cargando -> {}
                }
            }
        }
    }


