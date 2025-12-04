package myProyects.purificapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import myProyects.purificapp.presentation.navigation.RequireAuth
import myProyects.purificapp.presentation.navigation.RequireCliente
import myProyects.purificapp.presentation.navigation.RequireProveedor
import myProyects.purificapp.presentation.navigation.RequireRepartidor
import myProyects.purificapp.presentation.screens.*
import myProyects.purificapp.ui.theme.PurificAppTheme

/**
 * Actividad principal de la aplicación PurificApp.
 * Configura el tema y el host de navegación.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PurificAppTheme {
                PurificAppNavigation()
            }
        }
    }
}

/**
 * Define el grafo de navegación de la aplicación.
 * Gestiona las rutas públicas, de cliente, proveedor y repartidor.
 */
@Preview
@Composable
fun PurificAppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "welcome") {

        // ========== RUTAS PÚBLICAS (Sin protección) ==========
        composable("welcome") {
            WelcomeScreen(navController)
        }

        composable("login") {
            LoginScreen(navController)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        // ========== RUTAS DE CLIENTE (Protegidas) ==========
        composable("seleccionar_purificadora") {
            RequireCliente(navController) {
                SeleccionarPurificadoraScreen(navController)
            }
        }

        composable(
            route = "catalogo/{purificadoraId}",
            arguments = listOf(navArgument("purificadoraId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireCliente(navController) {
                val purificadoraId = backStackEntry.arguments?.getInt("purificadoraId") ?: 1
                CatalogoScreen(navController, purificadoraId)
            }
        }

        composable(
            route = "pedido/{purificadoraId}",
            arguments = listOf(navArgument("purificadoraId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireCliente(navController) {
                val purificadoraId = backStackEntry.arguments?.getInt("purificadoraId") ?: 1
                PedidoScreen(navController, purificadoraId)
            }
        }

        composable(
            route = "confirmacion/{pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireCliente(navController) {
                val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
                ConfirmacionScreen(navController, pedidoId)
            }
        }

        composable(
            route = "detalle_pedido/{pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireAuth(navController) {
                val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
                DetallePedidoScreen(navController, pedidoId)
            }
        }

        composable("historial") {
            RequireCliente(navController) {
                HistorialScreen(navController)
            }
        }

        composable("mis_direcciones") {
            RequireCliente(navController) {
                MisDireccionesScreen(navController)
            }
        }

        composable("agregar_direccion") {
            RequireCliente(navController) {
                AgregarDireccionScreen(navController)
            }
        }

        composable(
            route = "editar_direccion/{direccionId}",
            arguments = listOf(navArgument("direccionId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireCliente(navController) {
                val direccionId = backStackEntry.arguments?.getInt("direccionId") ?: 0
                EditarDireccionScreen(navController, direccionId)
            }
        }

        // ========== RUTAS DE PROVEEDOR (Protegidas) ==========

        composable("proveedor") {
            RequireProveedor(navController) {
                ProveedorScreen(navController)
            }
        }

        composable("estadisticas") {
            RequireProveedor(navController) {
                EstadisticasScreen(navController)
            }
        }

        composable("gestion_productos") {
            RequireProveedor(navController) {
                GestionProductosScreen(navController)
            }
        }

        composable("agregar_producto") {
            RequireProveedor(navController) {
                AgregarProductoScreen(navController)
            }
        }

        composable(
            route = "editar_producto/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireProveedor(navController) {
                val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
                EditarProductoScreen(navController, productoId)
            }
        }

        composable("gestion_repartidores") {
            RequireProveedor(navController) {
                GestionRepartidoresScreen(navController)
            }
        }

        composable("agregar_repartidor") {
            RequireProveedor(navController) {
                AgregarRepartidorScreen(navController)
            }
        }

        // ========== RUTAS DE REPARTIDOR (Protegidas) ==========

        composable("repartidor") {
            RequireRepartidor(navController) {
                RepartidorScreen(navController)
            }
        }

        composable(
            route = "editar_repartidor/{repartidorId}/{usuarioId}",
            arguments = listOf(
                navArgument("repartidorId") { type = NavType.IntType },
                navArgument("usuarioId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val repartidorId = backStackEntry.arguments?.getInt("repartidorId") ?: 0
            val usuarioId = backStackEntry.arguments?.getInt("usuarioId") ?: 0
            EditarRepartidorScreen(navController, repartidorId, usuarioId)
        }

        // ========== RUTAS COMPARTIDAS (Requieren autenticación) ==========

        composable("perfil") {
            RequireAuth(navController) {
                PerfilScreen(navController)
            }
        }
    }
}