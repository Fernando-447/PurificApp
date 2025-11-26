package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.*
import myProyects.purificapp.data.repository.*

/**
 * ViewModel para DetallePedidoScreen
 * Carga toda la información de un pedido desde la API
 */
class DetallePedidoViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository(),
    private val productoRepository: ProductoRepository = ProductoRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<DetallePedidoUiState>(DetallePedidoUiState.Loading)
    val uiState: StateFlow<DetallePedidoUiState> = _uiState.asStateFlow()

    // Pedido
    private val _pedido = MutableStateFlow<Pedido?>(null)
    val pedido: StateFlow<Pedido?> = _pedido.asStateFlow()

    // Dirección de entrega
    private val _direccion = MutableStateFlow<Direccion?>(null)
    val direccion: StateFlow<Direccion?> = _direccion.asStateFlow()

    // Detalles del pedido (productos)
    private val _detalles = MutableStateFlow<List<DetallePedido>>(emptyList())
    val detalles: StateFlow<List<DetallePedido>> = _detalles.asStateFlow()

    // Productos (para nombres)
    private val _productos = MutableStateFlow<Map<Int, Producto>>(emptyMap())
    val productos: StateFlow<Map<Int, Producto>> = _productos.asStateFlow()

    // Historial (si el backend lo soporta)
    private val _historial = MutableStateFlow<List<PedidoHistorial>>(emptyList())
    val historial: StateFlow<List<PedidoHistorial>> = _historial.asStateFlow()

    /**
     * Carga todos los datos del pedido
     */
    fun cargarPedido(pedidoId: Int) {
        viewModelScope.launch {
            _uiState.value = DetallePedidoUiState.Loading

            try {
                // 1. Cargar pedido
                val pedido = pedidoRepository.obtenerPedido(pedidoId)

                if (pedido == null) {
                    _uiState.value = DetallePedidoUiState.Error("Pedido no encontrado")
                    return@launch
                }

                _pedido.value = pedido

                // 2. Cargar dirección
                val direccion = direccionRepository.obtenerDireccion(pedido.direccionId)
                _direccion.value = direccion

                // 3. Cargar detalles del pedido
                val detalles = pedidoRepository.obtenerDetallesPedido(pedidoId)
                _detalles.value = detalles

                // 4. Cargar productos (para mostrar nombres)
                val productosMap = mutableMapOf<Int, Producto>()
                detalles.forEach { detalle ->
                    val producto = productoRepository.obtenerProducto(detalle.productoId)
                    if (producto != null) {
                        productosMap[producto.id] = producto
                    }
                }
                _productos.value = productosMap

                // 5. Cargar historial (si está disponible)
                val historial = pedidoRepository.obtenerHistorialPedido(pedidoId)
                _historial.value = historial

                _uiState.value = DetallePedidoUiState.Success

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = DetallePedidoUiState.Error("Error al cargar pedido: ${e.message}")
            }
        }
    }

    /**
     * Recarga los datos del pedido
     */
    fun recargar(pedidoId: Int) {
        cargarPedido(pedidoId)
    }

    /**
     * Obtiene el nombre de un producto por su ID
     */
    fun obtenerNombreProducto(productoId: Int): String {
        return _productos.value[productoId]?.nombre ?: "Producto $productoId"
    }
}

/**
 * Estados de UI para detalle de pedido
 */
sealed class DetallePedidoUiState {
    object Loading : DetallePedidoUiState()
    object Success : DetallePedidoUiState()
    data class Error(val message: String) : DetallePedidoUiState()
}