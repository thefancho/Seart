package com.example.proyectointegrado.navegacion

sealed class PantallasApp(val ruta:String){
    data object PantallaLogin: PantallasApp("login_pantalla")
    data object PantallaRegistro: PantallasApp("registro_pantalla")
    data object PantallaMain: PantallasApp("inicio_pantalla")
    data object PantallaSolicitudes: PantallasApp("solicitudes_pantalla")
    data object PantallaArtistas: PantallasApp("artistas_pantalla")
    data object PantallaMisChats: PantallasApp("mischats_pantalla")
    data object PantallaChat : PantallasApp("chat_pantalla/{chatId}") {
        fun crearRuta(chatId: String) = "chat_pantalla/$chatId"
    }
    data object PantallaPerfil : PantallasApp("perfil_pantalla/{perfilId}") {
        fun crearRuta(perfilId: String) = "perfil_pantalla/$perfilId"
    }
}