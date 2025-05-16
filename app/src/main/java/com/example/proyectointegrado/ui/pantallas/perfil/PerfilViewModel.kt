package com.example.proyectointegrado.ui.pantallas.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Respuesta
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
class PerfilViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilEstado())
    val estado: StateFlow<PerfilEstado> = _estado.asStateFlow()

    fun cargarPerfil(idPerfil: String) {
        viewModelScope.launch {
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
}
