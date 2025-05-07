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
        nombre: String,
        email: String,
        password: String,
        checkPassword: String
    ) {
        val errorMessage = when {
            nombre.isBlank() || email.isBlank() || password.isBlank() || checkPassword.isBlank() -> {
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
            else -> null
        }

        _estado.value = estado.value.copy(errorMessage = errorMessage)

        if (estado.value.errorMessage == null) {
            _estado.value = estado.value.copy(cargandoRegistro = true)

            viewModelScope.launch {
                // Verifica si el usuario ya existe en Firestore
                when (val userExists = usuarioRepository.isUserExists(email)) {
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
                                            email = email,
                                            contraseña = password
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
    fun navegar(navegarMain: () -> Unit){
        navegarMain()
        _estado.value = estado.value.copy(errorMessage = null)
    }

    fun hideErrorDialog() {
        _estado.value = estado.value.copy(
            errorMessage = null
        )
    }
}