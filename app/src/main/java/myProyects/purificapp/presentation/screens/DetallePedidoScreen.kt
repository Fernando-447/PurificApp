package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.presentation.viewmodels.CancelacionResult
import myProyects.purificapp.presentation.viewmodels.DetallePedidoViewModel
import myProyects.purificapp.presentation.viewmodels.DetallePedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePedidoScreen(
    navController: NavController,
    pedidoId: Int,
    viewModel: DetallePedidoViewModel = viewModel(),
    authRepository: AuthRepository = AuthRepository()
) {
    // Observar estados del ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val pedido by viewModel.pedido.collectAsState()
    val direccion by viewModel.direccion.collectAsState()
    val detalles by viewModel.detalles.collectAsState()
    val historial by viewModel.historial.collectAsState()

    // Estados para cancelación
    val cancelando by viewModel.cancelando.collectAsState()
    val resultadoCancelacion by viewModel.resultadoCancelacion.collectAsState()

    // Estados para el diálogo de cancelación
    var showCancelarDialog by remember { mutableStateOf(false) }
    var motivoCancelacion by remember { mutableStateOf("") }

    // Snackbar para mostrar mensajes
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Observar resultado de cancelación
    LaunchedEffect(resultadoCancelacion) {
        resultadoCancelacion?.let { resultado ->
            when (resultado) {
                is CancelacionResult.Success -> {
                    showCancelarDialog = false
                    snackbarHostState.showSnackbar(
                        message = resultado.mensaje,
                        duration = SnackbarDuration.Short
                    )
                    viewModel.resetResultadoCancelacion()
                }
                is CancelacionResult.Error -> {
                    snackbarHostState.showSnackbar(
                        message = resultado.mensaje,
                        duration = SnackbarDuration.Long
                    )
                    viewModel.resetResultadoCancelacion()
                }
            }
        }
    }

    // Obtener usuario actual
    val usuario = authRepository.getCurrentUser()

    // Cargar datos al iniciar
    LaunchedEffect(pedidoId) {
        viewModel.cargarPedido(pedidoId)
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Pedido") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is DetallePedidoUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DetallePedidoUiState.Error -> {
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
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as DetallePedidoUiState.Error).message,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar(pedidoId) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is DetallePedidoUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Estado del pedido
                    pedido?.let { p ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when (p.estado) {
                                    "Pendiente" -> MaterialTheme.colorScheme.tertiaryContainer
                                    "En proceso" -> MaterialTheme.colorScheme.primaryContainer
                                    "Entregado" -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Pedido #${p.id}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        p.fechaPedido,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (p.estado) {
                                                "Pendiente" -> Icons.Default.Schedule
                                                "En proceso" -> Icons.Default.LocalShipping
                                                "Entregado" -> Icons.Default.CheckCircle
                                                else -> Icons.Default.Info
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            p.estado,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Información del cliente (usuario actual)
                    usuario?.let { u ->
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Person,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Información del Cliente",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                InfoRow1("Nombre", u.nombre)
                                Spacer(modifier = Modifier.height(8.dp))
                                InfoRow1("Teléfono", u.telefono)
                                Spacer(modifier = Modifier.height(8.dp))
                                InfoRow1("Email", u.email)
                            }
                        }
                    }

                    // Dirección de entrega
                    direccion?.let { dir ->
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Dirección de Entrega",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    dir.calleNumero,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text("Col. ${dir.colonia}")
                                Text("${dir.ciudad}, CP ${dir.codigoPostal}")

                                if (dir.referencia.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Referencias:",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        dir.referencia,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }

                                pedido?.let { p ->
                                    if (p.referenciasAdicionales.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Referencias adicionales:",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            p.referenciasAdicionales,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Productos del pedido
                    if (detalles.isNotEmpty()) {
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.WaterDrop,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Productos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                detalles.forEach { detalle ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                viewModel.obtenerNombreProducto(detalle.productoId),
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                "Cantidad: ${detalle.cantidad} x $${detalle.precioUnitario}",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                        Text(
                                            "$${"%.2f".format(detalle.subTotal)}",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (detalle != detalles.last()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(thickness = 2.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                pedido?.let { p ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "TOTAL",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "$${"%.2f".format(p.total)}",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Historial de cambios (si hay)
                    if (historial.isNotEmpty()) {
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.History,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Historial de Estados",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                historial.forEach { cambio ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = when (cambio.estadoNuevo) {
                                                "Pendiente" -> Icons.Default.Schedule
                                                "En proceso" -> Icons.Default.LocalShipping
                                                "Entregado" -> Icons.Default.CheckCircle
                                                "Cancelado" -> Icons.Default.Cancel
                                                else -> Icons.Default.Circle
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                cambio.estadoNuevo,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (cambio.observaciones.isNotEmpty()) {
                                                Text(
                                                    cambio.observaciones,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.7f
                                                    )
                                                )
                                            }
                                            Text(
                                                cambio.fechaCambio,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                    if (cambio != historial.last()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }

                    // ============================================
                    // BOTÓN DE CANCELAR PEDIDO
                    // ============================================
                    pedido?.let { p ->
                        // Solo mostrar si el pedido está en estado cancelable
                        if (p.estado in listOf("Pendiente", "En proceso")) {
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = { showCancelarDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.Cancel, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Cancelar Pedido")
                            }
                        }
                    }

                    // Tiempo estimado (solo si no está entregado)
                    pedido?.let { p ->
                        if (p.estado != "Entregado") {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Schedule, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Tiempo estimado: ${p.tiempoEspera} minutos",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ============================================
        // DIÁLOGO DE CANCELACIÓN
        // ============================================
        if (showCancelarDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!cancelando) {
                        showCancelarDialog = false
                    }
                },
                title = { Text("¿Cancelar pedido #${pedido?.id}?") },
                text = {
                    Column {
                        Text(
                            "Esta acción no se puede deshacer. El stock de los productos se restaurará automáticamente.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = motivoCancelacion,
                            onValueChange = { motivoCancelacion = it },
                            label = { Text("Motivo de cancelación") },
                            placeholder = { Text("Ej: Cambié de opinión, Error en el pedido, etc.") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !cancelando,
                            singleLine = false,
                            maxLines = 3,
                            minLines = 2
                        )

                        if (motivoCancelacion.isEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "El motivo es opcional pero recomendado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            pedido?.let { p ->
                                viewModel.cancelarPedido(
                                    pedidoId = p.id,
                                    motivo = motivoCancelacion.ifEmpty { "Sin motivo especificado" }
                                )
                            }
                        },
                        enabled = !cancelando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        if (cancelando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onError,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (cancelando) "Cancelando..." else "Confirmar Cancelación")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showCancelarDialog = false },
                        enabled = !cancelando
                    ) {
                        Text("Volver")
                    }
                }
            )
        }
    }
}

@Composable
fun InfoRow1(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontWeight = FontWeight.Bold)
        Text(text = value)
    }
}