// screens/PedidoScreen.kt
package myProyects.purificapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.text.KeyboardOptions
import myProyects.purificapp.data.MockData
import myProyects.purificapp.models.Pedido
import myProyects.purificapp.models.DetallePedido
import myProyects.purificapp.models.Direccion

@Preview
@Composable
fun PedidoScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    PedidoScreen(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(navController: NavController) {
    val usuario = MockData.usuarioActual
    val direcciones = MockData.obtenerDireccionesUsuario(usuario?.id ?: 0)

    // ✨ Obtener el último producto del catálogo (simulación de producto seleccionado)
    val productoSeleccionado = MockData.productos.firstOrNull { it.activo }

    var direccionSeleccionada by remember { mutableStateOf<Direccion?>(
        direcciones.firstOrNull { it.esPrincipal } ?: direcciones.firstOrNull()
    ) }
    var cantidad by remember { mutableStateOf("1") }
    var referencias by remember { mutableStateOf("") }
    var showDireccionDialog by remember { mutableStateOf(false) }
    var showNuevaDireccionDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Pedido") },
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
            // ✨ Producto seleccionado
            if (productoSeleccionado != null) {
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
                                productoSeleccionado.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Precio: $${productoSeleccionado.precio}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Stock disponible: ${productoSeleccionado.stock}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // ✨ Selección de dirección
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
                            Text("Agregar Dirección")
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

            // ✨ Cantidad
            OutlinedTextField(
                value = cantidad,
                onValueChange = {
                    if (it.isEmpty() || (it.all { char -> char.isDigit() } && it.toIntOrNull() != null)) {
                        cantidad = it
                        errorMessage = ""
                    }
                },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.ShoppingCart, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    if (productoSeleccionado != null && cantidadInt > productoSeleccionado.stock) {
                        Text(
                            "Stock disponible: ${productoSeleccionado.stock}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✨ Referencias adicionales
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

            // ✨ Resumen del pedido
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
                    val precioUnitario = productoSeleccionado?.precio ?: 0.0
                    val total = cantidadInt * precioUnitario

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
                            "$${"%.2f".format(precioUnitario)}",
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

            // ✨ Mensaje de error
            if (errorMessage.isNotEmpty()) {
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
                            errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ✨ Botón confirmar pedido
            Button(
                onClick = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0

                    when {
                        direccionSeleccionada == null -> {
                            errorMessage = "Selecciona una dirección de entrega"
                        }
                        cantidadInt <= 0 -> {
                            errorMessage = "La cantidad debe ser mayor a 0"
                        }
                        productoSeleccionado == null -> {
                            errorMessage = "No hay producto seleccionado"
                        }
                        cantidadInt > productoSeleccionado.stock -> {
                            errorMessage = "No hay suficiente stock disponible"
                        }
                        else -> {
                            isLoading = true

                            // ✨ Crear pedido
                            val nuevoPedido = Pedido(
                                clienteId = usuario?.id ?: 0,
                                direccionId = direccionSeleccionada!!.id,
                                total = cantidadInt * productoSeleccionado.precio,
                                estado = "Pendiente",
                                fechaPedido = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                                    .format(java.util.Date()),
                                tiempoEspera = 30,
                                referenciasAdicionales = referencias
                            )

                            val detalle = DetallePedido(
                                pedidoId = 0, // Se asignará en crearPedido
                                productoId = productoSeleccionado.id,
                                cantidad = cantidadInt,
                                precioUnitario = productoSeleccionado.precio,
                                subTotal = cantidadInt * productoSeleccionado.precio
                            )

                            val pedidoId = MockData.crearPedido(nuevoPedido, listOf(detalle))

                            // Reducir stock
                            val index = MockData.productos.indexOfFirst { it.id == productoSeleccionado.id }
                            if (index != -1) {
                                MockData.productos[index] = productoSeleccionado.copy(
                                    stock = productoSeleccionado.stock - cantidadInt
                                )
                            }

                            isLoading = false
                            navController.navigate("confirmacion/$pedidoId") {
                                popUpTo("catalogo")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading && direcciones.isNotEmpty()
            ) {
                if (isLoading) {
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

    // ✨ Dialog para seleccionar dirección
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
                                    direccionSeleccionada = direccion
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

    // ✨ Dialog para agregar nueva dirección (simplificado)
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
                            MockData.agregarDireccion(
                                Direccion(
                                    usuarioId = usuario?.id ?: 0,
                                    calleNumero = nuevaCalle,
                                    colonia = nuevaColonia,
                                    ciudad = "León",
                                    codigoPostal = "37000",
                                    esPrincipal = direcciones.isEmpty()
                                )
                            )
                            direccionSeleccionada = MockData.direcciones.last()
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