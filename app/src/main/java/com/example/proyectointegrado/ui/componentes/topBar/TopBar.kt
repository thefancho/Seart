package com.example.proyectointegrado.ui.componentes.topBar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.pantallas.artistas.ArtistasViewModel
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navegarMisChats: () -> Unit,
    canNavigateMisChats: Boolean,
    navegarPerfil: (String) -> Unit,
    navegarLogin: () -> Unit,
    titulo:String
) {
    val viewModel: TopBarViewModel = hiltViewModel()
    val estado by viewModel.estado.collectAsState()

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = {
            Text(
                text = titulo,
                maxLines = 1,
                fontSize = 30.sp,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (canNavigateMisChats) {
                IconButton(onClick = { navegarMisChats() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = {viewModel.onClickMenu()}) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.menu_opciones)
                )
            }
            DropdownMenu(
                expanded = estado.extendido,
                onDismissRequest = {viewModel.onClickMenu()}
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.mi_perfil)) },
                    onClick = {viewModel.navegarPerfil(navegarPerfil)}
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.cerrar_sesion)) },
                    onClick = { viewModel.logout {navegarLogin()}}
                )
            }
        }
    )
}
