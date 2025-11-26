package myProyects.purificapp.data.local

import myProyects.purificapp.data.models.Usuario

/**
 * MockData - SIMPLIFICADO
 *
 * Ahora SOLO almacena:
 * - Usuario actual (sesión local)
 * - Purificadora seleccionada (preferencia local)
 *
 * Todo lo demás viene de la API a través de Repositories
 */
object MockData {

    /**
     * Usuario actualmente autenticado
     * Se guarda aquí para mantener la sesión activa en memoria
     */
    var usuarioActual: Usuario? = null

    /**
     * ID de la purificadora seleccionada por el usuario
     * Se guarda para recordar la preferencia del cliente
     */
    var purificadoraSeleccionada: Int? = null

    // ========== TODO LO DEMÁS FUE ELIMINADO ==========
    // Los datos ahora vienen de la API:
    // - Usuarios → AuthRepository
    // - Productos → ProductoRepository
    // - Pedidos → PedidoRepository
    // - Direcciones → DireccionRepository
    // - Purificadoras → PurificadoraRepository
    // - Repartidores → RepartidorRepository
}