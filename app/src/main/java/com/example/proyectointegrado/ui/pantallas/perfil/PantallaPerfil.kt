package com.example.proyectointegrado.ui.pantallas.perfil

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.proyectointegrado.R
import com.example.proyectointegrado.ui.componentes.Carga
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.example.proyectointegrado.ui.componentes.ImageDialog
import com.example.proyectointegrado.ui.theme.onPrimaryContainerLight
import com.example.proyectointegrado.ui.theme.primaryContainerLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    navegarSolicitudes: () -> Unit,
    navegarArtistas: () -> Unit,
    perfilId: String,
    navegarChat: (String) -> Unit,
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
                    IconButton(onClick = {
                        if(!estado.esDueño){
                            navegarArtistas()
                        }else if (!estado.editando){
                            navegarSolicitudes()
                        }else{viewModel.editarPerfil()} }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás"
                        )
                    }
                }
            )
        },
    ) { paddingValues ->

        if(estado.cargando){
            Carga()
        }else if(estado.usuario==null){
            Text(text = "problema al cargar el usuario")
        }else{
            CuerpoDueño(paddingValues,estado,viewModel,navegarChat)
        }
        if (estado.mostrarFormularioSolicitud) {
            estado.usuario?.let { FormularioSolicitud (viewModel, it.nombreUsuario) }
        }

    }
}
@Composable
fun CuerpoDueño(
    paddingValues: PaddingValues,
    estado: PerfilEstado,
    viewModel: PerfilViewModel,
    navegarChat: (String) -> Unit
) {

    val imageLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            uri?.let { viewModel.subirImagenYActualizarLista(it) }
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (estado.editando) {
            ColumnEditando(estado,viewModel)
            BtnGuardar { viewModel.guardarDatosUsuario() }
        }else{
            PerfilHeader(
                estado= estado,
                onEditClick = { viewModel.editarPerfil() },
                onCreateChat = {viewModel.crearChatConArtista(estado.usuario!!.id,navegarChat)},
                onEnviarSolicitud = { viewModel.abrirFormularioSolicitud(estado.usuario!!.id) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            if(estado.usuario?.esArtista == true){
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GaleriaImagenes(
                        imagenes = estado.usuario.datosExtras["imagenes"] as? List<String>,
                        onImagenSeleccionada = { viewModel.seleccionarImagen(it) }
                    )
                    ImageDialog(
                        esdueño = estado.esDueño,
                        imagenUrl = estado.imagenSeleccionada,
                        onCerrar = { viewModel.cerrarDialogoImagen() },
                        onEliminar = { estado.imagenSeleccionada?.let { viewModel.eliminarImagen(it) } }
                    )
                    if(estado.esDueño){
                        Button(onClick = { imageLauncher.launch("image/*") }) {
                            Text(text = "Añadir imagen")
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun PerfilHeader(
    estado:PerfilEstado,
    onEditClick: () -> Unit,
    onCreateChat:() -> Unit,
    onEnviarSolicitud: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(IntrinsicSize.Min), // Esto permite que ambas columnas se alineen en altura
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(4f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = estado.imagenTemporal?.toString() ?: estado.usuario?.datosExtras?.get("fotoPerfil") as? String,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(125.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .weight(6f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = estado.usuario?.nombre ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = estado.usuario?.nombreUsuario ?: "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = estado.usuario?.datosExtras?.get("bio") as? String ?: "Biografía vacía",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (estado.usuario?.esArtista == true) {
                    val openBrowserLauncher =
                        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }

                    val link = estado.usuario.datosExtras["link"] as? String ?: "No hay link"

                    if (link != "No hay link") {
                        Text(
                            text = link,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                                openBrowserLauncher.launch(intent)
                            }
                        )
                    }else{
                        Text(
                            text = "No hay link",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row {
                        Text(
                            text = "${estado.usuario.precioMin ?: ""}€",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "- ${estado.usuario.precioMax ?: ""}€",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (estado.esDueño) {
            Button(onClick = onEditClick) {
                Text(text = "Editar Perfil")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp), // Espaciado más flexible
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCreateChat,
                    modifier = Modifier.weight(1f) // Hace que cada botón ocupe el mismo espacio
                ) {
                    Text(text = "Abrir Chat")
                }
                Button(
                    onClick = onEnviarSolicitud,
                    modifier = Modifier.weight(1f) // Ambos botones tendrán el mismo ancho
                ) {
                    Text(text = "Enviar Solicitud")
                }
            }
        }
    }
}


@Composable
fun GaleriaImagenes(imagenes: List<String>?, onImagenSeleccionada: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        if (imagenes.isNullOrEmpty()) {
            Text(
                text = "Aún no hay fotos de su trabajo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(imagenes) { imagenUrl ->
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = imagenUrl,
                            contentDescription = "Imagen de galería",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxSize()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onImagenSeleccionada(imagenUrl) }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun BtnGuardar(btnGuardarOnClick: () -> Unit) {
    Button(
        onClick = {btnGuardarOnClick()},
        modifier = Modifier
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor= primaryContainerLight),
    ) { Text(
        text = stringResource(R.string.btn_Guardar),
        color = onPrimaryContainerLight
    )
    }
}

@Composable
fun ColumnEditando(
    estado: PerfilEstado,
    viewModel: PerfilViewModel
) {
    val perfilLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            uri?.let { viewModel.onImageChange(it) }
        }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(125.dp)
                .clip(CircleShape)
                .clickable { perfilLauncher.launch("image/*") }
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
        ) {
            AsyncImage(
                model = estado.imagenTemporal?.toString()
                    ?: estado.usuario?.datosExtras?.get("fotoPerfil") as? String,
                contentDescription = "Foto de perfil",
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(text = "Haz clic en la imagen para editar", style = MaterialTheme.typography.bodySmall)
        TextField(
            value = estado.usuario?.nombreUsuario ?: "Usuario desconocido",
            onValueChange = { viewModel.onUserChange(it) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.titleLarge,
            label = { Text(text = "Nombre de usuario") }
        )

        TextField(
            value = estado.usuario?.datosExtras?.get("bio") as? String ?: "Biografía vacía",
            onValueChange = { viewModel.onBioChange(it) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge,
            label = { Text(text = "Biografía") }
        )

        if (estado.usuario?.esArtista == true) {
            TextField(
                value = estado.usuario.datosExtras["link"] as? String ?: "",
                onValueChange = { viewModel.onLinkChange(it) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge,
                label = { Text(text = "Link a portfolio") }
            )

            // 🔹 Mostrar y editar los tags
            Text(text = "Tags", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp), // Limitar la altura máxima para evitar el error
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(estado.usuario?.tags ?: emptyList()) { tag ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(tag, style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { viewModel.onRemoveTag(tag) }) {
                            Icon(Icons.Default.Close, contentDescription = "Eliminar tag")
                        }
                    }
                }
            }

            var nuevoTag by remember { mutableStateOf("") }
            TextField(
                value = nuevoTag,
                onValueChange = { nuevoTag = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Añadir tag") },
                trailingIcon = {
                    IconButton(onClick = {
                        if (nuevoTag.isNotBlank()) {
                            viewModel.onAddTag(nuevoTag)
                            nuevoTag = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar tag")
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = estado.usuario.precioMin.toString(),
                    onValueChange = {
                        it.toFloatOrNull()?.let { valor -> viewModel.onPrecioMinChange(valor) }
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text(text = "Precio mínimo") }
                )

                TextField(
                    value = estado.usuario.precioMax.toString(),
                    onValueChange = {
                        it.toFloatOrNull()?.let { valor -> viewModel.onPrecioMaxChange(valor) }
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text(text = "Precio máximo") }
                )
            }
        }
    }
}

@Composable
fun FormularioSolicitud(viewModel: PerfilViewModel,nombre:String) {
    var descripcion by remember { mutableStateOf("") }
    var presupuesto by remember { mutableStateOf("") }
    var errorArtista by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { viewModel.cerrarFormulario() }) {
        Card(
            modifier = Modifier.padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nueva Solicitud", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {},
                    label = { Text("Nombre de usuario del artista") }
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción del trabajo") }
                )

                OutlinedTextField(
                    value = presupuesto,
                    onValueChange = { presupuesto = it },
                    label = { Text("Presupuesto estimado (€)") },
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
                )

                errorArtista?.let {
                    Text(text = it, color = Color.Red, fontSize = 14.sp)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { viewModel.cerrarFormulario() }) {
                        Text("Cancelar")
                    }
                    Button(onClick = {
                        viewModel.obtenerIdArtistaYEnviarSolicitud(nombre, descripcion, presupuesto.toFloatOrNull() ?: 0f) { error ->
                            errorArtista = error
                        }
                    }) {
                        Text("Enviar")
                    }
                }
            }
        }
    }
}




