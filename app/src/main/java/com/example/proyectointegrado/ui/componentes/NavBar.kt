package com.example.proyectointegrado.ui.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme


@Composable
fun NavBar(
    navegarInicio: () -> Unit,
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    seleccionado:Int,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        NavigationBarItem(
            icon = {
                Icon(             //todo ImageVector.vectorResource(id = R.drawable.icono_inicio)
                    imageVector = Icons.Default.Home,
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.T_inicio))
            },
            selected = seleccionado == 1,
            onClick = {
                navegarInicio()
            },
        )
        NavigationBarItem(
            icon = {
                Icon(             //todo ImageVector.vectorResource(id = R.drawable.icono_solicitudes)
                    imageVector = Icons.Default.Email,
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.T_solicitudes))
            },
            selected = seleccionado == 2,
            onClick = {
                navegarSolicitudes()
            }
        )
        NavigationBarItem(
            icon = {
                Icon(             //todo ImageVector.vectorResource(id = R.drawable.icono_Artistas)
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.T_artistas))
            },
            selected = seleccionado == 3,
            onClick = {
                navegarArtistas()
            }
        )
    }
}

@Preview
@Composable
fun PreviewNavBar(){
    ProyectoIntegradoTheme {
        NavBar({},{},{},3)
    }
}