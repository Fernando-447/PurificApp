// navigation/NavigationGuards.kt
package myProyects.purificapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Usuario

/**
 * Navigation Guards - Verifican permisos antes de acceder a rutas
 */

/**
 * Guard para rutas que requieren autenticación
 */
@Composable
fun RequireAuth(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val usuario = MockData.usuarioActual

    LaunchedEffect(usuario) {
        if (usuario == null) {
            // Si no hay usuario, redirigir a login
            navController.navigate("welcome") {
                popUpTo("welcome") { inclusive = true }
            }
        }
    }

    if (usuario != null) {
        content()
    }
}

/**
 * Guard para rutas de CLIENTE
 */
@Composable
fun RequireCliente(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val usuario = MockData.usuarioActual

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "cliente" -> {
                // Si no es cliente, redirigir a su panel correspondiente
                redirectToCorrectPanel(navController, usuario)
            }
        }
    }

    if (usuario?.tipoUsuario == "cliente") {
        content()
    }
}

/**
 * Guard para rutas de PROVEEDOR
 */
@Composable
fun RequireProveedor(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val usuario = MockData.usuarioActual

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "proveedor" -> {
                redirectToCorrectPanel(navController, usuario)
            }
        }
    }

    if (usuario?.tipoUsuario == "proveedor") {
        content()
    }
}

/**
 * Guard para rutas de REPARTIDOR
 */
@Composable
fun RequireRepartidor(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val usuario = MockData.usuarioActual

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "repartidor" -> {
                redirectToCorrectPanel(navController, usuario)
            }
        }
    }

    if (usuario?.tipoUsuario == "repartidor") {
        content()
    }
}

/**
 * Redirige al usuario a su panel correspondiente
 */
private fun redirectToCorrectPanel(navController: NavController, usuario: Usuario) {
    when (usuario.tipoUsuario) {
        "cliente" -> {
            val purificadoraId = MockData.purificadoraSeleccionada
            if (purificadoraId != null) {
                navController.navigate("catalogo/$purificadoraId") {
                    popUpTo("catalogo/$purificadoraId") { inclusive = true }
                }
            } else {
                navController.navigate("seleccionar_purificadora") {
                    popUpTo("seleccionar_purificadora") { inclusive = true }
                }
            }
        }
        "proveedor" -> {
            navController.navigate("proveedor") {
                popUpTo("proveedor") { inclusive = true }
            }
        }
        "repartidor" -> {
            navController.navigate("repartidor") {
                popUpTo("repartidor") { inclusive = true }
            }
        }
    }
}

/**
 * EJEMPLO DE USO EN MainActivity.kt:
 *
 * // ❌ ANTES (sin protección):
 * composable("proveedor") {
 *     ProveedorScreen(navController)
 * }
 *
 * // ✅ DESPUÉS (con protección):
 * composable("proveedor") {
 *     RequireProveedor(navController) {
 *         ProveedorScreen(navController)
 *     }
 * }
 */