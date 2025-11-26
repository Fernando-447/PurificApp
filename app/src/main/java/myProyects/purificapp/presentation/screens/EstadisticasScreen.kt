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
import myProyects.purificapp.presentation.viewmodels.EstadisticasViewModel
import myProyects.purificapp.presentation.viewmodels.EstadisticasUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
    navController: NavController,
    viewModel: EstadisticasViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val uiState by viewModel.uiState.collectAsState()
    val estadisticas by viewModel.estadisticas.collectAsState()
    val rendimientoRepartidores by viewModel.rendimientoRepartidores.collectAsState()

    // Cargar estadísticas al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarEstadisticas(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estadísticas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        usuario?.let { viewModel.recargar(it.id) }
                    }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is EstadisticasUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EstadisticasUiState.Error -> {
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
                            (uiState as EstadisticasUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            usuario?.let { viewModel.recargar(it.id) }
                        }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is EstadisticasUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Título
                    item {
                        Text(
                            "Resumen General",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Tarjetas de métricas principales
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ventas totales
                            MetricCard(
                                icon = Icons.Default.AttachMoney,
                                label = "Ventas Totales",
                                value = "$${"%.2f".format(estadisticas?.ventasTotales ?: 0.0)}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.primaryContainer
                            )

                            // Pedidos entregados
                            MetricCard(
                                icon = Icons.Default.CheckCircle,
                                label = "Pedidos Entregados",
                                value = "${estadisticas?.pedidosEntregados ?: 0}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Clientes únicos
                            MetricCard(
                                icon = Icons.Default.People,
                                label = "Clientes Únicos",
                                value = "${estadisticas?.clientesUnicos ?: 0}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
                            )

                            // Promedio por pedido
                            MetricCard(
                                icon = Icons.Default.TrendingUp,
                                label = "Promedio/Pedido",
                                value = "$${"%.2f".format(viewModel.promedioVentasPorPedido())}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    // Estado de pedidos
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Assignment,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Estado de Pedidos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.Schedule,
                                    label = "Pendientes",
                                    value = estadisticas?.pedidosPendientes ?: 0,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.LocalShipping,
                                    label = "En Proceso",
                                    value = estadisticas?.pedidosEnProceso ?: 0,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.Cancel,
                                    label = "Cancelados",
                                    value = estadisticas?.pedidosCancelados ?: 0,
                                    color = MaterialTheme.colorScheme.error
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                // Tasa de conversión
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Tasa de Éxito:",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${"%.1f".format(viewModel.calcularTasaConversion())}%",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Productos más vendidos
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Productos Más Vendidos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (estadisticas?.productosMasVendidos?.isEmpty() == true) {
                                    Text(
                                        "No hay datos de productos vendidos",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                                    )
                                } else {
                                    estadisticas?.productosMasVendidos?.forEach { producto ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.WaterDrop,
                                                    null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(producto.nombre)
                                            }
                                            Text(
                                                "${producto.cantidadVendida} unidades",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Rendimiento de repartidores
                    item {
                        Text(
                            "Rendimiento de Repartidores",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (rendimientoRepartidores.isEmpty()) {
                        item {
                            Card {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No hay repartidores registrados")
                                }
                            }
                        }
                    } else {
                        items(rendimientoRepartidores) { repartidor ->
                            RepartidorEstadisticaCard(repartidor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    backgroundColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun EstadoPedidoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                null,
                modifier = Modifier.size(20.dp),
                tint = color
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label)
        }
        Text(
            "$value",
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun RepartidorEstadisticaCard(
    repartidor: myProyects.purificapp.data.models.RepartidorRendimiento
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.DirectionsCar,
                null,
                modifier = Modifier.size(40.dp),
                tint = if (repartidor.disponible)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    repartidor.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "Zona: ${repartidor.zonaAsignada}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${repartidor.pedidosCompletados}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "completados",
                    fontSize = 12.sp
                )
                Text(
                    "${repartidor.pedidosActivos} activos",
                    fontSize = 11.sp,
                    color = if (repartidor.pedidosActivos > 0)
                        MaterialTheme.colorScheme.tertiary
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}