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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.presentation.viewmodels.CatalogoViewModel
import myProyects.purificapp.presentation.viewmodels.CatalogoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    navController: NavController,
    purificadoraId: Int,
    viewModel: CatalogoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val purificadora by viewModel.purificadora.collectAsState()
    val productos by viewModel.productos.collectAsState()

    var showMenuDrawer by remember { mutableStateOf(false) }

    // Cargar datos al iniciar
    LaunchedEffect(purificadoraId) {
        viewModel.cargarProductos(purificadoraId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Catálogo de Productos")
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
                    IconButton(onClick = { showMenuDrawer = true }) {
                        Icon(Icons.Default.Menu, "Menu")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("historial") }) {
                        Icon(Icons.Default.History, "Historial")
                    }
                    IconButton(onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is CatalogoUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is CatalogoUiState.Empty -> {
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
                        Text("No hay productos disponibles", fontSize = 18.sp)
                    }
                }
            }

            is CatalogoUiState.Error -> {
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
                            (uiState as CatalogoUiState.Error).message,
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

            is CatalogoUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(productos) { producto ->
                        ProductoCard(
                            producto = producto,
                            purificadoraId = purificadoraId,
                            navController = navController
                        )
                    }
                }
            }
        }
    }

    // Menú lateral
    if (showMenuDrawer) {
        ModalBottomSheet(
            onDismissRequest = { showMenuDrawer = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    "Menú",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                MenuOption(
                    icon = Icons.Default.Store,
                    text = "Cambiar de Purificadora",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("seleccionar_purificadora")
                    }
                )

                MenuOption(
                    icon = Icons.Default.Person,
                    text = "Mi Perfil",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("perfil")
                    }
                )

                MenuOption(
                    icon = Icons.Default.LocationOn,
                    text = "Mis Direcciones",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("mis_direcciones")
                    }
                )

                MenuOption(
                    icon = Icons.Default.History,
                    text = "Historial de Pedidos",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("historial")
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                MenuOption(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    text = "Cerrar Sesión",
                    onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MenuOption(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, fontSize = 16.sp)
        }
    }
}

@Composable
fun ProductoCard(
    producto: Producto,
    purificadoraId: Int,
    navController: NavController
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = producto.descripcion,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    if (producto.stock < 10) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Solo quedan ${producto.stock} disponibles",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "$${"%.2f".format(producto.precio)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    navController.navigate("pedido/$purificadoraId")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = producto.stock > 0
            ) {
                if (producto.stock > 0) {
                    Text("Hacer Pedido")
                } else {
                    Text("Agotado")
                }
            }
        }
    }
}
