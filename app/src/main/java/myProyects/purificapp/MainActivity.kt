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
import myProyects.purificapp.screens.AgregarDireccionScreen
import myProyects.purificapp.screens.AgregarProductoScreen
import myProyects.purificapp.screens.AgregarRepartidorScreen
import myProyects.purificapp.screens.CatalogoScreen
import myProyects.purificapp.screens.ConfirmacionScreen
import myProyects.purificapp.screens.DetallePedidoScreen
import myProyects.purificapp.screens.EditarDireccionScreen
import myProyects.purificapp.screens.EditarProductoScreen
import myProyects.purificapp.screens.GestionProductosScreen
import myProyects.purificapp.screens.GestionRepartidoresScreen
import myProyects.purificapp.screens.HistorialScreen
import myProyects.purificapp.screens.LoginScreen
import myProyects.purificapp.screens.MisDireccionesScreen
import myProyects.purificapp.screens.PedidoScreen
import myProyects.purificapp.screens.PerfilScreen
import myProyects.purificapp.screens.ProveedorScreen
import myProyects.purificapp.screens.RegisterScreen
import myProyects.purificapp.screens.RepartidorScreen
import myProyects.purificapp.screens.WelcomeScreen
import myProyects.purificapp.ui.theme.PurificAppTheme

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

@Preview
@Composable
fun PurificAppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("catalogo") { CatalogoScreen(navController) }
        composable("pedido") { PedidoScreen(navController) }

        // ✨ NUEVO: Ruta con parámetro para confirmación
        composable(
            route = "confirmacion/{pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
            ConfirmacionScreen(navController, pedidoId)
        }

        // ✨ NUEVO: Ruta con parámetro para detalle de pedido
        composable(
            route = "detalle_pedido/{pedidoId}",
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
            DetallePedidoScreen(navController, pedidoId)
        }

        composable("proveedor") { ProveedorScreen(navController) }
        composable("gestion_productos") { GestionProductosScreen(navController) }
        composable("repartidor") { RepartidorScreen(navController) }
        composable("historial") { HistorialScreen(navController) }

        // ✨ NUEVO: Rutas para CRUDs
        composable("agregar_producto") { AgregarProductoScreen(navController) }
        composable(
            route = "editar_producto/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
            EditarProductoScreen(navController, productoId)
        }

        composable("mis_direcciones") { MisDireccionesScreen(navController) }
        composable("agregar_direccion") { AgregarDireccionScreen(navController) }
        composable(
            route = "editar_direccion/{direccionId}",
            arguments = listOf(navArgument("direccionId") { type = NavType.IntType })
        ) { backStackEntry ->
            val direccionId = backStackEntry.arguments?.getInt("direccionId") ?: 0
            EditarDireccionScreen(navController, direccionId)
        }

        composable("gestion_repartidores") { GestionRepartidoresScreen(navController) }
        composable("agregar_repartidor") { AgregarRepartidorScreen(navController) }

        composable("perfil") { PerfilScreen(navController) }
    }
}