package com.example.proyectointegrado.ui.pantallas.inicio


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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.NavBar
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.componentes.topBar.TopBar
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme



@Composable
fun PantallaMain(
    navegarLogin: () -> Unit,
    navegarInicio: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarPerfil: (String) -> Unit
) {
    Scaffold(
        topBar = { TopBar({},false,navegarPerfil,navegarLogin,stringResource(R.string.T_inicio)) },
        bottomBar = { NavBar(navegarInicio,navegarSolicitudes,navegarArtistas,1)}
    ) {
        Spacer(Modifier.padding(it))
        CuerpoMain()
        Spacer(Modifier.padding(it))
    }
}

@Composable
fun CuerpoMain(){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
        ){
        Titulo(stringResource(R.string.T_inicio),null)
    }
}


@Preview(showBackground = false)
@Composable
fun PantallaMainPreview() {
    ProyectoIntegradoTheme {
        PantallaMain({},{},{},{},{})
    }
}


