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
import androidx.compose.ui.text.font.FontStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.RepartidorViewModel
import myProyects.purificapp.presentation.viewmodels.RepartidorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepartidorScreen(
    navController: NavController,
    viewModel: RepartidorViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val uiState by viewModel.uiState.collectAsState()
    val pedidosAsignados by viewModel.pedidosAsignados.collectAsState()
    val repartidor by viewModel.repartidor.collectAsState()

    // Cargar datos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDatos(it.id)
        }
    }

    // Manejar entrega exitosa
    LaunchedEffect(uiState) {
        if (uiState is RepartidorUiState.PedidoEntregado) {
            delay(1000)
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Entregas") },
                actions = {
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
            is RepartidorUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is RepartidorUiState.Error -> {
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
                            (uiState as RepartidorUiState.Error).message,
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

            is RepartidorUiState.Success,
            is RepartidorUiState.PedidoEntregado -> {

                if (pedidosAsignados.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.LocalShipping,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No tienes entregas pendientes",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Las nuevas entregas aparecerán aquí",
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Cola de entregas",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "${pedidosAsignados.size} pedido${if (pedidosAsignados.size != 1) "s" else ""} pendiente${if (pedidosAsignados.size != 1) "s" else ""}",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Completadas: ${repartidor?.pedidosCompletados ?: 0}",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        // Lista de pedidos
                        items(pedidosAsignados) { pedido ->
                            PedidoEntregaCard(
                                pedido = pedido,
                                onMarcarEntregado = {
                                    viewModel.marcarComoEntregado(
                                        pedido.id,
                                        "Entregado por ${usuario?.nombre}"
                                    )
                                },
                                onVerDetalle = {
                                    navController.navigate("detalle_pedido/${pedido.id}")
                                },
                                obtenerUsuario = { id -> viewModel.obtenerUsuario(id) },
                                obtenerDireccion = { id -> viewModel.obtenerDireccion(id) },
                                obtenerDetalles = { id -> viewModel.obtenerDetalles(id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PedidoEntregaCard(
    pedido: Pedido,
    onMarcarEntregado: () -> Unit,
    onVerDetalle: () -> Unit,
    obtenerUsuario: (Int) -> Usuario?,
    obtenerDireccion: (Int) -> Direccion?,
    obtenerDetalles: (Int) -> List<DetallePedido>
) {

    val cliente = obtenerUsuario(pedido.clienteId)
    val direccion = obtenerDireccion(pedido.direccionId)
    val detalles = obtenerDetalles(pedido.id)
    val cantidadTotal = detalles.sumOf { it.cantidad }

    var showConfirmDialog by remember { mutableStateOf(false) }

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
                Text(
                    text = "Pedido #${pedido.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = pedido.estado,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Cliente
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        cliente?.nombre ?: "Cliente desconocido",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        cliente?.telefono ?: "",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dirección
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        direccion?.calleNumero ?: "Dirección no disponible",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Col. ${direccion?.colonia ?: "N/A"}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    if (!direccion?.referencia.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Ref: ${direccion?.referencia}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontStyle = FontStyle.Italic
                        )
                    }
                    if (pedido.referenciasAdicionales.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            pedido.referenciasAdicionales,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Productos
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "$cantidadTotal garrafón${if (cantidadTotal != 1) "es" else ""}",
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "$${"%.2f".format(pedido.total)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onVerDetalle,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Detalles")
                }
                Button(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Entregar")
                }
            }
        }
    }

    // Diálogo de confirmación
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Confirmar entrega") },
            text = {
                Text("¿Confirmas que el pedido #${pedido.id} ha sido entregado exitosamente al cliente?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarcarEntregado()
                        showConfirmDialog = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}