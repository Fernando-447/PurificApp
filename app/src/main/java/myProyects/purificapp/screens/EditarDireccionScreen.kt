// screens/EditarDireccionScreen.kt
package myProyects.purificapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import myProyects.purificapp.data.MockData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarDireccionScreen(navController: NavController, direccionId: Int) {
    val direccion = MockData.obtenerDireccion(direccionId)

    var calleNumero by remember { mutableStateOf(direccion?.calleNumero ?: "") }
    var colonia by remember { mutableStateOf(direccion?.colonia ?: "") }
    var ciudad by remember { mutableStateOf(direccion?.ciudad ?: "") }
    var codigoPostal by remember { mutableStateOf(direccion?.codigoPostal ?: "") }
    var referencia by remember { mutableStateOf(direccion?.referencia ?: "") }
    var esPrincipal by remember { mutableStateOf(direccion?.esPrincipal ?: false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Direccion") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        if (direccion == null) {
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
                    Text("Direccion no encontrada", fontSize = 18.sp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Edit,
                    null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = calleNumero,
                    onValueChange = {
                        calleNumero = it
                        errorMessage = ""
                    },
                    label = { Text("Calle y numero") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Home, null) },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = colonia,
                    onValueChange = {
                        colonia = it
                        errorMessage = ""
                    },
                    label = { Text("Colonia") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationCity, null) },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = ciudad,
                    onValueChange = {
                        ciudad = it
                        errorMessage = ""
                    },
                    label = { Text("Ciudad") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = codigoPostal,
                    onValueChange = {
                        if (it.length <= 5 && it.all { char -> char.isDigit() }) {
                            codigoPostal = it
                            errorMessage = ""
                        }
                    },
                    label = { Text("Codigo Postal") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Pin, null) },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = referencia,
                    onValueChange = {
                        referencia = it
                        errorMessage = ""
                    },
                    label = { Text("Referencias (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    leadingIcon = { Icon(Icons.Default.Description, null) },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = esPrincipal,
                            onCheckedChange = { esPrincipal = it },
                            enabled = !isLoading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Establecer como direccion principal",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                            )
                            Text(
                                "Esta sera tu direccion predeterminada",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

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
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(errorMessage, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        when {
                            calleNumero.isEmpty() -> errorMessage = "Ingresa la calle y numero"
                            colonia.isEmpty() -> errorMessage = "Ingresa la colonia"
                            ciudad.isEmpty() -> errorMessage = "Ingresa la ciudad"
                            codigoPostal.isEmpty() -> errorMessage = "Ingresa el codigo postal"
                            codigoPostal.length != 5 -> errorMessage = "El codigo postal debe tener 5 digitos"
                            else -> {
                                isLoading = true

                                val direccionActualizada = direccion.copy(
                                    calleNumero = calleNumero,
                                    colonia = colonia,
                                    ciudad = ciudad,
                                    codigoPostal = codigoPostal,
                                    referencia = referencia,
                                    esPrincipal = esPrincipal
                                )

                                MockData.actualizarDireccion(direccionActualizada)

                                // Si se marco como principal, actualizar las demas
                                if (esPrincipal && !direccion.esPrincipal) {
                                    MockData.marcarDireccionPrincipal(direccion.id, direccion.usuarioId)
                                }

                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Save, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Cambios", fontSize = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Cancelar", fontSize = 18.sp)
                }
            }
        }
    }
}