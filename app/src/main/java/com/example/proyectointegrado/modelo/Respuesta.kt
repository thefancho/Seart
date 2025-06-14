package com.example.proyectointegrado.modelo

import java.lang.Exception

//modelo de la respuesta

sealed class Respuesta<out t>{
    data object Cargando: Respuesta<Nothing>()
    data class Exito<out t>(val dato:t?):Respuesta<t>()
    data class Fracaso(val e: Exception) : Respuesta<Nothing>()

}