package com.example.proyectointegrado.ui.pantallas.perfil

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.R
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.EstadoSolicitud
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Solicitud
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.SolicitudRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val solicitudRepository: SolicitudRepository,
    private val userPreferences: UserPreferences,
    private val chatrepository: ChatRepository,
    private val storage: FirebaseStorage
) : ViewModel() {


    private val _estado = MutableStateFlow(PerfilEstado())
    val estado: StateFlow<PerfilEstado> = _estado.asStateFlow()

    fun cargarPerfil(idPerfil: String) {
        viewModelScope.launch {
            _estado.value = estado.value.copy(cargando = true)
            val idUsuarioActual = userPreferences.getUserId()

            when (val respuesta = usuarioRepository.getUserById(idPerfil)) {
                is Respuesta.Exito -> {
                    _estado.value = PerfilEstado(
                        usuario = respuesta.dato,
                        esDueño = idUsuarioActual == idPerfil,
                        cargando =false
                    )
                }
                is Respuesta.Fracaso -> {
                    _estado.value = PerfilEstado(
                        usuario = null,
                        esDueño = false,
                        cargando =false)
                }

                Respuesta.Cargando -> {
                    _estado.value = PerfilEstado(cargando = true)
                }
            }
        }
    }

    fun editarPerfil(){
        _estado.value = estado.value.copy(editando = !estado.value.editando)
    }

    fun onUserChange(nuevoNombre: String) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(nombreUsuario = nuevoNombre)
        )
    }

    fun onBioChange(nuevaBio: String) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(
                datosExtras = estado.value.usuario?.datosExtras?.toMutableMap()?.apply {
                    this["bio"] = nuevaBio
                } ?: mutableMapOf("bio" to nuevaBio)
            )
        )
    }

    fun onLinkChange(nuevoLink: String) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(
                datosExtras = estado.value.usuario?.datosExtras?.toMutableMap()?.apply {
                    this["link"] = nuevoLink
                } ?: mutableMapOf("link" to nuevoLink)
            )
        )
    }

    fun onAddTag(nuevoTag: String) {
        val usuarioActual = _estado.value.usuario ?: return
        val nuevaLista = usuarioActual.tags.orEmpty().toMutableList().apply { add(nuevoTag) }
        _estado.value = _estado.value.copy(
            usuario = usuarioActual.copy(tags = nuevaLista)
        )
    }

    fun onRemoveTag(tag: String) {
        val usuarioActual = _estado.value.usuario ?: return
        val nuevaLista = usuarioActual.tags.orEmpty().filterNot { it == tag }
        _estado.value = _estado.value.copy(
            usuario = usuarioActual.copy(tags = nuevaLista)
        )
    }

    fun onImageChange(nuevaImagenUri: Uri) {
        viewModelScope.launch {
            val usuario = estado.value.usuario ?: return@launch
            val storageRef = storage.reference.child("imagenes_perfil/${usuario.id}.jpg")

            // 🔹 SOLO ACTUALIZA LA VISTA PREVIA
            _estado.value = estado.value.copy(imagenTemporal = nuevaImagenUri)

            try {
                _estado.value = estado.value.copy(cargando = true)
                storageRef.putFile(nuevaImagenUri).await()
                val urlImagen = storageRef.downloadUrl.await().toString()

                // 🔹 GUARDAR SOLO LA URL FINAL EN `datosExtras`
                _estado.value = estado.value.copy(
                    usuario = usuario.copy(
                        datosExtras = usuario.datosExtras.toMutableMap().apply {
                            this["fotoPerfil"] = urlImagen // Guarda la URL real en Firebase
                        },
                    ),
                    imagenTemporal = null
                )
                _estado.value = estado.value.copy(cargando = false)

            } catch (e: Exception) {
                Log.e("PerfilViewModel", "Error al subir imagen", e)
            }
        }

    }

    fun onPrecioMinChange(precioMin: Float) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(precioMin = precioMin)
        )
    }
    fun onPrecioMaxChange(precioMax: Float) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(precioMax = precioMax)
        )
    }

    fun subirImagenYActualizarLista(imagenUri: Uri) {
        viewModelScope.launch {
            val usuario = estado.value.usuario ?: return@launch
            val storageRef = storage.reference.child("imagenes_galeria/${usuario.id}/${UUID.randomUUID()}.jpg")

            try {
                _estado.value = estado.value.copy(cargando = true)
                storageRef.putFile(imagenUri).await()
                val urlImagen = storageRef.downloadUrl.await().toString()

                // 🔹 ACTUALIZAR LA LISTA DE IMÁGENES EN `datosExtras`
                val nuevasImagenes = usuario.datosExtras["imagenes"] as? List<String> ?: emptyList()
                val listaActualizada = nuevasImagenes.toMutableList().apply { add(urlImagen) }

                _estado.value = estado.value.copy(
                    usuario = usuario.copy(
                        datosExtras = usuario.datosExtras?.toMutableMap()?.apply {
                            this["imagenes"] = listaActualizada
                        } ?: mutableMapOf("imagenes" to listaActualizada)
                    )
                )

                guardarDatosUsuario() // 🔥 Guardar cambios en Firestore
                _estado.value = estado.value.copy(cargando = false)

            } catch (e: Exception) {
                Log.e("PerfilViewModel", "Error al subir imagen", e)
            }
        }
    }

    fun guardarDatosUsuario() {
        viewModelScope.launch {
            _estado.value = estado.value.copy(cargando = true)
            val usuario = estado.value.usuario ?: return@launch

            // Verifica si el nombre de usuario está ocupado
            val ocupado = usuarioOcupado(usuario.nombreUsuario)
            if (ocupado) {
                _estado.value = estado.value.copy(errorMessage = R.string.error_usuario_ocupado, cargando = false)
                return@launch
            }

            val datosExtrasActualizados = usuario.datosExtras.toMutableMap().apply {
                this["fotoPerfil"] = this["fotoPerfil"] ?: "URL por defecto"
                this["bio"] = this["bio"] ?: "Biografía vacía"
                this["link"] = this["link"] ?: "No hay link"
                val imagenesGuardadas = this["imagenes"] as? List<*> ?: emptyList<Any>()
                this["imagenes"] = imagenesGuardadas.filterIsInstance<String>()
            }

            val nuevosDatos = mapOf(
                "nombreUsuario" to usuario.nombreUsuario,
                "precioMin" to usuario.precioMin,
                "precioMax" to usuario.precioMax,
                "tags" to usuario.tags,
                "datosExtras" to datosExtrasActualizados.mapValues { it.value  }
            )

            when (usuarioRepository.updateUserInFirestore(usuario.id, nuevosDatos)) {
                is Respuesta.Exito -> {
                    _estado.value = estado.value.copy(
                        errorMessage = R.string.error_correcto,
                        cargando = false,
                        editando = false
                    )
                }
                is Respuesta.Fracaso -> {
                    _estado.value = estado.value.copy(errorMessage = R.string.error_guardar_usuario, cargando = false)
                }
                Respuesta.Cargando -> {
                    _estado.value = estado.value.copy(cargando = true)
                }
            }
        }
    }

    private suspend fun usuarioOcupado(user: String): Boolean {
        val usuarioIdActual = userPreferences.getUserId() ?: return true

        val usuarioActualRespuesta = usuarioRepository.getUserUserById(usuarioIdActual)
        val usuarioActual = when (usuarioActualRespuesta) {
            is Respuesta.Exito -> usuarioActualRespuesta.dato
            is Respuesta.Fracaso -> return true // Si falla, asumir que está ocupado
            Respuesta.Cargando -> return true // Si está cargando, asumir que está ocupado
        }

        if (usuarioActual == user) {
            return false
        }

        return when (val respuesta = usuarioRepository.isUserExistsUser(user)) {
            is Respuesta.Exito -> respuesta.dato ?: false
            is Respuesta.Fracaso -> true
            Respuesta.Cargando -> true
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

    fun eliminarImagen(imagenUrl: String) {
        val usuarioActual = _estado.value.usuario ?: return
        val listaImagenes = usuarioActual.datosExtras["imagenes"] as? List<String> ?: emptyList()
        val nuevaLista = listaImagenes.filterNot { it == imagenUrl }

        val nuevosDatosExtras = usuarioActual.datosExtras.toMutableMap().apply {
            this["imagenes"] = nuevaLista
        }

        _estado.value = _estado.value.copy(
            usuario = usuarioActual.copy(datosExtras = nuevosDatosExtras),
            imagenSeleccionada = null // 🏆 Cerrar el diálogo
        )

        eliminarImagenDeFirebase(imagenUrl)
        guardarDatosUsuario()
    }


    private fun eliminarImagenDeFirebase(imagenUrl: String) {
        viewModelScope.launch {
            try {
                val referencia = storage.getReferenceFromUrl(imagenUrl)
                referencia.delete().await()
                Log.d("PerfilViewModel", "Imagen eliminada correctamente")
            } catch (e: Exception) {
                Log.e("PerfilViewModel", "Error al eliminar la imagen de Firebase", e)
            }
        }
    }

    fun seleccionarImagen(imagenUrl: String) {
        _estado.value = estado.value.copy(imagenSeleccionada = imagenUrl)
    }

    fun cerrarDialogoImagen() {
        _estado.value = estado.value.copy(imagenSeleccionada = null)
    }

    fun abrirFormularioSolicitud(artistaId: String) {
        _estado.value = _estado.value.copy(
            mostrarFormularioSolicitud = true,
            artistaSeleccionadoId = artistaId
        )
    }
    fun cerrarFormulario() {
        _estado.value = _estado.value.copy(mostrarFormularioSolicitud = false)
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
                    }
                    is Respuesta.Fracaso -> {
                        Log.e("SolicitudesViewModel", "Error al enviar solicitud: ${respuesta.e.message}")
                    }
                    Respuesta.Cargando -> {}
                }
            }
        }
    }


}
