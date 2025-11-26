package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.*

/**
 * ViewModel para el panel de proveedor
 */
class ProveedorViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository(),
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val usuarioRepository: UsuarioRepository = UsuarioRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<ProveedorUiState>(ProveedorUiState.Loading)
    val uiState: StateFlow<ProveedorUiState> = _uiState.asStateFlow()

    // Purificadora del proveedor
    private val _purificadora = MutableStateFlow<Purificadora?>(null)
    val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

    // Pedidos pendientes
    private val _pedidosPendientes = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidosPendientes: StateFlow<List<Pedido>> = _pedidosPendientes.asStateFlow()

    // Repartidores disponibles
    private val _repartidoresDisponibles = MutableStateFlow<List<Repartidor>>(emptyList())
    val repartidoresDisponibles: StateFlow<List<Repartidor>> = _repartidoresDisponibles.asStateFlow()

    // CACHES
    private val _usuariosCache = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
    val usuariosCache: StateFlow<Map<Int, Usuario>> = _usuariosCache.asStateFlow()

    private val _direccionesCache = MutableStateFlow<Map<Int, Direccion>>(emptyMap())
    val direccionesCache: StateFlow<Map<Int, Direccion>> = _direccionesCache.asStateFlow()

    private val _detallesCache = MutableStateFlow<Map<Int, List<DetallePedido>>>(emptyMap())
    val detallesCache: StateFlow<Map<Int, List<DetallePedido>>> = _detallesCache.asStateFlow()

    /**
     * Carga los datos del proveedor
     */
    fun cargarDatos(proveedorId: Int) {
        viewModelScope.launch {
            _uiState.value = ProveedorUiState.Loading

            try {
                // Cargar purificadora
                val purif = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)
                _purificadora.value = purif

                if (purif == null) {
                    _uiState.value = ProveedorUiState.Error("No se encontró la purificadora")
                    return@launch
                }

                kotlinx.coroutines.delay(300)

                // Cargar pedidos pendientes
                val pedidos = pedidoRepository.obtenerPedidosPendientes(purif.id)
                _pedidosPendientes.value = pedidos

                // Cargar repartidores disponibles
                val repartidores = repartidorRepository.obtenerRepartidoresDisponibles(purif.id)
                _repartidoresDisponibles.value = repartidores

                // Cargar TODOS los datos relacionados
                cargarDatosRelacionados(pedidos, repartidores)

                _uiState.value = ProveedorUiState.Success

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = ProveedorUiState.Error("Error al cargar datos: ${e.message}")
            }
        }
    }

    /**
     * Carga todos los datos relacionados en paralelo
     */
    private suspend fun cargarDatosRelacionados(pedidos: List<Pedido>, repartidores: List<Repartidor>) {
        // IDs que necesitamos cargar
        val usuariosIds = mutableSetOf<Int>()
        val direccionesIds = mutableSetOf<Int>()

        // Recolectar IDs de pedidos
        pedidos.forEach { pedido ->
            usuariosIds.add(pedido.clienteId)
            direccionesIds.add(pedido.direccionId)
        }

        // Recolectar IDs de repartidores
        repartidores.forEach { repartidor ->
            usuariosIds.add(repartidor.usuarioId)
        }

        // Cargar usuarios
        val usuariosMap = usuarioRepository.obtenerUsuarios(usuariosIds.toList())
        _usuariosCache.value = usuariosMap

        // Cargar direcciones
        val direccionesMap = mutableMapOf<Int, Direccion>()
        direccionesIds.forEach { id ->
            direccionRepository.obtenerDireccion(id)?.let { dir ->
                direccionesMap[id] = dir
            }
        }
        _direccionesCache.value = direccionesMap

        // Cargar detalles de pedidos
        val detallesMap = mutableMapOf<Int, List<DetallePedido>>()
        pedidos.forEach { pedido ->
            val detalles = pedidoRepository.obtenerDetallesPedido(pedido.id)
            detallesMap[pedido.id] = detalles
        }
        _detallesCache.value = detallesMap
    }

    /**
     * Asigna un repartidor a un pedido
     */
    fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        viewModelScope.launch {
            try {
                pedidoRepository.asignarRepartidor(pedidoId, repartidorId)

                // Recargar datos
                _purificadora.value?.let { purif ->
                    cargarDatos(purif.proveedorPrincipalId)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = ProveedorUiState.Error("Error al asignar repartidor: ${e.message}")
            }
        }
    }

    /**
     * Recarga los datos
     */
    fun recargar() {
        _purificadora.value?.let { purif ->
            cargarDatos(purif.proveedorPrincipalId)
        }
    }

    /**
     * Obtiene estadísticas del proveedor
     */
    fun obtenerEstadisticas(): ProveedorEstadisticas {
        return ProveedorEstadisticas(
            pedidosPendientes = _pedidosPendientes.value.size,
            repartidoresDisponibles = _repartidoresDisponibles.value.size
        )
    }

    // FUNCIONES DE ACCESO A CACHES
    fun obtenerUsuario(usuarioId: Int): Usuario? {
        return _usuariosCache.value[usuarioId]
    }

    fun obtenerDireccion(direccionId: Int): Direccion? {
        return _direccionesCache.value[direccionId]
    }

    fun obtenerDetalles(pedidoId: Int): List<DetallePedido> {
        return _detallesCache.value[pedidoId] ?: emptyList()
    }

    fun contarPedidosActivosRepartidor(repartidorId: Int): Int {
        return _pedidosPendientes.value.count { it.repartidorId == repartidorId }
    }
}

/**
 * Estados de UI del proveedor
 */
sealed class ProveedorUiState {
    object Loading : ProveedorUiState()
    object Success : ProveedorUiState()
    data class Error(val message: String) : ProveedorUiState()
}

/**
 * Estadísticas del proveedor
 */
data class ProveedorEstadisticas(
    val pedidosPendientes: Int,
    val repartidoresDisponibles: Int
)