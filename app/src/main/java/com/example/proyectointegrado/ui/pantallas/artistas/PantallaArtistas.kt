package com.example.proyectointegrado.ui.pantallas.artistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.NavBar
import com.example.proyectointegrado.ui.componentes.topBar.TopBar


@Composable
fun PantallaArtistas(
    navegarLogin: () -> Unit,
    navegarInicio: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarMisChats: () -> Unit,
    navegarChat: (String) -> Unit,
    navegarPerfil: (String) -> Unit
) {
    val viewModel: ArtistasViewModel = hiltViewModel()

    Scaffold(
        topBar = { TopBar(navegarMisChats,true,navegarPerfil,navegarLogin,stringResource(R.string.T_artistas)) },
        bottomBar = { NavBar(navegarInicio,navegarSolicitudes,navegarArtistas,3) }
    ) {
        Spacer(Modifier.padding(it))
        CuerpoArtistas(viewModel,navegarChat,navegarPerfil)
        Spacer(Modifier.padding(it))
    }
}

@Composable
fun CuerpoArtistas(viewModel: ArtistasViewModel, navegarChat: (String) -> Unit,navegarPerfil: (String) -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(estado.cargando){
            Carga()
        }else{
            ListaArtistas(estado.artistas,
                crearChat = { artistaId -> viewModel.crearChatConArtista(artistaId, navegarChat) },
                navegarPerfil = { artistaId -> navegarPerfil(artistaId) }
            )
        }
    }
}

@Composable
fun ListaArtistas(
    artistas: List<Usuario>,
    crearChat: (String) -> Unit,
    navegarPerfil: (String) -> Unit
) {
    LazyColumn {
        items(artistas) { artista ->
            ArtistaItem(artista, crearChat,navegarPerfil)
        }
    }
}

@Composable
fun ArtistaItem(artista: Usuario, crearChat: (String) -> Unit,navegarPerfil: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = artista.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { crearChat(artista.id) }) {
                Text(text = "Iniciar chat")
            }
            Button(onClick = { navegarPerfil(artista.id) }) {
                Text(text = "visitar perfil")
            }
        }
    }
}



}
