package com.example.proyectointegrado.data

import com.example.proyectointegrado.modelo.Respuesta
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

//implementacion de el repositorio de los usuarios de firebase

class UsuarioRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
): UsuarioRepository {

    //crea un usuario en la base de datos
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
    //actualiza la informacion de un usuario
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
    //comprueba si ya existe un usuario con ese email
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
    //comprueba si ya existe un usuario con ese usuario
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
    //obtiene el id de usuario con su email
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
    //obtiene el id de usuario con su nombre
    override suspend fun getUserIdByUserName(user: String): Respuesta<String?> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("nombreUsuario", user)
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
    //obtiene el nombre de usuario del usuario con su id
    override suspend fun getUserNameById(userId: String): Respuesta<String?> {
        return try {
            val documentSnapshot = db.collection("usuarios").document(userId).get().await()
            val nombre = documentSnapshot.getString("nombre")
            Respuesta.Exito(nombre)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene el nombre del usuario con su id
    override suspend fun getUserUserById(userId: String): Respuesta<String?> {
        return try {
            val documentSnapshot = db.collection("usuarios").document(userId).get().await()
            val usuario = documentSnapshot.getString("nombreUsuario")
            Respuesta.Exito(usuario)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene el usuario con du if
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
    //obtiene una lista de 10 artistas aleatorios excluyendo al propio usuario si lo es
    override suspend fun getListaArtistas(excluirId: String): Respuesta<List<Usuario>> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .get()
                .await()

            // Filtrar, mezclar aleatoriamente y luego tomar máximo 10 artistas
            val listaArtistas = querySnapshot.documents
                .mapNotNull { it.toObject(Usuario::class.java) }
                .filter { it.id != excluirId }
                .shuffled() // Mezclar aleatoriamente
                .take(10)  // Limitar a 10

            Respuesta.Exito(listaArtistas)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene una lista de 10 artistas por su nombre de usuario excluyendo al propio usuario si lo es
    override suspend fun getArtistasPorUser(nombre: String, excluirId: String): Respuesta<List<Usuario>> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .whereGreaterThanOrEqualTo("nombreUsuario", nombre)
                .whereLessThanOrEqualTo("nombreUsuario", nombre + "\uf8ff") // Búsqueda textual en Firebase
                .get()
                .await()

            val listaArtistas = querySnapshot.documents
                .mapNotNull { it.toObject(Usuario::class.java) }
                .filter { it.id != excluirId }
                .shuffled()
                .take(10)

            Respuesta.Exito(listaArtistas)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene una lista de 10 artistas por sus tags excluyendo al propio usuario si lo es
    override suspend fun getArtistasPorTags(tag: String, excluirId: String): Respuesta<List<Usuario>> {
        return try {
            val querySnapshot = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .whereArrayContains("tags", tag) // Filtrar por lista de tags
                .get()
                .await()

            val listaArtistas = querySnapshot.documents
                .mapNotNull { it.toObject(Usuario::class.java) }
                .filter { it.id != excluirId }
                .shuffled()
                .take(10)

            Respuesta.Exito(listaArtistas)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //obtiene una lista de 10 artistas rango de precios excluyendo al propio usuario si lo es
    override suspend fun getArtistasPorPresupuesto(presupuesto: Float, excluirId: String): Respuesta<List<Usuario>> {
        return try {
            val artistasMin = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .whereLessThanOrEqualTo("precioMin", presupuesto)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Usuario::class.java) }

            val artistasMax = db.collection("usuarios")
                .whereEqualTo("esArtista", true)
                .whereGreaterThanOrEqualTo("precioMax", presupuesto)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Usuario::class.java) }

            // Intersección manual basada en ID
            val artistasFiltrados = artistasMin.filter { artistaMin ->
                artistasMax.any { artistaMax -> artistaMax.id == artistaMin.id }
            }

            val listaArtistas = artistasFiltrados
                .filter { it.id != excluirId } // Excluir el ID especificado
                .shuffled()
                .take(10) // Seleccionar solo 10 artistas aleatorios

            Respuesta.Exito(listaArtistas)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }
    //comprueba si un usuario en concreto es artista
    override suspend fun isUserArtist(userId: String): Respuesta<Boolean> {
        return try {
            val documentSnapshot = db.collection("usuarios")
                .document(userId)
                .get()
                .await()

            val esArtista = documentSnapshot.getBoolean("esArtista") ?: false
            Respuesta.Exito(esArtista)
        } catch (e: Exception) {
            Respuesta.Fracaso(e)
        }
    }





}