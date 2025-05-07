package com.example.proyectointegrado.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme

@Composable
fun Titulo(titulo:String,subtitulo:String?) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 50.sp
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Preview
@Composable
fun TituloPreviw() {
    ProyectoIntegradoTheme() {
        Titulo(stringResource(R.string.T_inicio),stringResource(R.string.T_artistas))
    }
}