package com.example.proyectointegrado.ui.pantallas.artistas

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import com.example.proyectointegrado.ui.pantallas.chats.MisChatsEstado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArtistasViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val chatrepository: ChatRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(ArtistasEstado())
    val estado: StateFlow<ArtistasEstado> = _estado.asStateFlow()



    init {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true)
            val respuesta = usuarioRepository.getListaArtistas(userPreferences.getUserId().toString())
            if (respuesta is Respuesta.Exito) {
                _estado.value = _estado.value.copy(artistas = respuesta.dato ?: emptyList(), cargando = false)
            } else {
                Log.e("ArtistasViewModel", "Error al obtener artistas")
                _estado.value.copy(cargando = false)
            }
        }
    }
    fun actualizarBusqueda(nuevoTexto: String) {
        _estado.value = _estado.value.copy(estadoBusqueda = nuevoTexto)
    }

    fun actualizarTipoBusqueda(nuevoTipo: String) {
        _estado.value = _estado.value.copy(tipoBusqueda = nuevoTipo)
    }
    fun ejecutarBusqueda() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true)

            val excluirId = userPreferences.getUserId().toString()
            val respuesta = when (_estado.value.tipoBusqueda) {
                "Nombre" -> usuarioRepository.getArtistasPorNombre(_estado.value.estadoBusqueda, excluirId)
                "Tags" -> usuarioRepository.getArtistasPorTags(_estado.value.estadoBusqueda, excluirId)
                "Presupuesto" -> {
                    val presupuesto = _estado.value.estadoBusqueda.toFloatOrNull()
                    if (presupuesto != null) {
                        usuarioRepository.getArtistasPorPresupuesto(presupuesto, excluirId)
                    } else {
                        Respuesta.Exito(emptyList()) // Si el input no es válido, devolver vacío
                    }
                }
                else -> Respuesta.Exito(emptyList())
            }

            if (respuesta is Respuesta.Exito) {
                _estado.value = _estado.value.copy(artistas = respuesta.dato ?: emptyList(), cargando = false)
            } else {
                _estado.value = _estado.value.copy(cargando = false)
            }
        }
    }

    fun crearChatConArtista(artistaId: String, onNavigateToChat: (String) -> Unit) {
        viewModelScope.launch {
            val userId = userPreferences.getUserId() ?: return@launch // ✅ Obtiene el User ID actual

            val respuesta = chatrepository.createChatIfNotExists(userId, artistaId)
            if (respuesta is Respuesta.Exito && respuesta.dato != null) {
                onNavigateToChat(respuesta.dato) // 🔥 Navegar al chat con el ID obtenido
            } else {
                Log.e("ArtistasViewModel", "Error al crear o encontrar el chat")
            }
        }

    }
}