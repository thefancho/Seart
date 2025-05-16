package com.example.proyectointegrado.ui.pantallas.solicitudes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.NavBar
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.componentes.topBar.TopBar
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme


@Composable
fun PantallaSolicitudes(
    navegarLogin: () -> Unit,
    navegarInicio: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarPerfil: (String) -> Unit
) {
    Scaffold(
        topBar = { TopBar({},false,navegarPerfil,navegarLogin,stringResource(R.string.T_solicitudes)) },
        bottomBar = { NavBar(navegarInicio,navegarSolicitudes,navegarArtistas,2) }
    ) {
        Spacer(Modifier.padding(it))
        CuerpoSolicitudes()
        Spacer(Modifier.padding(it))
    }
}

@Composable
fun CuerpoSolicitudes(){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Titulo(stringResource(R.string.T_solicitudes),null)
    }
}


@Preview(showBackground = false)
@Composable
fun PantallaSolicitudesPreview() {
    ProyectoIntegradoTheme {
        PantallaSolicitudes({},{},{},{},{})
    }
}