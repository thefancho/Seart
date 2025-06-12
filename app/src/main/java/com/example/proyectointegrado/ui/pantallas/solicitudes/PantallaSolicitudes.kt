package com.example.proyectointegrado.ui.pantallas.solicitudes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.modelo.EstadoSolicitud
import com.example.proyectointegrado.modelo.Solicitud
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.NavBar
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.componentes.topBar.TopBar
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import com.example.proyectointegrado.ui.theme.onPrimaryLight
import com.example.proyectointegrado.ui.theme.onSecondaryContainerLight
import com.example.proyectointegrado.ui.theme.onTertiaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryLight
import com.example.proyectointegrado.ui.theme.primaryLightMediumContrast
import com.example.proyectointegrado.ui.theme.secondaryContainerLight
import com.example.proyectointegrado.ui.theme.secondaryLight
import com.example.proyectointegrado.ui.theme.tertiaryContainerLight
import com.example.proyectointegrado.ui.theme.tertiaryLight
import kotlinx.coroutines.launch


@Composable
fun PantallaSolicitudes(
    navegarLogin: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    navegarChat: (String) -> Unit,
    navegarPerfil: (String) -> Unit
) {
    val viewModel:SolicitudesViewModel = hiltViewModel()
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.verificarSiEsArtista()
        viewModel.cargarSolicitudesEnviadas()
        viewModel.cargarSolicitudesRecibidas()
    }

    Scaffold(
        topBar = { TopBar({}, false, navegarPerfil, navegarLogin, stringResource(R.string.T_solicitudes)) },
        bottomBar = { NavBar(navegarSolicitudes, navegarArtistas, 2) }
    ) {
        Column(modifier = Modifier.padding(it)) {
            // Archivador con pestañas
            TabRow(selectedTabIndex = estado.pestañaSeleccionada) {
                Tab(
                    selected = estado.pestañaSeleccionada == 0,
                    onClick = { viewModel.selecionar(0) },
                    text = { Text("Solicitudes Enviadas") }
                )
                if (estado.esArtista) {
                    Tab(
                        selected = estado.pestañaSeleccionada == 1,
                        onClick = { viewModel.selecionar(1) },
                        text = { Text("Solicitudes Recibidas") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Contenido según pestaña
            if(estado.cargando){
                Carga()
            }else{
                when (estado.pestañaSeleccionada) {

                    0 -> CuerpoSolicitudesEnviadas(viewModel, estado,navegarChat)
                    1 -> CuerpoSolicitudesRecibidas(viewModel, estado,navegarChat)
                }
                if (estado.mostrarFormulario) {
                    FormularioSolicitud(viewModel)
                }
            }
        }
    }
}

@Composable
fun CuerpoSolicitudesEnviadas(
    viewModel: SolicitudesViewModel,
    estado: SolicitudEstado,
    navegarChat: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (estado.solicitudesEnviadas.isEmpty()) {
            Text(
                text = "No has enviado ninguna solicitud aún.",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)
            )
        } else {
            LazyColumn {
                items(estado.solicitudesEnviadas) { solicitud ->
                    SolicitudEnviadaItem(
                        solicitud = solicitud,
                        obtenerNombreUsuario = { userId -> viewModel.obtenerNombreUsuario(userId) },
                        eliminarSolicitud = { solicitudId -> viewModel.eliminarSolicitud(solicitudId) },
                        crearChatConArtista = viewModel::crearChatConArtista,
                        navegarChat = navegarChat,
                    ) 
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.abrirFormulario() },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Publicar nueva solicitud")
        }
    }
}

@Composable
fun CuerpoSolicitudesRecibidas(
    viewModel: SolicitudesViewModel,
    estado: SolicitudEstado,
    navegarChat: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        if (estado.solicitudesRecibidas.isEmpty()) {
            Text(
                text = "No has recibido ninguna solicitud aún.",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)
            )
        } else {
            LazyColumn {
                items(estado.solicitudesRecibidas) { solicitud ->
                    if(solicitud.estado!=EstadoSolicitud.RECHAZADA){
                        SolicitudRecibidaItem(
                            solicitud = solicitud,
                            actualizarEstado = { solicitudId, nuevoEstado -> viewModel.actualizarEstadoSolicitud(solicitudId, nuevoEstado) },
                            obtenerNombreUsuario = { userId -> viewModel.obtenerNombreUsuario(userId) },
                            eliminarSolicitud = { solicitudId -> viewModel.eliminarSolicitud(solicitudId) },
                            crearChatConUsuario = viewModel::crearChatConUsuario,
                            navegarChat = navegarChat
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SolicitudEnviadaItem(
    solicitud: Solicitud,
    obtenerNombreUsuario: suspend (String) -> String?,
    eliminarSolicitud: (String) -> Unit,
    crearChatConArtista: (String, (String) -> Unit) -> Unit,
    navegarChat: (String) -> Unit
) {
    var nombreUsuarioArtista by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(solicitud.artistaId) {
        scope.launch {
            nombreUsuarioArtista = obtenerNombreUsuario(solicitud.artistaId)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = primaryLight
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Artista: ${nombreUsuarioArtista ?: solicitud.artistaId}", fontWeight = FontWeight.Bold)
            Text(text = solicitud.descripcion, modifier = Modifier.padding(top = 4.dp))
            Text(text = "Presupuesto: €${solicitud.presupuesto}", color = onPrimaryLight)
            Spacer(modifier = Modifier.padding(8.dp))

            Text(
                text = "Estado: ${solicitud.estado}",
                color = when (solicitud.estado) {
                    EstadoSolicitud.PENDIENTE -> secondaryContainerLight
                    EstadoSolicitud.ACEPTADA -> primaryContainerLight
                    EstadoSolicitud.RECHAZADA -> tertiaryContainerLight
                },
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                when (solicitud.estado) {
                    EstadoSolicitud.PENDIENTE, EstadoSolicitud.RECHAZADA -> {
                        Button(
                            onClick = { eliminarSolicitud(solicitud.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = tertiaryContainerLight)
                        ) {
                            Text(
                                "Eliminar",
                                color = onTertiaryContainerLight
                            )
                        }
                    }
                    EstadoSolicitud.ACEPTADA -> {
                        Button(
                            onClick = { crearChatConArtista(solicitud.artistaId, navegarChat)},
                            colors = ButtonDefaults.buttonColors(containerColor = secondaryContainerLight)
                        ) {
                            Text("Contactar", color = onSecondaryContainerLight)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun SolicitudRecibidaItem(
    solicitud: Solicitud,
    actualizarEstado: (String, EstadoSolicitud) -> Unit,
    obtenerNombreUsuario: suspend (String) -> String?,
    eliminarSolicitud: (String) -> Unit,
    crearChatConUsuario: (String, (String) -> Unit) -> Unit,
    navegarChat: (String) -> Unit
) {
    var nombreUsuarioSolicitante by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(solicitud.solicitanteId) {
        scope.launch {
            nombreUsuarioSolicitante = obtenerNombreUsuario(solicitud.solicitanteId)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = primaryLight
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Solicitante: ${nombreUsuarioSolicitante ?: solicitud.solicitanteId}", // Muestra el nombre o ID si falla
                fontWeight = FontWeight.Bold
            )
            Text(text = solicitud.descripcion, modifier = Modifier.padding(top = 4.dp))
            Text(text = "Presupuesto: €${solicitud.presupuesto}", color = secondaryLight)
            Spacer(modifier = Modifier.padding(8.dp))

            Text(
                text = "Estado: ${solicitud.estado}",
                color = when (solicitud.estado) {
                    EstadoSolicitud.PENDIENTE -> secondaryContainerLight
                    EstadoSolicitud.ACEPTADA -> primaryContainerLight
                    EstadoSolicitud.RECHAZADA -> tertiaryContainerLight
                },
                fontWeight = FontWeight.Bold
            )

            if (solicitud.estado == EstadoSolicitud.PENDIENTE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { actualizarEstado(solicitud.id, EstadoSolicitud.ACEPTADA)},
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryContainerLight)
                        ) {
                        Text("Aceptar", color = onSecondaryContainerLight)
                    }
                    Button(
                        onClick = { actualizarEstado(solicitud.id, EstadoSolicitud.RECHAZADA)},
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryContainerLight)
                    ) {
                        Text("Rechazar", color = onSecondaryContainerLight)
                    }
                }
            }
            if (solicitud.estado == EstadoSolicitud.ACEPTADA) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { crearChatConUsuario(solicitud.solicitanteId, navegarChat) },
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryContainerLight)
                    ) {
                        Text("Contactar", color = onSecondaryContainerLight)
                    }
                    Button(
                        onClick = { eliminarSolicitud(solicitud.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = tertiaryContainerLight)
                    ) {
                        Text("Finalizar", color = onTertiaryContainerLight)
                    }
                }
            }
        }
    }
}


@Composable
fun FormularioSolicitud(viewModel: SolicitudesViewModel) {
    var nombreUsuarioArtista by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var presupuesto by remember { mutableStateOf("") }
    var errorArtista by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { viewModel.cerrarFormulario() }) {
        Card(
            modifier = Modifier.padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nueva Solicitud", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(
                    value = nombreUsuarioArtista,
                    onValueChange = { nombreUsuarioArtista = it },
                    label = { Text("Nombre de usuario del artista") }
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción del trabajo") }
                )

                OutlinedTextField(
                    value = presupuesto,
                    onValueChange = { presupuesto = it },
                    label = { Text("Presupuesto estimado (€)") },
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
                )

                errorArtista?.let {
                    Text(text = it, color = Color.Red, fontSize = 14.sp)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { viewModel.cerrarFormulario() }) {
                        Text("Cancelar")
                    }
                    Button(onClick = {
                        viewModel.obtenerIdArtistaYEnviarSolicitud(nombreUsuarioArtista, descripcion, presupuesto.toFloatOrNull() ?: 0f) { error ->
                            errorArtista = error
                        }
                    }) {
                        Text("Enviar")
                    }
                }
            }
        }
    }
}



