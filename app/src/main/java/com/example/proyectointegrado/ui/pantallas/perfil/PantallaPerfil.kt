package com.example.proyectointegrado.ui.pantallas.perfil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.Carga
import com.example.proyectointegrado.ui.theme.Purple40
import com.example.proyectointegrado.ui.theme.PurpleGrey80

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    navegarMain: () -> Unit,
    perfilId: String,
) {
    val viewModel: PerfilViewModel = hiltViewModel()
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(perfilId) {
        viewModel.cargarPerfil(perfilId)

    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.p_perfil),
                        maxLines = 1,
                        fontSize = 30.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {navegarMain()}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás"
                        )
                    }
                }
            )
        },
    ) { paddingValues ->

        if(!estado.cargando){
            CuerpoDueño(paddingValues,estado,viewModel)
        }else{ Carga()}

    }
}
@Composable
fun CuerpoDueño(
    paddingValues: PaddingValues,
    estado: PerfilEstado,
    viewModel: PerfilViewModel
) {

    val imageLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            uri?.let { viewModel.onImageChange(it) }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PerfilHeader(
            estado= estado,
            fotoPerfil = estado.usuario?.datosExtras?.get("fotoPerfil") as? String,
            nombreUsuario = estado.usuario?.nombreUsuario ?: "Usuario desconocido",
            onEditClick = { viewModel.editarPerfil() },
            dueño = estado.esDueño,
            enEdicion = estado.editando,
            onNombreChange = { viewModel.onUserChange(it) },
            onImageChange = { imageLauncher.launch("image/*") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        GaleriaImagenes(imagenes = emptyList())
        Spacer(modifier = Modifier.height(16.dp))
        DatosExtras(datos = mapOf("Biografía" to "Aquí irá tu biografía"))
        if (estado.editando) {
            BtnGuardar { viewModel.btnGuardarOnClick() }
        }
    }
}

@Composable
fun PerfilHeader(
    estado:PerfilEstado,
    fotoPerfil: String?,
    nombreUsuario: String,
    dueño: Boolean,
    enEdicion: Boolean,
    onEditClick: () -> Unit,
    onNombreChange: (String) -> Unit,
    onImageChange: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = if(estado.imagenTemporal!= null){estado.imagenTemporal.toString()}
                else {fotoPerfil} ,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
        }
        if (enEdicion) {
            TextButton(onClick = onImageChange) {
                Text(text = "Cambiar foto")
            }
        }
    }

    Spacer(modifier = Modifier.width(16.dp))

    Column {
        if (enEdicion) {
            TextField(
                value = nombreUsuario,
                onValueChange = onNombreChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.titleLarge
            )
        } else {
            Text(
                text = nombreUsuario,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (dueño) {
                TextButton(onClick = onEditClick) {
                    Text(text = "Editar perfil")
                }
            }
        }
    }
}





@Composable
fun GaleriaImagenes(imagenes: List<String>) {
    LazyRow(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(imagenes) { imagenUrl ->
            AsyncImage(
                model = imagenUrl,
                contentDescription = "Imagen de galería",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
fun DatosExtras(datos: Map<String, String>) {
    Column(modifier = Modifier.padding(16.dp)) {
        datos.forEach { (titulo, contenido) ->
            Text(text = titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(text = contenido, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BtnGuardar(btnGuardarOnClick: () -> Unit) {
    Button(
        onClick = {btnGuardarOnClick()},
        modifier = Modifier
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor= Purple40),
    ) { Text(
        text = stringResource(R.string.btn_Guardar),
        color = PurpleGrey80
    )
    }
}
