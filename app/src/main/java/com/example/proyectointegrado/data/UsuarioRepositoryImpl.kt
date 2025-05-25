package com.example.proyectointegrado.data

import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
): UsuarioRepository {

    override suspend fun saveUserToFirestore(usuario: Usuario): Respuesta<Unit> {
        return try {
            db.collection("usuarios")
                .document(usuario.id)
                .set(usuario)
                .await()
            Respuesta.Exito(Unit)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun updateUserInFirestore(userId: String, nuevosDatos: Map<String, Any?>): Respuesta<Unit> {
        return try {
            db.collection("usuarios")
                .document(userId)
                .update(nuevosDatos)
                .await()
            Respuesta.Exito(Unit)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun isUserExistsEmail(email: String): Respuesta<Boolean> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("email", email)
                .get()
                .await()

            Respuesta.Exito(querySnapshot.documents.isNotEmpty())
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun isUserExistsUser(User: String): Respuesta<Boolean> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("nombreUsuario", User)
                .get()
                .await()

            Respuesta.Exito(querySnapshot.documents.isNotEmpty())
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun getUserIdByEmail(email: String): Respuesta<String?> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("email", email)
                .get()
                .await()

            if (querySnapshot.documents.isNotEmpty()) {
                val userId = querySnapshot.documents[0].id
                Respuesta.Exito(userId)
            } else {
                Respuesta.Exito(null) // Usuario no encontrado
            }
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun getUserNameById(userId: String): Respuesta<String?> {
        return try {
            val documentSnapshot = db.collection("usuarios").document(userId).get().await()
            val nombre = documentSnapshot.getString("nombre")
            Respuesta.Exito(nombre)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun getUserUserById(userId: String): Respuesta<String?> {
        return try {
            val documentSnapshot = db.collection("usuarios").document(userId).get().await()
            val usuario = documentSnapshot.getString("nombreUsuario")
            Respuesta.Exito(usuario)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun getUserById(userId: String): Respuesta<Usuario?> {
        return try {
            val documentSnapshot = db.collection("usuarios")
                .document(userId)
                .get()
                .await()

            if (documentSnapshot.exists()) {
                val usuario = documentSnapshot.toObject(Usuario::class.java)
                Respuesta.Exito(usuario)
            } else {
                Respuesta.Exito(null) // Usuario no encontrado
            }
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    override suspend fun getListaArtistas(): Respuesta<List<Usuario>> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .get()
                .await()

            val listaArtistas = querySnapshot.documents.mapNotNull { it.toObject(Usuario::class.java) }
            Respuesta.Exito(listaArtistas)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }

}