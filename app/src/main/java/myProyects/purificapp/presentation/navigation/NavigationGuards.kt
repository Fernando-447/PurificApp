package myProyects.purificapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
 * Navigation Guards - Verifican permisos antes de acceder a rutas
 * ACTUALIZADO: Ya no usa MockData, usa Repositories
 */

/**
 * Guard para rutas que requieren autenticación
 */
@Composable
fun RequireAuth(
    navController: NavController,
    authRepository: AuthRepository = AuthRepository(),
    content: @Composable () -> Unit
) {
    val usuario = authRepository.getCurrentUser()

    LaunchedEffect(usuario) {
        if (usuario == null) {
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
    authRepository: AuthRepository = AuthRepository(),
    content: @Composable () -> Unit
) {
    val usuario = authRepository.getCurrentUser()

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "cliente" -> {
                redirectToCorrectPanel(navController, usuario, authRepository)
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
    authRepository: AuthRepository = AuthRepository(),
    content: @Composable () -> Unit
) {
    val usuario = authRepository.getCurrentUser()

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "proveedor" -> {
                redirectToCorrectPanel(navController, usuario, authRepository)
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
    authRepository: AuthRepository = AuthRepository(),
    content: @Composable () -> Unit
) {
    val usuario = authRepository.getCurrentUser()

    LaunchedEffect(usuario) {
        when {
            usuario == null -> {
                navController.navigate("welcome") {
                    popUpTo("welcome") { inclusive = true }
                }
            }
            usuario.tipoUsuario != "repartidor" -> {
                redirectToCorrectPanel(navController, usuario, authRepository)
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
private fun redirectToCorrectPanel(
    navController: NavController,
    usuario: Usuario,
    authRepository: AuthRepository = AuthRepository()
) {
    val purificadoraRepository = PurificadoraRepository()

    when (usuario.tipoUsuario) {
        "cliente" -> {
            val purificadoraId = purificadoraRepository.obtenerPurificadoraSeleccionada()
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