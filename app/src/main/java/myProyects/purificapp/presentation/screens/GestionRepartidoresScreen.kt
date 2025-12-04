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
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.GestionRepartidoresViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionRepartidoresScreen(
    navController: NavController,
    viewModel: GestionRepartidoresViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val repartidores by viewModel.repartidores.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }
    var repartidorAEliminar by remember { mutableStateOf<Repartidor?>(null) }
    val usuariosMap by viewModel.usuariosMap.collectAsState()

    // Función para obtener usuario
    val obtenerUsuario: (Int) -> Usuario? = { usuarioId ->
        usuariosMap[usuarioId]
    }

    // Cargar repartidores
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarRepartidores(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Repartidores") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("agregar_repartidor") }
            ) {
                Icon(Icons.Default.Add, "Agregar repartidor")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (repartidores.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.DirectionsCar,
                        null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No hay repartidores registrados", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { navController.navigate("agregar_repartidor") }) {
                        Icon(Icons.Default.Add, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agregar repartidor")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Total de repartidores",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${repartidores.size}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "Disponibles",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${repartidores.count { it.disponible }}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                items(repartidores) { repartidor ->
                    RepartidorCard(
                        repartidor = repartidor,
                        obtenerUsuario = obtenerUsuario,
                        onEditar = { rep ->
                            navController.navigate(
                                "editar_repartidor/${rep.id}/${rep.usuarioId}"
                            )
                        },
                        onEliminar = { rep ->
                            repartidorAEliminar = rep
                            mostrarDialogoEliminar = true
                        }
                    )
                }
            }

            // Diálogo de confirmación
            if (mostrarDialogoEliminar && repartidorAEliminar != null) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoEliminar = false },
                    title = { Text("Eliminar Repartidor") },
                    text = {
                        Text("¿Estás seguro de eliminar a ${obtenerUsuario(repartidorAEliminar!!.usuarioId)?.nombre}?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.eliminarRepartidor(repartidorAEliminar!!.id)
                                mostrarDialogoEliminar = false
                                repartidorAEliminar = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            mostrarDialogoEliminar = false
                            repartidorAEliminar = null
                        }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RepartidorCard(
    repartidor: Repartidor,
    obtenerUsuario: (Int) -> Usuario?,
    onEditar: (Repartidor) -> Unit,    // NUEVO
    onEliminar: (Repartidor) -> Unit    // NUEVO
) {
    // USAR FUNCIÓN EN LUGAR DE MockData
    val usuario = obtenerUsuario(repartidor.usuarioId)

    // Esto es opcional - puedes comentarlo si no lo necesitas mostrar
    // Para obtener pedidos activos del repartidor, necesitarías cargarlos en el ViewModel
    // val pedidosActivos = viewModel.obtenerPedidosActivos(repartidor.usuarioId)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DirectionsCar,
                        null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            usuario?.nombre ?: "Repartidor ${repartidor.id}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            usuario?.telefono ?: "N/A",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Surface(
                    color = if (repartidor.disponible)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (repartidor.disponible) "Disponible" else "Ocupado",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (repartidor.disponible)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Zona asignada",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        repartidor.zonaAsignada,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Entregas completadas",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "${repartidor.pedidosCompletados}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Botones de acción
            Row {
                IconButton(onClick = { onEditar(repartidor) }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onEliminar(repartidor) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // OPCIONAL: Mostrar pedidos activos
            // Si quieres mostrar esto, necesitas agregarlo al ViewModel
            /*
            if (pedidosActivos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalShipping,
                            null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "${pedidosActivos.size} pedido${if (pedidosActivos.size != 1) "s" else ""} en proceso",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            */
        }
    }
}