package myProyects.purificapp.presentation.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.DireccionViewModel
import myProyects.purificapp.presentation.viewmodels.DireccionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarDireccionScreen(
    navController: NavController,
    direccionId: Int,
    viewModel: DireccionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val direccionActual by viewModel.direccionActual.collectAsState()

    var calleNumero by remember { mutableStateOf("") }
    var colonia by remember { mutableStateOf("") }
    var ciudad by remember { mutableStateOf("") }
    var codigoPostal by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var esPrincipal by remember { mutableStateOf(false) }

    // Cargar dirección al iniciar
    LaunchedEffect(direccionId) {
        viewModel.cargarDireccion(direccionId)
    }

    // Llenar campos cuando se cargue la dirección
    LaunchedEffect(direccionActual) {
        direccionActual?.let { dir ->
            calleNumero = dir.calleNumero
            colonia = dir.colonia
            ciudad = dir.ciudad
            codigoPostal = dir.codigoPostal
            referencia = dir.referencia
            esPrincipal = dir.esPrincipal
        }
    }

    // Navegar de regreso cuando se guarde
    LaunchedEffect(uiState) {
        if (uiState is DireccionUiState.Saved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Dirección") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        if (direccionActual == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                if (uiState is DireccionUiState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Dirección no encontrada", fontSize = 18.sp)
                    }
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
                        viewModel.resetUiState()
                    },
                    label = { Text("Calle y número") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Home, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && calleNumero.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = colonia,
                    onValueChange = {
                        colonia = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Colonia") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationCity, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && colonia.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = ciudad,
                    onValueChange = {
                        ciudad = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Ciudad") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && ciudad.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = codigoPostal,
                    onValueChange = {
                        if (it.length <= 5 && it.all { char -> char.isDigit() }) {
                            codigoPostal = it
                            viewModel.resetUiState()
                        }
                    },
                    label = { Text("Código Postal") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Pin, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && codigoPostal.length != 5
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = referencia,
                    onValueChange = {
                        referencia = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Referencias (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    leadingIcon = { Icon(Icons.Default.Description, null) },
                    enabled = uiState !is DireccionUiState.Loading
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
                            enabled = uiState !is DireccionUiState.Loading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Establecer como dirección principal",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Esta será tu dirección predeterminada",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                if (uiState is DireccionUiState.Error) {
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
                            Text(
                                (uiState as DireccionUiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        direccionActual?.let { dir ->
                            viewModel.actualizarDireccion(
                                direccion = dir,
                                calleNumero = calleNumero,
                                colonia = colonia,
                                ciudad = ciudad,
                                codigoPostal = codigoPostal,
                                referencia = referencia,
                                esPrincipal = esPrincipal
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState !is DireccionUiState.Loading
                ) {
                    if (uiState is DireccionUiState.Loading) {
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