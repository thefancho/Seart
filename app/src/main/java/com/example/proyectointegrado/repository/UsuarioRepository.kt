package com.example.proyectointegrado.repository

import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.modelo.Respuesta



interface UsuarioRepository {

    suspend fun saveUserToFirestore(usuario: Usuario): Respuesta<Unit>

    suspend fun updateUserInFirestore(userId: String, nuevosDatos: Map<String, Any?>): Respuesta<Unit>

    suspend fun isUserExistsEmail(email: String): Respuesta<Boolean>

    suspend fun isUserExistsUser(User: String): Respuesta<Boolean>

    suspend fun getUserIdByEmail(email: String): Respuesta<String?>

    suspend fun getUserNameById(userId: String): Respuesta<String?>

    suspend fun getUserUserById(userId: String): Respuesta<String?>

    suspend fun getUserById(userId: String): Respuesta<Usuario?>

    suspend fun getListaArtistas(): Respuesta<List<Usuario>>



}