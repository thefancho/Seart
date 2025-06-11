package com.example.proyectointegrado.ui.pantallas.login

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.theme.errorLight
import com.example.proyectointegrado.ui.theme.onPrimaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.tertiaryContainerLight
import dagger.hilt.android.internal.Contexts.getApplication
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(
    navegarRegistro: () -> Unit,
    navegarSolicitudes: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.p_login),
                        maxLines = 1,
                        fontSize = 30.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        },
    ) {
        Spacer(Modifier.padding(it))
        CuerpoLogin(navegarRegistro,navegarSolicitudes)
        Spacer(Modifier.padding(it))
    }
}

@Composable
fun CuerpoLogin(
    navegarRegistro: () -> Unit,
    navegarMain: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val corutina = rememberCoroutineScope()

    if(estado.cargandoLogin){
        Carga()
    }else{
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Titulo(stringResource(R.string.T_login),null)
            Spacer(Modifier.padding(16.dp))
            CampoEmail(estado.email) { viewModel.alModificarLogin(it, estado.password) }
            ErrorEmail(estado.email,estado.intentosLogin, viewModel.emailValido(estado.email))
            Spacer(Modifier.padding(16.dp))
            CampoPassword(estado.password,estado.passwordVisible,{viewModel.cambiarVisible()},{viewModel.alModificarLogin(estado.email.trim(), it) })
            ErrorPassword(estado.password,estado.intentosLogin, viewModel.passwordValida(estado.password))
            Spacer(Modifier.padding(16.dp))
            BtnLogin{
                corutina.launch{viewModel.btnLoginOnClick(navegarMain)}
            }
            Spacer(Modifier.padding(8.dp))
            LinkRegistro(navegarRegistro)
            if(estado.errorMessage!=null){
//                ErrorDialogo(modifier = Modifier, estado.errorMessage!!
//                ){viewModel.hideErrorDialog()}
            }
        }
    }
}

@Composable
fun CampoEmail(email: String, alModificarLogin: (String) -> Unit) {

    TextField(
        value = email, onValueChange = {alModificarLogin(it)},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_email)) },
        singleLine = true
    )
}

@Composable
fun CampoPassword(
    password : String,visible : Boolean,visibilizar : () -> Unit, alModificarLogin: (String) -> Unit)  {
    TextField(
        value = password, onValueChange = {alModificarLogin(it)},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_password)) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            val image = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff

            IconButton(onClick = { visibilizar() }) {
                Icon(imageVector = image, contentDescription = null)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
}

@Composable
fun BtnLogin(btnLoginOnClick: () -> Unit) {
    Button(
        onClick = {btnLoginOnClick()},
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor= primaryContainerLight),//todo cambiar a color contenedor boton
    ) { Text(
        text = stringResource(R.string.btn_login),
        color = onPrimaryContainerLight//todo cambiar a color texto boton
    )
    }
}

@Composable
fun LinkRegistro(navegarRegistro: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.t_sin_cuenta),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.padding(4.dp))
        Text(
            text = stringResource(R.string.t_registrar),
            style = MaterialTheme.typography.titleMedium,
            color = tertiaryContainerLight,
            modifier = Modifier.clickable {navegarRegistro()}
        )
    }
}

@Composable
fun ErrorEmail(email : String, intentosLogin: Int, emailValido: Boolean) {
    if(intentosLogin>0){
        if(email.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight //todo cambiar a color error
                )
            }
        }else if(!emailValido){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_email_invalido),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight //todo cambiar a color error
                )
            }
        }
    }
}

@Composable
fun ErrorPassword(password : String,intentosLogin: Int, passwordValida: Boolean) {
    if(intentosLogin>0){
        if(password.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight //todo cambiar a color error
                )
            }
        }else if(!passwordValida){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_password_invalida),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight //todo cambiar a color error
                )
            }
        }
    }
}