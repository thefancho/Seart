package com.example.proyectointegrado.modelo

data class Solicitud(
    val id: String = "",
    val artistaId: String = "",
    val solicitanteId: String = "",
    val descripcion: String = "",
    val presupuesto: Float = 0f,
    val estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE,
    val fechaCreacion: Long = System.currentTimeMillis()
)

enum class EstadoSolicitud {
    PENDIENTE, ACEPTADA, RECHAZADA
}
