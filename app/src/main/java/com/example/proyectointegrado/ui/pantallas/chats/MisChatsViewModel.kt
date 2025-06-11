package com.example.proyectointegrado.ui.pantallas.chats

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import com.example.proyectointegrado.ui.pantallas.login.LoginEstado
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisChatsViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val chatRepository: ChatRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(MisChatsEstado())
    val estado: StateFlow<MisChatsEstado> = _estado.asStateFlow()

    init {
        cargarChats()
    }

    private fun cargarChats() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true)

            val userId = userPreferences.getUserId() ?: return@launch
            val respuesta = chatRepository.getUserChats(userId)
            val userName = obtenerUserName()

            if (respuesta is Respuesta.Exito) {
                val chatsActualizados = respuesta.dato?.map { chat ->
                    val nombresParticipantes = chat.participantes.mapNotNull { id ->
                        val nombreRespuesta = usuarioRepository.getUserNameById(id)
                        if (nombreRespuesta is Respuesta.Exito) nombreRespuesta.dato else null
                    }.filter { it != userName } // ✅ Filtra el nombre del usuario logueado

                    chat.copy(participantes = nombresParticipantes)
                } ?: emptyList()

                _estado.value = _estado.value.copy(misChats = chatsActualizados, cargando = false)
            } else {
                _estado.value = _estado.value.copy(cargando = false)
            }
        }
    }
    private suspend fun obtenerUserName(): String {
        val userId = userPreferences.getUserId() ?: return "Usuario desconocido"
        val respuesta = usuarioRepository.getUserNameById(userId)

        return if (respuesta is Respuesta.Exito) respuesta.dato ?: "Usuario desconocido" else "Usuario desconocido"
    }
}





