package com.example.proyectointegrado.repository

import com.example.proyectointegrado.modelo.EstadoSolicitud
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Solicitud

interface SolicitudRepository {

    suspend fun enviarSolicitud(solicitud: Solicitud): Respuesta<Unit>

    suspend fun obtenerSolicitudesEnviadas(usuarioId: String): Respuesta<List<Solicitud>>

    suspend fun obtenerSolicitudesRecibidas(artistaId: String): Respuesta<List<Solicitud>>

    suspend fun cambiarEstadoSolicitud(solicitudId: String, nuevoEstado: EstadoSolicitud): Respuesta<Unit>

    suspend fun eliminarSolicitud(solicitudId: String): Respuesta<Unit>

}
