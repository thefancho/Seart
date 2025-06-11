package com.example.proyectointegrado.ui.pantallas.artistas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.proyectointegrado.R
import com.example.proyectointegrado.modelo.Usuario
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.NavBar
import com.example.proyectointegrado.ui.componentes.topBar.TopBar
import com.example.proyectointegrado.ui.theme.onSecondaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryLight
import com.example.proyectointegrado.ui.theme.secondaryContainerLight
import com.example.proyectointegrado.ui.theme.tertiaryContainerLight


@Composable
fun PantallaArtistas(
    navegarLogin: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarMisChats: () -> Unit,
    navegarPerfil: (String) -> Unit
) {
    val viewModel: ArtistasViewModel = hiltViewModel()

    Scaffold(
        topBar = { TopBar(navegarMisChats,true,navegarPerfil,navegarLogin,stringResource(R.string.T_artistas)) },
        bottomBar = { NavBar(navegarSolicitudes,navegarArtistas,3) }
    ) {
        Column(modifier = Modifier.padding(it)) {
            CuerpoArtistas(viewModel,navegarPerfil)
        }
    }
}


@Composable
fun CuerpoArtistas(viewModel: ArtistasViewModel, navegarPerfil: (String) -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BarraBusqueda(
            estadoBusqueda = estado.estadoBusqueda,
            actualizarBusqueda = { viewModel.actualizarBusqueda(it) },
            ejecutarBusqueda = { viewModel.ejecutarBusqueda() },
            tipoBusqueda = estado.tipoBusqueda,
            actualizarTipoBusqueda = { viewModel.actualizarTipoBusqueda(it) }
        )
        Spacer(Modifier.padding(10.dp))

        if (estado.cargando) {
            Carga()
        } else {
            ListaArtistas(estado.artistas,navegarPerfil = { artistaId -> navegarPerfil(artistaId) })
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraBusqueda(
    estadoBusqueda: String,
    actualizarBusqueda: (String) -> Unit,
    ejecutarBusqueda: () -> Unit,
    tipoBusqueda: String,
    actualizarTipoBusqueda: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var isActive by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        SearchBar(
            query = estadoBusqueda,
            onQueryChange = { actualizarBusqueda(it) },
            onSearch = { ejecutarBusqueda() },
            active = false,
            onActiveChange = { isActive = false },
            placeholder = { Text("Buscar artista...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filtros")
                    }
                    if (estadoBusqueda.isNotEmpty()) {
                        IconButton(onClick = { actualizarBusqueda("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda")
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth(), // **Evita expansión vertical**
            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {}

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.align(alignment = Alignment.TopEnd)) {
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Usuario", "Tags", "Presupuesto").forEach { tipo ->
                        DropdownMenuItem(
                            onClick = {
                                actualizarTipoBusqueda(tipo)
                                expanded = false
                            },
                            text = {
                                Text(
                                    tipo,
                                    fontWeight = if (tipoBusqueda == tipo) FontWeight.Bold else FontWeight.Normal,
                                    color = if (tipoBusqueda == tipo) tertiaryContainerLight else Color.Black // Cambia color
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun ListaArtistas(
    artistas: List<Usuario>,
    navegarPerfil: (String) -> Unit
) {
    LazyColumn {
        items(artistas) { artista ->
            ArtistaItem(artista,navegarPerfil)
        }
    }
}

@Composable
fun ArtistaItem(artista: Usuario, navegarPerfil: (String) -> Unit) {
    val imagenFondo = (artista.datosExtras["imagenes"] as? List<String>)?.firstOrNull() ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { navegarPerfil(artista.id) }, // Hace la tarjeta clicable
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = primaryLight
        )
    ) {
        Box {

            if (imagenFondo.isNotEmpty()) {
                AsyncImage(
                    model = imagenFondo,
                    contentDescription = "Imagen del artista",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = R.drawable.por_defecto,
                    contentDescription = "Imagen del artista",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }


            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(secondaryContainerLight, shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = artista.nombreUsuario,
                    color = onSecondaryContainerLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Spacer(modifier = Modifier.height(180.dp)) // Espacio para la imagen


                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(primaryContainerLight, shape = RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        artista.tags?.chunked(1)?.forEach { filaTags -> // Agrupa de dos en dos
                            Row {
                                filaTags.forEach { tag ->
                                    Text(
                                        text = tag,
                                        color = Color.White,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp)) // Espaciado para separar los precios

                    Text(
                        text = "€${artista.precioMin} - €${artista.precioMax}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
    }
}






