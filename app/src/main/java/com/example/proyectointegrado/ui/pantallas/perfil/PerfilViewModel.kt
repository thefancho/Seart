package com.example.proyectointegrado.ui.pantallas.perfil

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.R
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.repository.UsuarioRepository
import com.example.proyectointegrado.ui.pantallas.login.LoginEstado
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val userPreferences: UserPreferences,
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
        _estado.value = estado.value.copy(editando = true)
    }

    fun onUserChange(nuevoNombre: String) {
        _estado.value = estado.value.copy(
            usuario = estado.value.usuario?.copy(nombreUsuario = nuevoNombre)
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
                        datosExtras = usuario.datosExtras?.toMutableMap()?.apply {
                            this["fotoPerfil"] = urlImagen // Guarda la URL real en Firebase
                        } ?: mutableMapOf("fotoPerfil" to urlImagen),
                        // 🔹 Limpia la imagen temporal porque ya tiene la URL correcta
                    ),
                    imagenTemporal = null
                )
                btnGuardarOnClick()
                _estado.value = estado.value.copy(cargando = false)

            } catch (e: Exception) {
                Log.e("PerfilViewModel", "Error al subir imagen", e)
            }
        }

    }

    fun btnGuardarOnClick() {
        viewModelScope.launch {
            _estado.value = estado.value.copy(cargando = true)
            val usuario = estado.value.usuario ?: return@launch

            val ocupado = usuarioOcupado(usuario.nombreUsuario)
            if (ocupado) {
                _estado.value = estado.value.copy(errorMessage = R.string.error_usuario_ocupado, cargando = false)
                return@launch
            }

            val datosExtrasActualizados = usuario.datosExtras?.toMutableMap()?.apply {
                this["fotoPerfil"] = usuario.datosExtras?.get("fotoPerfil") ?: "https://firebasestorage.googleapis.com/v0/b/proyecto-integrado-seart.firebasestorage.app/o/imagenes_perfil%2Favatar-predeterminado.jpg?alt=media&token=e1499eef-a5a6-4709-9dea-21f42d1bfc2b"
            } ?: mutableMapOf("fotoPerfil" to "https://firebasestorage.googleapis.com/v0/b/proyecto-integrado-seart.firebasestorage.app/o/imagenes_perfil%2Favatar-predeterminado.jpg?alt=media&token=e1499eef-a5a6-4709-9dea-21f42d1bfc2b")


            val nuevosDatos = mapOf(
                "nombreUsuario" to usuario.nombreUsuario,
                "datosExtras" to datosExtrasActualizados.mapValues { it.value as Any }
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


}
