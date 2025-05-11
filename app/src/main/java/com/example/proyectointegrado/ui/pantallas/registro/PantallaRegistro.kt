package com.example.proyectointegrado.ui.pantallas.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.theme.ProyectoIntegradoTheme
import com.example.proyectointegrado.ui.theme.Purple40
import com.example.proyectointegrado.ui.theme.PurpleGrey40
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    navegarMain: () -> Unit,
    navegarLogin: () -> Unit
){
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.p_registro),
                        maxLines = 1,
                        fontSize = 30.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {navegarLogin()}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atras"
                        )
                    }
                }
            )
        },
    ) {
        Spacer(Modifier.padding(it))
        CuerpoRegistro(navegarMain)
        Spacer(Modifier.padding(it))
    }
}



@Composable
fun CuerpoRegistro(
    navegarMain: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val nombre = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val checkPassword = remember { mutableStateOf("") }
    val corutina = rememberCoroutineScope()


    if(estado.cargandoRegistro){
        Carga()
    }else{
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            Titulo(stringResource(R.string.T_registro),null)
            Spacer(Modifier.padding(16.dp))
            CampoNombre(nombre)
            Spacer(Modifier.padding(16.dp))
            CampoEmail(email)
            Spacer(Modifier.padding(16.dp))
            CampoPassword(password)
            Spacer(Modifier.padding(16.dp))
            CampoCheckPassword(checkPassword)
            Spacer(Modifier.padding(16.dp))
            BtnRegistrar {
                corutina.launch {
                    viewModel.btnRegistrarOnClick(nombre.value,email.value.trim(),password.value,checkPassword.value)}
            }

        }
    }
    if(estado.errorMessage!=null){
        if(estado.errorMessage!= R.string.error_correcto){
            //todo ErrorDialogo(modifier = Modifier, estado.errorMessage!!
            //){viewModel.hideErrorDialog()}
        }else {
            viewModel.navegar(navegarMain)
        }
    }
}



@Composable
fun CampoNombre(nombre: MutableState<String>) {
    TextField(
        value = nombre.value, onValueChange = {nombre.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_nombre)) },
        singleLine = true
    )
}

@Composable
fun CampoEmail(email: MutableState<String>) {
    TextField(
        value = email.value, onValueChange = {email.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_email)) },
        singleLine = true
    )
}

@Composable
fun CampoPassword(password: MutableState<String>) {
    TextField(
        value = password.value, onValueChange = {password.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_password)) },
        singleLine = true
    )
}

@Composable
fun CampoCheckPassword(checkPassword: MutableState<String>) {
    TextField(
        value = checkPassword.value, onValueChange = {checkPassword.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_check_password)) },
        singleLine = true
    )
}

@Composable
fun BtnRegistrar(btnRegistrarOnClick: () -> Unit) {
    Button(
        onClick = {btnRegistrarOnClick()},
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor= Purple40),
    ) { Text(
        text = stringResource(R.string.btn_Registrar),
        color = PurpleGrey40
    )
    }
}

@Preview
@Composable
fun RegistroPreview() {
    ProyectoIntegradoTheme() {
        PantallaRegistro({},{})
    }
}