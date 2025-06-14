package com.example.proyectointegrado.data

import com.example.proyectointegrado.modelo.EstadoSolicitud
import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Solicitud
import com.example.proyectointegrado.repository.SolicitudRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

//implementacion de el repositorio de solicitudes de firebase

class SolicitudRepositoryImpl@Inject constructor(
    private val db: FirebaseFirestore
) : SolicitudRepository {

    //crea una solicitud en la base de datos
    override suspend fun enviarSolicitud(solicitud: Solicitud): Respuesta<Unit> {
        return try {
            val docRef = db.collection("solicitudes").document()
            val solicitudConId = solicitud.copy(id = docRef.id)
            docRef.set(solicitudConId).await()
            Respuesta.Exito(Unit)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene la lista de solicitudes en las que el usuario es solicitante
    override suspend fun obtenerSolicitudesEnviadas(usuarioId: String): Respuesta<List<Solicitud>> {
        return try {
            val solicitudes = db.collection("solicitudes")
                .whereEqualTo("solicitanteId", usuarioId)
                .get()
                .await()
                .documents.mapNotNull { it.toObject(Solicitud::class.java) }

            Respuesta.Exito(solicitudes)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene la lista de solicitudes en las que el usuario es artista
    override suspend fun obtenerSolicitudesRecibidas(artistaId: String): Respuesta<List<Solicitud>> {
        return try {
            val solicitudes = db.collection("solicitudes")
                .whereEqualTo("artistaId", artistaId)
                .get()
                .await()
                .documents.mapNotNull { it.toObject(Solicitud::class.java) }

            Respuesta.Exito(solicitudes)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //cambia el estado de la solicitud
    override suspend fun cambiarEstadoSolicitud(solicitudId: String, nuevoEstado: EstadoSolicitud): Respuesta<Unit> {
        return try {
            db.collection("solicitudes")
                .document(solicitudId)
                .update("estado", nuevoEstado)
                .await()
            Respuesta.Exito(Unit)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //borra una solicitud de la base de datos
    override suspend fun eliminarSolicitud(solicitudId: String): Respuesta<Unit>{
        return try {
            db.collection("solicitudes").document(solicitudId).delete().await()
            Respuesta.Exito(Unit) // Indica éxito sin datos específicos
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
}
