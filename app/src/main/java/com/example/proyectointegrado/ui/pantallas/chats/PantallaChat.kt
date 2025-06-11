package com.example.proyectointegrado.ui.pantallas.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.ui.theme.onPrimaryContainerLight
import com.example.proyectointegrado.ui.theme.onSecondaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.secondaryContainerLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaChat(
    chatId: String,
    navegarMisChats: () -> Unit
) {
    val viewModel: ChatViewModel = hiltViewModel()
    LaunchedEffect(chatId) {
        viewModel.cargarMensajes(chatId)
        viewModel.obtenerNombreOtroUsuario(chatId)
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    val estado by viewModel.estado.collectAsState()
                    Text(
                        text = estado.nombreOtroUsuario,
                        maxLines = 1,
                        fontSize = 20.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(navegarMisChats) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            CuerpoChat(viewModel, Modifier.weight(1f))
            CampoEntradaMensaje(chatId, viewModel)
        }
    }
}

@Composable
fun CuerpoChat( viewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val estado by viewModel.estado.collectAsState()
    val userIdActual = viewModel.obtenerUserIdActual()

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(8.dp)
    ) {
        items(estado.mensajes) { mensaje ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = if (mensaje.emisorId == userIdActual) Arrangement.End else Arrangement.Start
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (mensaje.emisorId == userIdActual) primaryContainerLight else secondaryContainerLight,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = mensaje.texto,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (mensaje.emisorId == userIdActual) onPrimaryContainerLight else onSecondaryContainerLight,
                    )
                }
            }
        }
    }
}



@Composable
fun CampoEntradaMensaje(chatId: String, viewModel: ChatViewModel) {

    val estado by viewModel.estado.collectAsState()

    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = estado.mensajeTexto,
            onValueChange = { viewModel.actualizarMensajeTexto(it) },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Escribe un mensaje...") }
        )
        IconButton(onClick = {
            if (estado.mensajeTexto.isNotBlank()) {
                viewModel.enviarMensaje(chatId)
            }
        }) {
            Icon(Icons.Filled.Send, contentDescription = "Enviar")
        }
    }
}