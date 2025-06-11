package com.example.proyectointegrado.ui.componentes

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.AlertDialog
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme
import com.example.proyectointegrado.ui.theme.errorContainerLight
import com.example.proyectointegrado.ui.theme.onPrimaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight

@Composable
fun RegistroDialogo(
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        modifier = modifier
            .background(primaryContainerLight)
            .padding(16.dp),
        backgroundColor =primaryContainerLight ,
        onDismissRequest = { onDismiss?.invoke()},
        title = {
            Text(
                text = stringResource(R.string.error_correcto),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Text(
                text = stringResource(R.string.text_dialog),
                style = TextStyle(
                    fontSize = 16.sp
                )
            )
        },
        buttons = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = {onAccept()}) {
                    Text(
                        text = "Aceptar",
                        style = MaterialTheme.typography.button,
                        color = onPrimaryContainerLight
                    )
                }
                TextButton(
                    onClick = {onDecline()},
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = "Ahora no",
                        style = MaterialTheme.typography.button,
                        color = onPrimaryContainerLight
                    )
                }
            }
        }
    )
}

@Preview
@Composable
fun RegistroDialogoPreview() {
    ProyectoIntegradoTheme{
        RegistroDialogo(modifier = Modifier,null,{},{})
    }
}