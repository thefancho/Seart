package com.example.proyectointegrado.ui.pantallas.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.componentes.RegistroDialogo
import com.example.proyectointegrado.ui.componentes.Titulo
import com.example.proyectointegrado.ui.theme.errorLight
import com.example.proyectointegrado.ui.theme.onPrimaryContainerLight
import com.example.proyectointegrado.ui.theme.onSecondaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight
import com.example.proyectointegrado.ui.theme.secondaryContainerLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    navegarSolicitudes: () -> Unit,
    navegarLogin: () -> Unit,
    navegarPerfil: (String) -> Unit,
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
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    CuerpoRegistro(navegarSolicitudes,navegarPerfil)
                }
            }
        }
    }
}



@Composable
fun CuerpoRegistro(
    navegarMain: () -> Unit,
    navegarPerfil: (String) -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val usuario = remember { mutableStateOf("") }
    val nombre = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val checkPassword = remember { mutableStateOf("") }
    val precioMin= remember { mutableStateOf("") }
    val precioMax = remember { mutableStateOf("") }
    val tags = remember { mutableStateListOf<String>() }
    val corutina = rememberCoroutineScope()


    if(estado.cargandoRegistro){
        Carga()
    }else{
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Titulo(stringResource(R.string.T_registro), null)
            Spacer(Modifier.padding(16.dp))
            CampoUsuario(usuario,estado.intentoRegistro,estado.errorMessage)
            Spacer(Modifier.padding(16.dp))
            CampoNombre(nombre,estado.intentoRegistro)
            Spacer(Modifier.padding(16.dp))
            CampoEmail(email,estado.intentoRegistro,estado.errorMessage)
            Spacer(Modifier.padding(16.dp))
            CampoPassword(password,estado.intentoRegistro,estado.errorMessage)
            Spacer(Modifier.padding(16.dp))
            CampoCheckPassword(checkPassword,estado.intentoRegistro,estado.errorMessage)
            Spacer(Modifier.padding(16.dp))
            SwArtista(estado.esArtista) { viewModel.SwArtistaOnClick() }
            Spacer(Modifier.padding(16.dp))
            if (estado.esArtista) {
                CampoRangoPrecios(precioMin,precioMax,estado.intentoRegistro,estado.errorMessage)
                Spacer(Modifier.padding(16.dp))
                CampoTags(
                    tags,
                    { tag -> tags.add(tag) },
                    { tag -> tags.remove(tag) },
                    estado.intentoRegistro,
                    estado.errorMessage
                )
                Spacer(Modifier.padding(16.dp))
                BtnRegistrar {
                    corutina.launch {
                        viewModel.btnRegistrarOnClick(
                            usuario.value,
                            nombre.value,
                            email.value.trim(),
                            password.value,
                            checkPassword.value,
                            precioMin.value,
                            precioMax.value,
                            tags
                        )
                    }
                }
            }else{
                BtnRegistrar{
                    corutina.launch {
                        viewModel.btnRegistrarOnClick(
                            usuario.value,
                            nombre.value,
                            email.value.trim(),
                            password.value,
                            checkPassword.value,
                            null,
                            null,
                            null
                        )
                    }
                }
            }
        }
    }
    if(estado.errorMessage!=null){
        if(estado.errorMessage== R.string.error_correcto){
            RegistroDialogo(
                onDismiss = null,
                onAccept = { viewModel.navegarPerfil(navegarPerfil) },
            ) {viewModel.navegarMain(navegarMain)}
        }
    }
}



@Composable
fun CampoUsuario(usuario: MutableState<String>,intentosRegistro: Int, errorMessage: Int?) {
    TextField(
        value = usuario.value, onValueChange = {usuario.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_usuario)) },
        singleLine = true
    )
    if(intentosRegistro>0){
        if(usuario.value.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }else if(errorMessage==R.string.error_usuario_ocupado) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(errorMessage),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }

    }
}

@Composable
fun CampoNombre(nombre: MutableState<String>,intentosRegistro: Int) {
    TextField(
        value = nombre.value, onValueChange = {nombre.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_nombre)) },
        singleLine = true
    )
    if(intentosRegistro>0) {
        if (nombre.value.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }
    }

}

@Composable
fun CampoEmail(email: MutableState<String>,intentosRegistro: Int, errorMessage: Int?) {
    TextField(
        value = email.value, onValueChange = {email.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_email)) },
        singleLine = true
    )
    if(intentosRegistro>0){
        if(email.value.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }else if(errorMessage==R.string.error_usuario_ya_existe) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(errorMessage),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }

    }
}

@Composable
fun CampoPassword(password: MutableState<String>,intentosRegistro: Int, errorMessage: Int?) {
    TextField(
        value = password.value, onValueChange = {password.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_password)) },
        singleLine = true
    )
    if(intentosRegistro>0){
        if(password.value.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }else if(errorMessage==R.string.error_password_invalida) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(errorMessage),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }

    }
}

@Composable
fun CampoCheckPassword(checkPassword: MutableState<String>,intentosRegistro: Int, errorMessage: Int?) {
    TextField(
        value = checkPassword.value, onValueChange = {checkPassword.value=it},
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.ph_check_password)) },
        singleLine = true
    )
    if(intentosRegistro>0){
        if(checkPassword.value.isEmpty()){
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.error_vacio),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }else if(errorMessage==R.string.error_password_no_coincide) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(errorMessage),
                    style = MaterialTheme.typography.titleMedium,
                    color = errorLight
                )
            }
        }

    }
}

@Composable
fun BtnRegistrar(btnRegistrarOnClick: () -> Unit) {
    Button(
        onClick = {btnRegistrarOnClick()},
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor= secondaryContainerLight),
    ) { Text(
        text = stringResource(R.string.btn_Registrar),
        color = onSecondaryContainerLight
    )
    }
}

@Composable
fun SwArtista(esArtista: Boolean,onCheckedChange: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "¿Eres Artista?",
            color = onPrimaryContainerLight
        )
        Spacer(Modifier.padding(16.dp))
        Switch(
            checked = esArtista,
            onCheckedChange = { onCheckedChange() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = primaryContainerLight
            ),
            thumbContent = {
                if (esArtista) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Activado",
                        tint = onPrimaryContainerLight
                    )
                }
            }
        )

    }
}

@Composable
fun CampoRangoPrecios(precioMin: MutableState<String>, precioMax: MutableState<String>,intentosRegistro: Int, errorMessage: Int?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TextField(
            value = precioMin.value,
            onValueChange = { precioMin.value = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Precio mínimo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if(intentosRegistro>0){
            if(precioMin.value.isEmpty()){
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.error_vacio),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }else if(errorMessage==R.string.error_precio_no_numerico) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }else if(errorMessage==R.string.error_precio_invalido) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }
        }
        Spacer(modifier = Modifier.padding(8.dp))
        TextField(
            value = precioMax.value,
            onValueChange = { precioMax.value = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Precio máximo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if(intentosRegistro>0){
            if(precioMin.value.isEmpty()){
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.error_vacio),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }else if(errorMessage==R.string.error_precio_no_numerico) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }else if(errorMessage==R.string.error_precio_invalido) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }
        }
    }
}

@Composable
fun CampoTags(tags: List<String>, onTagAdded: (String) -> Unit, onTagRemoved: (String) -> Unit, intentosRegistro: Int, errorMessage: Int?) {
    val nuevoTag = remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nuevoTag.value,
            onValueChange = { nuevoTag.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Añada al menos tres etiquetas") },
            singleLine = true
        )
        if(intentosRegistro>0){
            if(errorMessage==R.string.error_tags_insuficientes) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.titleMedium,
                        color = errorLight
                    )
                }
            }

        }
        Button(
            onClick = {
                if (nuevoTag.value.isNotBlank()) {
                    onTagAdded(nuevoTag.value)
                    nuevoTag.value = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Agregar")
        }

        Spacer(modifier = Modifier.padding(8.dp))

        Column {
            tags.forEach { tag ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = tag, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onTagRemoved(tag) }) {
                        Icon(Icons.Default.Close, contentDescription = "Eliminar etiqueta")
                    }
                }
            }
        }
    }
}
