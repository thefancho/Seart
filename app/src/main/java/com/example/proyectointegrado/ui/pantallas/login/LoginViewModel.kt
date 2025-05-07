package com.example.proyectointegrado.ui.pantallas.login

import android.app.Application
import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrado.R
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.internal.Contexts.getApplication
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val usuarioRepository: UsuarioRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginEstado())
    val estado: StateFlow<LoginEstado> =_estado.asStateFlow()



    fun alModificarLogin(email: String, password: String) {
        _estado.value = estado.value.copy(email = email)
        _estado.value = estado.value.copy(password = password)
        _estado.value = estado.value.copy(loginPermitido = emailValido(email) && passwordValida(password))
    }

    fun emailValido(email: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun passwordValida(password: String): Boolean = password.length > 6

    fun btnLoginOnClick(navegarMain: () -> Unit) {
        if (estado.value.loginPermitido) {
            _estado.value = estado.value.copy(cargandoLogin = true)

            viewModelScope.launch {
                try {
                    val authResult = auth.signInWithEmailAndPassword(estado.value.email, estado.value.password).await()

                    if (authResult.user != null) {


                        val userIdRespuesta = usuarioRepository.getUserIdByEmail(estado.value.email)
                        
                        if (userIdRespuesta is Respuesta.Exito && userIdRespuesta.dato != null) {
                            val userId = userIdRespuesta.dato
                            userPreferences.saveUserId(userId)
                            Log.i("Nacho", "Login exitoso con ID: $userId")
                            navegarMain()
                        } else {
                            Log.i("Nacho", "Error: No se encontró el ID de usuario")
                        }
                    } else {
                        _estado.value = estado.value.copy(errorMessage = R.string.error_Login)
                        Log.i("Nacho", "Error en el login")
                    }
                } catch (e: Exception) {
                    _estado.value = estado.value.copy(errorMessage = R.string.error_Login)
                    Log.i("Nacho", "Excepción en el login: ${e.message}")
                } finally {
                    _estado.value = estado.value.copy(cargandoLogin = false)
                }
            }
        } else {
            _estado.value = estado.value.copy(intentosLogin = estado.value.intentosLogin + 1)
        }
    }

    fun hideErrorDialog() {
        _estado.value = estado.value.copy(
            errorMessage = null
        )
    }

    fun cambiarVisible(){
        _estado.value=estado.value.copy(passwordVisible = !estado.value.passwordVisible)
    }
}