package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.presentation.viewmodels.DireccionViewModel
import myProyects.purificapp.presentation.viewmodels.DireccionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisDireccionesScreen(
    navController: NavController,
    viewModel: DireccionViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val uiState by viewModel.uiState.collectAsState()
    val direcciones by viewModel.direcciones.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<Direccion?>(null) }

    // Cargar direcciones al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDirecciones(it.id)
        }
    }

    // Manejar eliminación exitosa
    LaunchedEffect(uiState) {
        if (uiState is DireccionUiState.Deleted) {
            delay(500)
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Direcciones") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("agregar_direccion") }
            ) {
                Icon(Icons.Default.Add, "Agregar dirección")
            }
        }
    ) { padding ->
        when {
            uiState is DireccionUiState.Loading && direcciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            direcciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.LocationOff,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No tienes direcciones guardadas", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { navController.navigate("agregar_direccion") }) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agregar dirección")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(direcciones) { direccion ->
                        DireccionCard(
                            direccion = direccion,
                            onEdit = {
                                navController.navigate("editar_direccion/${direccion.id}")
                            },
                            onDelete = {
                                showDeleteDialog = direccion
                            },
                            onSetPrincipal = {
                                usuario?.let {
                                    viewModel.marcarComoPrincipal(direccion.id, it.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    showDeleteDialog?.let { direccion ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Eliminar Dirección") },
            text = {
                Text("¿Estás seguro de eliminar esta dirección?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarDireccion(direccion)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun DireccionCard(
    direccion: Direccion,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetPrincipal: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = if (direccion.esPrincipal) 6.dp else 2.dp),
        colors = if (direccion.esPrincipal) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        } else CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (direccion.esPrincipal) Icons.Default.Star else Icons.Default.LocationOn,
                        null,
                        tint = if (direccion.esPrincipal)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (direccion.esPrincipal) "Principal" else "Secundaria",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (direccion.esPrincipal)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                direccion.calleNumero,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Col. ${direccion.colonia}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                "${direccion.ciudad}, CP ${direccion.codigoPostal}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            if (direccion.referencia.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Ref: ${direccion.referencia}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    fontStyle = FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!direccion.esPrincipal) {
                    OutlinedButton(
                        onClick = onSetPrincipal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Star, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Principal", fontSize = 12.sp)
                    }
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar", fontSize = 12.sp)
                }
            }
        }
    }
}