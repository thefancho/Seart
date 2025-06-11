package com.example.proyectointegrado.ui.pantallas.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.modelo.Chat
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme
import com.example.proyectointegrado.ui.theme.onPrimaryLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisChats(
    navegarArtistas: () -> Unit,
    navegarChat: (String) -> Unit
) {
    val viewModel: MisChatsViewModel = hiltViewModel()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.T_artistas),
                        maxLines = 1,
                        fontSize = 30.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(navegarArtistas) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) {
        Spacer(Modifier.padding(it))
        CuerpoMisChats(viewModel,navegarChat)
        Spacer(Modifier.padding(it))
    }
}

@Composable
fun CuerpoMisChats(viewModel: MisChatsViewModel, navegarChat: (String) -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (estado.cargando) {
            Carga()
        }else if (estado.misChats.isEmpty()) {
            Titulo("Todavía no tienes chats", null)
        }else {
            ChatsList(
                chats = estado.misChats,
                onChatSelected = navegarChat,
                )
        }

    }
}


@Composable
fun ChatsList(chats: List<Chat>, onChatSelected: (String) -> Unit) {
    LazyColumn {
        items(chats) { chat ->
            ChatItem(chat) { onChatSelected(chat.id) }
        }
    }
}

@Composable
fun ChatItem(chat: Chat, onClick: () -> Unit) {
    val otroParticipante = chat.participantes.firstOrNull() ?: "Usuario desconocido"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick()},
        colors = CardDefaults.cardColors(
            containerColor = primaryLight
        )
        ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Chat con $otroParticipante",color = onPrimaryLight, fontWeight = FontWeight.Bold)
            Text(text = chat.ultimoMensaje, color = primaryContainerLight)
        }
    }
}



