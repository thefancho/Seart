package com.example.proyectointegrado.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.ui.pantallas.artistas.PantallaArtistas
import com.example.proyectointegrado.ui.pantallas.chats.PantallaChat
import com.example.proyectointegrado.ui.pantallas.chats.PantallaMisChats
import com.example.proyectointegrado.ui.pantallas.inicio.PantallaMain
import com.example.proyectointegrado.ui.pantallas.login.PantallaLogin
import com.example.proyectointegrado.ui.pantallas.perfil.PantallaPerfil
import com.example.proyectointegrado.ui.pantallas.registro.PantallaRegistro
import com.example.proyectointegrado.ui.pantallas.solicitudes.PantallaSolicitudes

@Composable
fun NavegacionApp(navHostController: NavHostController, userPreferences: UserPreferences) {
    val userId = userPreferences.getUserId()
    val startDestination = if (userId != null) PantallasApp.PantallaMain.ruta else PantallasApp.PantallaLogin.ruta

    NavHost(navController = navHostController, startDestination = startDestination) {

        composable(route = PantallasApp.PantallaLogin.ruta ){
            PantallaLogin(
                navegarRegistro = {navHostController.navigate(route = PantallasApp.PantallaRegistro.ruta)},
                navegarMain = {navHostController.navigate(route = PantallasApp.PantallaMain.ruta)},
            )
        }
        composable(route = PantallasApp.PantallaRegistro.ruta ){
            PantallaRegistro(
                navegarMain = {navHostController.navigate(route = PantallasApp.PantallaMain.ruta)},
                navegarLogin = {navHostController.navigate(route = PantallasApp.PantallaLogin.ruta)},
                navegarPerfil = { perfilId -> navHostController.navigate(route = PantallasApp.PantallaPerfil.crearRuta(perfilId)) }
            )
        }

        composable(route = PantallasApp.PantallaMain.ruta ) {
            PantallaMain(
                navegarLogin = {navHostController.navigate(route = PantallasApp.PantallaLogin.ruta)},
                navegarInicio = { navHostController.navigate(route = PantallasApp.PantallaMain.ruta) },
                navegarSolicitudes = { navHostController.navigate(route = PantallasApp.PantallaSolicitudes.ruta) },
                navegarArtistas = { navHostController.navigate(route = PantallasApp.PantallaArtistas.ruta) },
                navegarPerfil = { perfilId -> navHostController.navigate(route = PantallasApp.PantallaPerfil.crearRuta(perfilId)) }
            )
        }
        composable(route = PantallasApp.PantallaSolicitudes.ruta ) {
            PantallaSolicitudes(
                navegarLogin = {navHostController.navigate(route = PantallasApp.PantallaLogin.ruta)},
                navegarInicio = { navHostController.navigate(route = PantallasApp.PantallaMain.ruta) },
                navegarSolicitudes = { navHostController.navigate(route = PantallasApp.PantallaSolicitudes.ruta) },
                navegarArtistas = { navHostController.navigate(route = PantallasApp.PantallaArtistas.ruta) },
                navegarPerfil = { perfilId -> navHostController.navigate(route = PantallasApp.PantallaPerfil.crearRuta(perfilId)) }
            )
        }
        composable(route = PantallasApp.PantallaArtistas.ruta ) {
            PantallaArtistas(
                navegarLogin = {navHostController.navigate(route = PantallasApp.PantallaLogin.ruta)},
                navegarInicio = { navHostController.navigate(route = PantallasApp.PantallaMain.ruta) },
                navegarSolicitudes = { navHostController.navigate(route = PantallasApp.PantallaSolicitudes.ruta) },
                navegarArtistas = { navHostController.navigate(route = PantallasApp.PantallaArtistas.ruta) },
                navegarMisChats = { navHostController.navigate(route = PantallasApp.PantallaMisChats.ruta) },
                navegarChat = { chatId -> navHostController.navigate(route = PantallasApp.PantallaChat.crearRuta(chatId)) },
                navegarPerfil = { perfilId -> navHostController.navigate(route = PantallasApp.PantallaPerfil.crearRuta(perfilId)) }
            )
        }
        composable(route = PantallasApp.PantallaMisChats.ruta ) {
            PantallaMisChats(
                navegarArtistas = { navHostController.navigate(route = PantallasApp.PantallaArtistas.ruta) },
                navegarChat = { chatId -> navHostController.navigate(route = PantallasApp.PantallaChat.crearRuta(chatId)) }
            )
        }

        composable(
            route = PantallasApp.PantallaChat.ruta,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
            PantallaChat(
                chatId,
                navegarMisChats = { navHostController.navigate(PantallasApp.PantallaMisChats.ruta) }
            )
        }
        composable(
            route = PantallasApp.PantallaPerfil.ruta,
            arguments = listOf(
                navArgument("perfilId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val perfilId = backStackEntry.arguments?.getString("perfilId") ?: return@composable
            PantallaPerfil(
                navegarMain = { navHostController.navigate(route = PantallasApp.PantallaMain.ruta) },
                perfilId,
                navegarChat = { chatId -> navHostController.navigate(route = PantallasApp.PantallaChat.crearRuta(chatId)) }
            )
        }
    }
}