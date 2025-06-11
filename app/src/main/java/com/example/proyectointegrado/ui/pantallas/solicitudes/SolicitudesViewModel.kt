package com.example.proyectointegrado.ui.pantallas.solicitudes

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.EstadoSolicitud
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Solicitud
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.SolicitudRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SolicitudesViewModel @Inject constructor(
    private val solicitudRepository: SolicitudRepository,
    private val usuarioRepository: UsuarioRepository,
    private val chatrepository: ChatRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(SolicitudEstado())
    val estado: StateFlow<SolicitudEstado> = _estado.asStateFlow()

    fun cargarSolicitudesEnviadas() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true)
            val idUsuarioActual = userPreferences.getUserId()

            when (val respuesta = solicitudRepository.obtenerSolicitudesEnviadas(idUsuarioActual?:"")) {
                is Respuesta.Exito -> _estado.value = _estado.value.copy(
                    solicitudesEnviadas = respuesta.dato ?: emptyList(),
                    cargando = false
                )
                is Respuesta.Fracaso -> _estado.value = _estado.value.copy(
                    solicitudesEnviadas = emptyList(),
                    cargando = false
                )
                Respuesta.Cargando -> _estado.value = _estado.value.copy(cargando = true)
            }
        }
    }
    fun cargarSolicitudesRecibidas() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true)
            val idUsuarioActual = userPreferences.getUserId()

            when (val respuestaEsArtista = usuarioRepository.isUserArtist(idUsuarioActual?:"")) {
                is Respuesta.Exito -> {
                    _estado.value = _estado.value.copy(esArtista = respuestaEsArtista.dato ?: false)

                    if (respuestaEsArtista.dato == true) {
                        when (val respuesta = solicitudRepository.obtenerSolicitudesRecibidas(idUsuarioActual?:"")) {
                            is Respuesta.Exito -> _estado.value = _estado.value.copy(
                                solicitudesRecibidas = respuesta.dato ?: emptyList(),
                                cargando = false
                            )
                            is Respuesta.Fracaso -> _estado.value = _estado.value.copy(
                                solicitudesRecibidas = emptyList(),
                                cargando = false
                            )
                            Respuesta.Cargando -> _estado.value = _estado.value.copy(cargando = true)
                        }
                    }
                }
                is Respuesta.Fracaso -> Log.e("SolicitudesViewModel", "Error al verificar si es artista")
                Respuesta.Cargando -> TODO()
            }
        }
    }
    fun verificarSiEsArtista() {
        viewModelScope.launch {
            val idUsuarioActual = userPreferences.getUserId()

            when (val respuesta = usuarioRepository.isUserArtist(idUsuarioActual?:"")) {
                is Respuesta.Exito -> {
                    _estado.value = _estado.value.copy(esArtista = respuesta.dato?:false)
                }
                is Respuesta.Fracaso -> {
                    Log.e("SolicitudesViewModel", "Error al verificar usuario: ${respuesta.e.message}")
                }
                Respuesta.Cargando -> {}
            }
        }
    }
    fun actualizarEstadoSolicitud(solicitudId: String, nuevoEstado: EstadoSolicitud) {
        viewModelScope.launch {
            when (val respuesta = solicitudRepository.cambiarEstadoSolicitud(solicitudId, nuevoEstado)) {
                is Respuesta.Exito -> {
                    _estado.value = _estado.value.copy(
                        solicitudesRecibidas = estado.value.solicitudesRecibidas.map { solicitud ->
                            if (solicitud.id == solicitudId) solicitud.copy(estado = nuevoEstado) else solicitud
                        }
                    )
                }
                is Respuesta.Fracaso -> Log.e("SolicitudesViewModel", "Error al actualizar solicitud")
                Respuesta.Cargando -> {}
            }
        }
    }
    fun obtenerIdArtistaYEnviarSolicitud(nombreUsuario: String, descripcion: String, presupuesto: Float, onError: (String?) -> Unit) {
        viewModelScope.launch {
            if (nombreUsuario.isEmpty()) {
                onError("Debes ingresar un nombre de usuario válido.")
                return@launch
            }

            when (val respuesta = usuarioRepository.getUserIdByUserName(nombreUsuario)) {
                is Respuesta.Exito -> {
                    val artistaId = respuesta.dato

                    if (artistaId == null) {
                        onError("No se encontró el artista con ese nombre de usuario.")
                        return@launch
                    }

                    enviarNuevaSolicitud(artistaId, descripcion, presupuesto)
                    cerrarFormulario()
                    onError(null) // Limpia cualquier mensaje de error previo
                }
                is Respuesta.Fracaso -> {
                    onError("Error al buscar el artista. Intenta de nuevo.")
                }

                Respuesta.Cargando -> TODO()
            }
        }
    }
    private fun enviarNuevaSolicitud(artistaId: String, descripcion: String, presupuesto: Float) {
        viewModelScope.launch {
            val idUsuarioActual = userPreferences.getUserId()

            if (idUsuarioActual != null) {
                if (idUsuarioActual.isEmpty()) {
                    Log.e("SolicitudesViewModel", "Error: ID de usuario no encontrado")
                    return@launch
                }
                val nuevaSolicitud = Solicitud(
                    id = "",
                    artistaId = artistaId,
                    solicitanteId = idUsuarioActual,
                    descripcion = descripcion,
                    presupuesto = presupuesto,
                    estado = EstadoSolicitud.PENDIENTE,
                    fechaCreacion = System.currentTimeMillis()
                )
                when (val respuesta = solicitudRepository.enviarSolicitud(nuevaSolicitud)) {
                    is Respuesta.Exito -> {
                        cargarSolicitudesEnviadas() // Refresca la lista
                    }
                    is Respuesta.Fracaso -> {
                        Log.e("SolicitudesViewModel", "Error al enviar solicitud: ${respuesta.e.message}")
                    }
                    Respuesta.Cargando -> {}
                }
            }
        }
    }
    fun eliminarSolicitud(solicitudId: String) {
        viewModelScope.launch {
            when (val respuesta = solicitudRepository.eliminarSolicitud(solicitudId)) {
                is Respuesta.Exito -> cargarSolicitudesEnviadas()
                is Respuesta.Fracaso -> Log.e("SolicitudesViewModel", "Error al eliminar solicitud: ${respuesta.e.message}")
                Respuesta.Cargando -> TODO()
            }
        }
    }
    suspend fun obtenerNombreUsuario(artistaId: String): String? {
        return when (val respuesta = usuarioRepository.getUserUserById(artistaId)) {
            is Respuesta.Exito -> respuesta.dato
            is Respuesta.Fracaso -> null
            Respuesta.Cargando -> TODO()
        }
    }
    fun selecionar(i: Int) {
        _estado.value = _estado.value.copy(
            pestañaSeleccionada = i
        )
    }
    fun abrirFormulario() {
        _estado.value = _estado.value.copy(mostrarFormulario = true)
    }
    fun cerrarFormulario() {
        _estado.value = _estado.value.copy(mostrarFormulario = false)
    }
    fun crearChatConArtista(artistaId: String, onNavigateToChat: (String) -> Unit) {
        viewModelScope.launch {
            val userId = userPreferences.getUserId() ?: return@launch

            val respuesta = chatrepository.createChatIfNotExists(userId, artistaId)
            if (respuesta is Respuesta.Exito && respuesta.dato != null) {
                onNavigateToChat(respuesta.dato)
            } else {
                Log.e("ArtistasViewModel", "Error al crear o encontrar el chat")
            }
        }

    }
    fun crearChatConUsuario(userId: String, onNavigateToChat: (String) -> Unit) {
        viewModelScope.launch {
            val artistaId = userPreferences.getUserId() ?: return@launch

            val respuesta = chatrepository.createChatIfNotExists(userId, artistaId)
            if (respuesta is Respuesta.Exito && respuesta.dato != null) {
                onNavigateToChat(respuesta.dato)
            } else {
                Log.e("ArtistasViewModel", "Error al crear o encontrar el chat")
            }
        }

    }
}