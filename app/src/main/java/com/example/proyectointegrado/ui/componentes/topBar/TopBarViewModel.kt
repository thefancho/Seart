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

    init {
        _estado.value = _estado.value.copy(usuarioid = userPreferences.getUserId() ?:"")
    }

    fun onClickMenu() {
        _estado.value = _estado.value.copy(extendido = !_estado.value.extendido)
    }

    fun logout(navigateToLogin: () -> Unit) {
        userPreferences.deleteUserId()
        navigateToLogin()
    }
}