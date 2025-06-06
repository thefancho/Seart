package com.example.proyectointegrado.ui.pantallas.solicitudes

import com.example.proyectointegrado.modelo.Solicitud

data class SolicitudEstado(
    val solicitudesEnviadas: List<Solicitud> = emptyList(),
    val solicitudesRecibidas: List<Solicitud> = emptyList(),
    val cargando: Boolean = false,
    val esArtista: Boolean = false,
    val pestañaSeleccionada: Int = 0,
    val mostrarFormulario: Boolean = false
)
