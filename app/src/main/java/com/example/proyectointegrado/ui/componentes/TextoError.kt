package com.example.proyectointegrado.ui.componentes

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun TextoError(mensaje: String?) {
    Text(text = mensaje ?: "Error desconocido")
}