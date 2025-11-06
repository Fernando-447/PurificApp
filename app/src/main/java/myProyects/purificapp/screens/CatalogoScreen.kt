// screens/CatalogoScreen.kt
// Pantalla principal donde el cliente ve los productos disponibles
package myProyects.purificapp.screens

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
import androidx.compose.ui.tooling.preview.Preview
import myProyects.purificapp.models.Producto

// Usuario: Cliente

// Preview
@Preview
@Composable
fun CatalogoScreenPreview() {
    // Se puede usar un NavController falso para la vista previa
    val navController = androidx.navigation.compose.rememberNavController()
    CatalogoScreen(navController = navController)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(navController: NavController) {
    // Lista de productos (temporal, después vendrá de base de datos)
    val productos = listOf(
        Producto(1, "Garrafón 20L", "Agua purificada de calidad", 25.0),
        Producto(2, "Paquete 2 Garrafones", "Ahorra con el paquete", 48.0),
        Producto(3, "Paquete 4 Garrafones", "Mejor precio por unidad", 92.0),
        Producto(4, "Garrafón + Botellón 10L", "Combo especial", 40.0)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Productos") },
                actions = {
                    // IconButton en actions aparece a la derecha de la TopAppBar
                    IconButton(onClick = { navController.navigate("historial") }) {
                        Icon(Icons.Default.History, "Historial")
                    }
                    IconButton(onClick = { navController.navigate("welcome") }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        // LazyColumn es como RecyclerView - solo renderiza lo visible
        // Perfecto para listas largas, ahorra memoria
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp) // Espacio entre items
        ) {
            // items() itera sobre la lista y crea un card por cada producto
            items(productos) { producto ->
                ProductoCard(producto = producto, navController = navController)
            }
        }
    }
}

/**
 * ProductoCard - Componente reutilizable que muestra un producto
 * @param producto: Objeto con información del producto
 * @param navController: Para navegar al hacer pedido
 */
@Composable
fun ProductoCard(producto: Producto, navController: NavController) {
    // Card crea una superficie elevada con sombra
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Row organiza elementos horizontalmente (lado a lado)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween, // Espacio entre elementos
                verticalAlignment = Alignment.CenterVertically // Centra verticalmente
            ) {
                // Icono del producto
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null, // null porque es decorativo
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                // Column para nombre y descripción
                // weight(1f) hace que ocupe todo el espacio disponible
                Column(modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)) {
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
                }

                // Precio del producto
                Text(
                    text = "${producto.precio}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón para hacer pedido
            Button(
                onClick = {
                    // TODO: Aquí se pasará el producto seleccionado
                    navController.navigate("pedido")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Hacer Pedido")
            }
        }
    }
}