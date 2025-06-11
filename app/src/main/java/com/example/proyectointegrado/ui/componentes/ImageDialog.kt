package com.example.proyectointegrado.ui.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.proyectointegrado.ui.theme.onTertiaryContainerLight
import com.example.proyectointegrado.ui.theme.tertiaryContainerLight


@Composable
fun ImageDialog(imagenUrl: String?, onCerrar: () -> Unit, onEliminar: () -> Unit, esdueño: Boolean) {
    if (imagenUrl != null) {
        Dialog(onDismissRequest = { onCerrar() }) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = imagenUrl,
                        contentDescription = "Imagen expandida",
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    )
                    if(esdueño){
                        IconButton(
                            onClick = { onEliminar() },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(48.dp)
                                .background(tertiaryContainerLight, shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = onTertiaryContainerLight
                            )
                        }
                    }


                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onCerrar() },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Volver atrás")
                }
            }
        }
    }
}
