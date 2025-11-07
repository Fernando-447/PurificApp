// screens/ProveedorScreen.kt
package myProyects.purificapp.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.tooling.preview.Preview
import myProyects.purificapp.data.MockData
import myProyects.purificapp.models.Pedido
import myProyects.purificapp.models.Repartidor

@Preview
@Composable
fun ProveedorScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    ProveedorScreen(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedorScreen(navController: NavController) {
    val pedidos = MockData.obtenerPedidosPendientes()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel del Proveedor") },
                actions = {
                    IconButton(onClick = { navController.navigate("gestion_productos") }) {
                        Icon(Icons.Default.Inventory, "Productos")
                    }
                    IconButton(onClick = { navController.navigate("gestion_repartidores") }) {
                        Icon(Icons.Default.DirectionsCar, "Repartidores")
                    }
                    IconButton(onClick = { navController.navigate("perfil") }) {
                        Icon(Icons.Default.Person, "Perfil")
                    }
                    IconButton(onClick = {
                        MockData.usuarioActual = null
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
        if (pedidos.isEmpty()) {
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
                // ✨ Tarjeta de estadísticas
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
                                        "${pedidos.size} pedido${if (pedidos.size != 1) "s" else ""} esperando asignación",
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

                            val repartidoresDisponibles = MockData.obtenerRepartidoresDisponibles()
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

                items(pedidos) { pedido ->
                    PedidoProveedorCard(
                        pedido = pedido,
                        onVerDetalle = {
                            navController.navigate("detalle_pedido/${pedido.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PedidoProveedorCard(
    pedido: Pedido,
    onVerDetalle: () -> Unit
) {
    val cliente = MockData.usuarios.find { it.id == pedido.clienteId }
    val detalles = MockData.obtenerDetallesPedido(pedido.id)
    val cantidadTotal = detalles.sumOf { it.cantidad }
    val direccion = MockData.direcciones.find { it.id == pedido.direccionId }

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
                "Cliente: ${cliente?.nombre ?: "Desconocido"}",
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

    // ✨ NUEVO: Diálogo para asignar repartidor
    if (showAsignarDialog) {
        AsignarRepartidorDialog(
            pedido = pedido,
            onDismiss = { showAsignarDialog = false },
            onAsignar = { repartidorId ->
                MockData.asignarRepartidor(pedido.id, repartidorId)
                showAsignarDialog = false
            }
        )
    }
}

// ✨ NUEVO: Diálogo para seleccionar repartidor
@Composable
fun AsignarRepartidorDialog(
    pedido: Pedido,
    onDismiss: () -> Unit,
    onAsignar: (Int) -> Unit
) {
    val repartidoresDisponibles = MockData.obtenerRepartidoresDisponibles()

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.LocalShipping,
                null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Asignar Repartidor")
        },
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
                        val usuario = MockData.usuarios.find { it.id == repartidor.usuarioId }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onAsignar(repartidor.usuarioId)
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
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun Chip(text: String) {
    Surface(
        color = when(text) {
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
            color = when(text) {
                "Pendiente" -> MaterialTheme.colorScheme.onTertiaryContainer
                "En proceso" -> MaterialTheme.colorScheme.onPrimaryContainer
                "Entregado" -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}