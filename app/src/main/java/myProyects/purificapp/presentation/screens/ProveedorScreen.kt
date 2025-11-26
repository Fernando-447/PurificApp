package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.ProveedorViewModel
import myProyects.purificapp.presentation.viewmodels.ProveedorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedorScreen(
    navController: NavController,
    viewModel: ProveedorViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val uiState by viewModel.uiState.collectAsState()
    val purificadora by viewModel.purificadora.collectAsState()
    val pedidosPendientes by viewModel.pedidosPendientes.collectAsState()
    val repartidoresDisponibles by viewModel.repartidoresDisponibles.collectAsState()

    // Cargar datos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDatos(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel del Proveedor") },
                actions = {
                    IconButton(onClick = { navController.navigate("gestion_productos") }) {
                        Icon(Icons.Default.Inventory, "Productos")
                    }

                    IconButton(onClick = { navController.navigate("estadisticas") }) {
                        Icon(Icons.Default.BarChart, "Estadísticas")
                    }

                    IconButton(onClick = { navController.navigate("gestion_repartidores") }) {
                        Icon(Icons.Default.DirectionsCar, "Repartidores")
                    }
                    IconButton(onClick = { navController.navigate("perfil") }) {
                        Icon(Icons.Default.Person, "Perfil")
                    }
                    IconButton(onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Salir")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is ProveedorUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ProveedorUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as ProveedorUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is ProveedorUiState.Success -> {
                if (pedidosPendientes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No hay pedidos pendientes",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Los nuevos pedidos aparecerán aquí",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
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
                        // Tarjeta de estadísticas
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "Pedidos pendientes",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "${pedidosPendientes.size} pedido${if (pedidosPendientes.size != 1) "s" else ""} esperando asignación",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                            )
                                        }
                                        Icon(
                                            Icons.Default.Assignment,
                                            null,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "Repartidores disponibles:",
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            "${repartidoresDisponibles.size}",
                                            fontWeight = FontWeight.Bold,
                                            color = if (repartidoresDisponibles.isEmpty())
                                                MaterialTheme.colorScheme.error
                                            else
                                                MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        items(pedidosPendientes) { pedido ->
                            PedidoProveedorCard(
                                pedido = pedido,
                                onAsignar = { repartidorId ->
                                    viewModel.asignarRepartidor(pedido.id, repartidorId)
                                },
                                onVerDetalle = {
                                    navController.navigate("detalle_pedido/${pedido.id}")
                                },
                                repartidoresDisponibles = repartidoresDisponibles,
                                obtenerUsuario = { id -> viewModel.obtenerUsuario(id) },
                                obtenerDireccion = { id -> viewModel.obtenerDireccion(id) },
                                obtenerDetalles = { id -> viewModel.obtenerDetalles(id) },
                                contarPedidosActivos = { repartidorId -> viewModel.contarPedidosActivosRepartidor(repartidorId) } // ✅ AGREGAR
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PedidoProveedorCard(
    pedido: Pedido,
    onAsignar: (Int) -> Unit,
    onVerDetalle: () -> Unit,
    repartidoresDisponibles: List<Repartidor>,
    obtenerUsuario: (Int) -> Usuario?,
    obtenerDireccion: (Int) -> Direccion?,
    obtenerDetalles: (Int) -> List<DetallePedido>,
    contarPedidosActivos: (Int) -> Int
) {

    val cliente = obtenerUsuario(pedido.clienteId)
    val direccion = obtenerDireccion(pedido.direccionId)
    val detalles = obtenerDetalles(pedido.id)
    val cantidadTotal = detalles.sumOf { it.cantidad }

    var showAsignarDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pedido #${pedido.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Chip(text = pedido.estado)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Cliente: ${cliente?.nombre ?: "Cargando..."}",
                fontSize = 14.sp
            )

            Text(
                "$cantidadTotal garrafón${if (cantidadTotal != 1) "es" else ""} - $${"%.2f".format(pedido.total)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            direccion?.let {
                Text(
                    text = "Entrega: ${it.colonia}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Text(
                text = pedido.fechaPedido,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAsignarDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Asignar")
                }
                OutlinedButton(
                    onClick = onVerDetalle,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Detalles")
                }
            }
        }
    }

    // Diálogo para asignar repartidor
    if (showAsignarDialog) {
        AlertDialog(
            onDismissRequest = { showAsignarDialog = false },
            icon = {
                Icon(
                    Icons.Default.LocalShipping,
                    null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Asignar Repartidor") },
            text = {
                Column {
                    Text(
                        "Pedido #${pedido.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (repartidoresDisponibles.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "No hay repartidores disponibles",
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    } else {
                        Text(
                            "Selecciona un repartidor:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        repartidoresDisponibles.forEach { repartidor ->
                            val usuario = obtenerUsuario(repartidor.usuarioId)

                            val pedidosActivos = contarPedidosActivos(repartidor.usuarioId)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    onAsignar(repartidor.usuarioId)
                                    showAsignarDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.DirectionsCar,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            usuario?.nombre ?: "Repartidor ${repartidor.id}",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Zona: ${repartidor.zonaAsignada}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                        Text(
                                            "${repartidor.pedidosCompletados} entregas completadas",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        Icons.Default.ArrowForward,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAsignarDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun Chip(text: String) {
    Surface(
        color = when (text) {
            "Pendiente" -> MaterialTheme.colorScheme.tertiaryContainer
            "En proceso" -> MaterialTheme.colorScheme.primaryContainer
            "Entregado" -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 12.sp,
            color = when (text) {
                "Pendiente" -> MaterialTheme.colorScheme.onTertiaryContainer
                "En proceso" -> MaterialTheme.colorScheme.onPrimaryContainer
                "Entregado" -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}