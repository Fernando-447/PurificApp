package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.*

/**
 * ViewModel para el panel de repartidor
 * ✅ COMPLETO con todos los caches
 */
class RepartidorViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val usuarioRepository: UsuarioRepository = UsuarioRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<RepartidorUiState>(RepartidorUiState.Loading)
    val uiState: StateFlow<RepartidorUiState> = _uiState.asStateFlow()

    private val _repartidor = MutableStateFlow<Repartidor?>(null)
    val repartidor: StateFlow<Repartidor?> = _repartidor.asStateFlow()

    private val _pedidosAsignados = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidosAsignados: StateFlow<List<Pedido>> = _pedidosAsignados.asStateFlow()

    // ✅ CACHES
    private val _usuariosCache = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
    val usuariosCache: StateFlow<Map<Int, Usuario>> = _usuariosCache.asStateFlow()

    private val _direccionesCache = MutableStateFlow<Map<Int, Direccion>>(emptyMap())
    val direccionesCache: StateFlow<Map<Int, Direccion>> = _direccionesCache.asStateFlow()

    private val _detallesCache = MutableStateFlow<Map<Int, List<DetallePedido>>>(emptyMap())
    val detallesCache: StateFlow<Map<Int, List<DetallePedido>>> = _detallesCache.asStateFlow()

    fun cargarDatos(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.value = RepartidorUiState.Loading

            try {
                val rep = repartidorRepository.obtenerRepartidorPorUsuario(usuarioId)
                _repartidor.value = rep

                if (rep == null) {
                    _uiState.value = RepartidorUiState.Error("No se encontró información del repartidor")
                    return@launch
                }

                kotlinx.coroutines.delay(300)

                val pedidos = pedidoRepository.obtenerPedidosActivosRepartidor(usuarioId)
                _pedidosAsignados.value = pedidos

                // ✅ Cargar todos los datos relacionados
                cargarDatosRelacionados(pedidos)

                _uiState.value = RepartidorUiState.Success

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = RepartidorUiState.Error("Error al cargar datos: ${e.message}")
            }
        }
    }

    /**
     * ✅ NUEVO: Carga todos los datos relacionados
     */
    private suspend fun cargarDatosRelacionados(pedidos: List<Pedido>) {
        val usuariosIds = pedidos.map { it.clienteId }.distinct()
        val direccionesIds = pedidos.map { it.direccionId }.distinct()

        // Cargar usuarios
        val usuariosMap = usuarioRepository.obtenerUsuarios(usuariosIds)
        _usuariosCache.value = usuariosMap

        // Cargar direcciones
        val direccionesMap = mutableMapOf<Int, Direccion>()
        direccionesIds.forEach { id ->
            direccionRepository.obtenerDireccion(id)?.let { dir ->
                direccionesMap[id] = dir
            }
        }
        _direccionesCache.value = direccionesMap

        // Cargar detalles
        val detallesMap = mutableMapOf<Int, List<DetallePedido>>()
        pedidos.forEach { pedido ->
            val detalles = pedidoRepository.obtenerDetallesPedido(pedido.id)
            detallesMap[pedido.id] = detalles
        }
        _detallesCache.value = detallesMap
    }

    fun marcarComoEntregado(pedidoId: Int, observaciones: String = "") {
        viewModelScope.launch {
            try {
                val obs = observaciones.ifEmpty { "Entregado exitosamente" }
                pedidoRepository.marcarComoEntregado(pedidoId, obs)

                _repartidor.value?.let { rep ->
                    cargarDatos(rep.usuarioId)
                }

                _uiState.value = RepartidorUiState.PedidoEntregado

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = RepartidorUiState.Error("Error al marcar como entregado: ${e.message}")
            }
        }
    }

    fun recargar() {
        _repartidor.value?.let { rep ->
            cargarDatos(rep.usuarioId)
        }
    }

    fun obtenerEstadisticas(): RepartidorEstadisticas? {
        val rep = _repartidor.value ?: return null

        return RepartidorEstadisticas(
            pedidosCompletados = rep.pedidosCompletados,
            pedidosPendientes = _pedidosAsignados.value.size,
            zonaAsignada = rep.zonaAsignada,
            disponible = rep.disponible
        )
    }

    fun resetUiState() {
        _uiState.value = RepartidorUiState.Success
    }

    // ✅ FUNCIONES DE ACCESO
    fun obtenerUsuario(usuarioId: Int): Usuario? {
        return _usuariosCache.value[usuarioId]
    }

    fun obtenerDireccion(direccionId: Int): Direccion? {
        return _direccionesCache.value[direccionId]
    }

    fun obtenerDetalles(pedidoId: Int): List<DetallePedido> {
        return _detallesCache.value[pedidoId] ?: emptyList()
    }
}

sealed class RepartidorUiState {
    object Loading : RepartidorUiState()
    object Success : RepartidorUiState()
    object PedidoEntregado : RepartidorUiState()
    data class Error(val message: String) : RepartidorUiState()
}

data class RepartidorEstadisticas(
    val pedidosCompletados: Int,
    val pedidosPendientes: Int,
    val zonaAsignada: String,
    val disponible: Boolean
)