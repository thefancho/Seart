package com.example.proyectointegrado.ui.pantallas.registro

import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.R
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Respuesta
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@HiltViewModel
class RegistroViewModel@Inject constructor(
    private val auth: FirebaseAuth,
    private val usuarioRepository: UsuarioRepository,
    private val userPreferences: UserPreferences
) : ViewModel(){

    private val _estado = MutableStateFlow(RegistroEstado())
    val estado: StateFlow<RegistroEstado> =_estado.asStateFlow()

    fun btnRegistrarOnClick(
        usuario: String,
        nombre: String,
        email: String,
        password: String,
        checkPassword: String,
        precioMin: String?,
        precioMax: String?,
        tags: List<String>?
    ) {
        val esArtista = _estado.value.esArtista // Tomamos el valor directamente del estado
        _estado.value = estado.value.copy(intentoRegistro = estado.value.intentoRegistro+1)

        val errorMessage = when {
            usuario.isBlank() || nombre.isBlank() || email.isBlank() || password.isBlank() || checkPassword.isBlank() -> {
                R.string.error_vacio
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                R.string.error_email_invalido
            }
            password != checkPassword -> {
                R.string.error_password_no_coincide
            }
            password.length <= 6 -> {
                R.string.error_password_invalida
            }
            esArtista -> {
                when {
                    precioMin?.isBlank() == true || precioMax?.isBlank() == true -> R.string.error_precio_vacio
                    precioMin?.toFloatOrNull() == null || precioMax?.toFloatOrNull() == null -> R.string.error_precio_no_numerico
                    precioMin.toFloat() >= precioMax.toFloat() -> R.string.error_precio_invalido
                    tags.isNullOrEmpty() || tags.size < 3 -> R.string.error_tags_insuficientes
                    else -> null
                }
            }
            else -> null
        }

        _estado.value = estado.value.copy(errorMessage = errorMessage)

        if (_estado.value.errorMessage == null) {
            _estado.value = estado.value.copy(cargandoRegistro = true)

            viewModelScope.launch {
                val ocupado = usuarioOcupado(usuario)

                if (ocupado) {
                    _estado.value = estado.value.copy(errorMessage = R.string.error_usuario_ocupado)
                } else {
                    // Proceder con el registro si el usuario no está ocupado
                    when (val userExists = usuarioRepository.isUserExistsEmail(email)) {
                        is Respuesta.Exito -> {
                            if (userExists.dato == true) {
                                _estado.value = estado.value.copy(errorMessage = R.string.error_usuario_ya_existe)
                            } else {
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val userId = task.result.user?.uid ?: return@addOnCompleteListener

                                            val nuevoUsuario = Usuario(
                                                id = userId,
                                                nombre = nombre,
                                                nombreUsuario= usuario,
                                                email = email,
                                                contraseña = password,
                                                esArtista = esArtista,
                                                precioMin = if (esArtista && !precioMin.isNullOrBlank()) precioMin.toFloat() else null,
                                                precioMax = if (esArtista && !precioMax.isNullOrBlank()) precioMax.toFloat() else null,
                                                tags = if (esArtista && !tags.isNullOrEmpty()) tags else null,
                                                datosExtras = mapOf("fotoPerfil" to "https://firebasestorage.googleapis.com/v0/b/proyecto-integrado-seart.firebasestorage.app/o/imagenes_perfil%2Favatar-predeterminado.jpg?alt=media&token=e1499eef-a5a6-4709-9dea-21f42d1bfc2b")
                                            )

                                            viewModelScope.launch {
                                                val resultado = usuarioRepository.saveUserToFirestore(nuevoUsuario)
                                                when (resultado) {
                                                    is Respuesta.Exito -> {
                                                        userPreferences.saveUserId(userId)
                                                        Log.i("Nacho", "Usuario guardado correctamente")
                                                        _estado.value = estado.value.copy(errorMessage = R.string.error_correcto)
                                                    }
                                                    is Respuesta.Fracaso -> {
                                                        Log.i("Nacho", "Error al guardar usuario: ${resultado.e}")
                                                        _estado.value = estado.value.copy(errorMessage = R.string.error_guardar_usuario)
                                                    }
                                                    Respuesta.Cargando -> { /* todo */ }
                                                }
                                            }
                                        } else {
                                            _estado.value = estado.value.copy(errorMessage = R.string.error_Registro)
                                            Log.i("Nacho", "Error al registrarse")
                                        }
                                        _estado.value = estado.value.copy(cargandoRegistro = false)
                                    }
                            }
                        }
                        is Respuesta.Fracaso -> {
                            _estado.value = estado.value.copy(errorMessage = R.string.error_verificar_usuario)
                        }
                        Respuesta.Cargando -> TODO()
                    }
                }
            }
        }
    }

    private suspend fun usuarioOcupado(user: String): Boolean {
        return when (val respuesta = usuarioRepository.isUserExistsUser(user)) {
            is Respuesta.Exito -> respuesta.dato ?: true
            is Respuesta.Fracaso -> true
            Respuesta.Cargando -> true
        }
    }

    fun SwArtistaOnClick(){
        _estado.value = _estado.value.copy(esArtista = !_estado.value.esArtista)
    }
    fun navegarMain(navegarMain: () -> Unit){
        navegarMain()
        _estado.value = estado.value.copy(errorMessage = null, intentoRegistro = 0)
    }
    fun navegarPerfil(navegarPerfil: (String) -> Unit){
        val userId=userPreferences.getUserId()
        navegarPerfil(userId?:"")
        _estado.value = estado.value.copy(errorMessage = null, intentoRegistro = 0)
    }
}