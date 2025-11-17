package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.PedidoViewModel
import myProyects.purificapp.presentation.viewmodels.PedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(
    navController: NavController,
    purificadoraId: Int,
    viewModel: PedidoViewModel = viewModel()
) {
    val usuario = MockData.usuarioActual
    val purificadora = MockData.obtenerPurificadora(purificadoraId)

    val uiState by viewModel.uiState.collectAsState()
    val direcciones by viewModel.direcciones.collectAsState()
    val direccionSeleccionada by viewModel.direccionSeleccionada.collectAsState()
    val producto by viewModel.producto.collectAsState()

    var cantidad by remember { mutableStateOf("1") }
    var referencias by remember { mutableStateOf("") }
    var showDireccionDialog by remember { mutableStateOf(false) }
    var showNuevaDireccionDialog by remember { mutableStateOf(false) }

    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        usuario?.let {
            viewModel.cargarDirecciones(it.id)

            // Cargar producto (asumiendo que hay uno activo)
            val productos = MockData.obtenerProductosDePurificadora(purificadoraId)
            productos.firstOrNull()?.let { prod ->
                viewModel.cargarProducto(prod.id)
            }
        }
    }

    // Navegar cuando se crea el pedido exitosamente
    LaunchedEffect(uiState) {
        if (uiState is PedidoUiState.Success) {
            val pedidoId = (uiState as PedidoUiState.Success).pedidoId
            navController.navigate("confirmacion/$pedidoId") {
                popUpTo("catalogo/$purificadoraId")
            }
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Nuevo Pedido")
                        purificadora?.let {
                            Text(
                                it.nombre,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Producto seleccionado
            producto?.let { prod ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.WaterDrop,
                            null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                prod.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Precio: $${"%.2f".format(prod.precio)}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Stock disponible: ${prod.stock}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Selección de dirección
            Text(
                "Dirección de entrega",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (direcciones.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.LocationOff,
                            null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No tienes direcciones guardadas",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Agrega una dirección para continuar",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showNuevaDireccionDialog = true }
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar dirección")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDireccionDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                direccionSeleccionada?.calleNumero ?: "Seleccionar dirección",
                                fontWeight = FontWeight.Bold
                            )
                            direccionSeleccionada?.let {
                                Text(
                                    "Col. ${it.colonia}, ${it.ciudad}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cantidad
            OutlinedTextField(
                value = cantidad,
                onValueChange = {
                    if (it.isEmpty() || (it.all { char -> char.isDigit() } && it.toIntOrNull() != null)) {
                        cantidad = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.ShoppingCart, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    if (producto != null && cantidadInt > producto!!.stock) {
                        Text(
                            "Stock disponible: ${producto!!.stock}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Referencias adicionales
            OutlinedTextField(
                value = referencias,
                onValueChange = { referencias = it },
                label = { Text("Referencias adicionales (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Color de casa, entre qué calles, etc.") },
                leadingIcon = {
                    Icon(Icons.Default.Description, null)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Resumen del pedido
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Resumen del pedido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    val total = viewModel.calcularTotal(cantidadInt)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cantidad:")
                        Text(
                            "$cantidadInt unidad${if (cantidadInt != 1) "es" else ""}",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Precio unitario:")
                        Text(
                            "$${"%.2f".format(producto?.precio ?: 0.0)}",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "TOTAL:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            "$${"%.2f".format(total)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Mensaje de error
            if (uiState is PedidoUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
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
                            (uiState as PedidoUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón confirmar pedido
            Button(
                onClick = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    usuario?.let { user ->
                        producto?.let { prod ->
                            viewModel.crearPedido(
                                clienteId = user.id,
                                purificadoraId = purificadoraId,
                                productoId = prod.id,
                                cantidad = cantidadInt,
                                referenciasAdicionales = referencias
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is PedidoUiState.Loading && direcciones.isNotEmpty()
            ) {
                if (uiState is PedidoUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Pedido", fontSize = 18.sp)
                }
            }
        }
    }

    // Diálogo para seleccionar dirección
    if (showDireccionDialog) {
        AlertDialog(
            onDismissRequest = { showDireccionDialog = false },
            title = { Text("Seleccionar dirección") },
            text = {
                Column {
                    direcciones.forEach { direccion ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.seleccionarDireccion(direccion)
                                    showDireccionDialog = false
                                },
                            colors = if (direccion.id == direccionSeleccionada?.id) {
                                CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            } else {
                                CardDefaults.cardColors()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (direccion.esPrincipal) Icons.Default.Star else Icons.Default.LocationOn,
                                    null,
                                    tint = if (direccion.esPrincipal)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        direccion.calleNumero,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "Col. ${direccion.colonia}, ${direccion.ciudad}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDireccionDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Diálogo para agregar nueva dirección
    if (showNuevaDireccionDialog) {
        var nuevaCalle by remember { mutableStateOf("") }
        var nuevaColonia by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNuevaDireccionDialog = false },
            title = { Text("Agregar dirección rápida") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nuevaCalle,
                        onValueChange = { nuevaCalle = it },
                        label = { Text("Calle y número") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nuevaColonia,
                        onValueChange = { nuevaColonia = it },
                        label = { Text("Colonia") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nuevaCalle.isNotEmpty() && nuevaColonia.isNotEmpty()) {
                            usuario?.let {
                                viewModel.agregarDireccionRapida(
                                    it.id,
                                    nuevaCalle,
                                    nuevaColonia
                                )
                            }
                            showNuevaDireccionDialog = false
                        }
                    },
                    enabled = nuevaCalle.isNotEmpty() && nuevaColonia.isNotEmpty()
                ) {
                    Text("Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNuevaDireccionDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}