package com.example.proyectointegrado.ui.pantallas.artistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarMisChats: () -> Unit,
    navegarChat: (String) -> Unit,
    navegarPerfil: (String) -> Unit
) {
    val viewModel: ArtistasViewModel = hiltViewModel()

    Scaffold(
        topBar = { TopBar(navegarMisChats,true,navegarPerfil,navegarLogin,stringResource(R.string.T_artistas)) },
        bottomBar = { NavBar(navegarSolicitudes,navegarArtistas,3) }
    ) {
        Column(modifier = Modifier.padding(it)) {
            CuerpoArtistas(viewModel, navegarChat, navegarPerfil)
        }
    }
}


@Composable
fun CuerpoArtistas(viewModel: ArtistasViewModel, navegarChat: (String) -> Unit, navegarPerfil: (String) -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = estado.estadoBusqueda,
                onValueChange = { viewModel.actualizarBusqueda(it) },
                label = { Text("Buscar artista") },
                modifier = Modifier.weight(1f) // ✅ Ocupa el espacio disponible
            )

            IconButton(onClick = { viewModel.ejecutarBusqueda() }) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar")
            }
        }

        var expanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Button(onClick = { expanded = true }) {
                Text(estado.tipoBusqueda)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("Nombre", "Tags", "Presupuesto").forEach { tipo ->
                    DropdownMenuItem(
                        onClick = {
                            viewModel.actualizarTipoBusqueda(tipo)
                            expanded = false
                        },
                        text = { Text(tipo) },
                    )
                }
            }
        }

        if (estado.cargando) {
            Carga()
        } else {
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




