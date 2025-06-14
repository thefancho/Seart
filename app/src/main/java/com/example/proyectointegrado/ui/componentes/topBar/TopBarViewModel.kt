package com.example.proyectointegrado.ui.componentes.topBar

import androidx.lifecycle.ViewModel
import com.example.proyectointegrado.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class TopBarViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _estado = MutableStateFlow(TopbarEstado())
    val estado: StateFlow<TopbarEstado> = _estado.asStateFlow()


    //muestra o oculta el menu
    fun onClickMenu() {
        _estado.value = _estado.value.copy(extendido = !_estado.value.extendido)
    }
    //desloguea al usuario
    fun logout(navigateToLogin: () -> Unit) {
        userPreferences.deleteUserId()
        navigateToLogin()
    }
    //navega la perfil de usuario
    fun navegarPerfil(navegarPerfil: (String) -> Unit) {
        val idUsuario=userPreferences.getUserId()

        navegarPerfil(idUsuario?:"")
    }
}