package com.example.proyectointegrado.ui.pantallas.perfil

import android.net.Uri
import androidx.annotation.StringRes
import com.example.proyectointegrado.modelo.Usuario

data class PerfilEstado(
    val cargando: Boolean = false,
    val usuario: Usuario? = null,
    val esDueño: Boolean = false,
    val editando: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    val imagenTemporal: Uri? = null,
    val imagenSeleccionada: String? = null,
    val mostrarFormularioSolicitud: Boolean = false,
    val artistaSeleccionadoId: String? = null

    )
