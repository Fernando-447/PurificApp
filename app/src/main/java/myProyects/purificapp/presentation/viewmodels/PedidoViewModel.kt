package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository // ✅ AGREGAR
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.models.Purificadora // ✅ AGREGAR
import java.text.SimpleDateFormat
import java.util.Date

/**
 * ViewModel para crear pedidos
 */
class PedidoViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val productoRepository: ProductoRepository = ProductoRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository() // ✅ AGREGAR
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<PedidoUiState>(PedidoUiState.Idle)
    val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

    // Direcciones del usuario
    private val _direcciones = MutableStateFlow<List<Direccion>>(emptyList())
    val direcciones: StateFlow<List<Direccion>> = _direcciones.asStateFlow()

    // Dirección seleccionada
    private val _direccionSeleccionada = MutableStateFlow<Direccion?>(null)
    val direccionSeleccionada: StateFlow<Direccion?> = _direccionSeleccionada.asStateFlow()

    // Producto actual
    private val _producto = MutableStateFlow<Producto?>(null)
    val producto: StateFlow<Producto?> = _producto.asStateFlow()

    // ✅ NUEVO: Purificadora actual
    private val _purificadora = MutableStateFlow<Purificadora?>(null)
    val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

    /**
     * Carga las direcciones del usuario
     */
    fun cargarDirecciones(usuarioId: Int) {
        viewModelScope.launch {
            val dirs = direccionRepository.obtenerDireccionesUsuario(usuarioId)
            _direcciones.value = dirs

            // Seleccionar la principal por defecto
            _direccionSeleccionada.value = dirs.firstOrNull { it.esPrincipal }
                ?: dirs.firstOrNull()
        }
    }

    /**
     * Carga información del producto
     */
    fun cargarProducto(productoId: Int) {
        viewModelScope.launch {
            _producto.value = productoRepository.obtenerProducto(productoId)
        }
    }

    /**
     * ✅ NUEVO: Carga el primer producto activo de una purificadora
     */
    fun cargarPrimerProducto(purificadoraId: Int) {
        viewModelScope.launch {
            try {
                // Cargar purificadora
                _purificadora.value = purificadoraRepository.obtenerPurificadora(purificadoraId)

                // Cargar productos
                val productos = productoRepository.obtenerProductosPorPurificadora(purificadoraId)
                val primerProducto = productos.firstOrNull { it.activo && it.stock > 0 }

                if (primerProducto != null) {
                    _producto.value = primerProducto
                } else {
                    _uiState.value = PedidoUiState.Error("No hay productos disponibles en este momento")
                }
            } catch (e: Exception) {
                _uiState.value = PedidoUiState.Error("Error al cargar productos: ${e.message}")
            }
        }
    }

    /**
     * Selecciona una dirección de entrega
     */
    fun seleccionarDireccion(direccion: Direccion) {
        _direccionSeleccionada.value = direccion
    }

    /**
     * Crea un nuevo pedido
     */
    fun crearPedido(
        clienteId: Int,
        purificadoraId: Int,
        productoId: Int,
        cantidad: Int,
        referenciasAdicionales: String
    ) {
        viewModelScope.launch {
            // Validaciones
            val direccion = _direccionSeleccionada.value
            if (direccion == null) {
                _uiState.value = PedidoUiState.Error("Selecciona una dirección de entrega")
                return@launch
            }

            val producto = _producto.value
            if (producto == null) {
                _uiState.value = PedidoUiState.Error("Producto no encontrado")
                return@launch
            }

            if (cantidad <= 0) {
                _uiState.value = PedidoUiState.Error("La cantidad debe ser mayor a 0")
                return@launch
            }

            if (cantidad > producto.stock) {
                _uiState.value = PedidoUiState.Error("No hay suficiente stock disponible")
                return@launch
            }

            _uiState.value = PedidoUiState.Loading

            try {
                // Simular delay
                kotlinx.coroutines.delay(500)

                // Crear pedido
                val total = cantidad * producto.precio

                val nuevoPedido = Pedido(
                    clienteId = clienteId,
                    purificadoraId = purificadoraId,
                    direccionId = direccion.id,
                    total = total,
                    estado = "Pendiente",
                    fechaPedido = SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date()),
                    tiempoEspera = 30,
                    referenciasAdicionales = referenciasAdicionales
                )

                val detalle = DetallePedido(
                    pedidoId = 0,
                    productoId = producto.id,
                    cantidad = cantidad,
                    precioUnitario = producto.precio,
                    subTotal = total
                )

                val pedidoId = pedidoRepository.crearPedido(nuevoPedido, listOf(detalle))

                // Reducir stock
                productoRepository.reducirStock(producto.id, cantidad)

                _uiState.value = PedidoUiState.Success(pedidoId)

            } catch (e: Exception) {
                _uiState.value = PedidoUiState.Error("Error al crear pedido: ${e.message}")
            }
        }
    }

    /**
     * Agrega una nueva dirección rápida
     */
    fun agregarDireccionRapida(
        usuarioId: Int,
        calleNumero: String,
        colonia: String
    ) {
        viewModelScope.launch {
            val nuevaDireccion = Direccion(
                usuarioId = usuarioId,
                calleNumero = calleNumero,
                colonia = colonia,
                ciudad = "Dolores Hidalgo", // ✅ Ajustado
                codigoPostal = "37800",
                esPrincipal = _direcciones.value.isEmpty()
            )

            direccionRepository.crearDireccion(nuevaDireccion)

            // Recargar direcciones
            cargarDirecciones(usuarioId)
        }
    }

    /**
     * Calcula el total del pedido
     */
    fun calcularTotal(cantidad: Int): Double {
        return (_producto.value?.precio ?: 0.0) * cantidad
    }

    /**
     * Resetea el estado
     */
    fun resetUiState() {
        _uiState.value = PedidoUiState.Idle
    }
}

/**
 * Estados de UI para crear pedido
 */
sealed class PedidoUiState {
    object Idle : PedidoUiState()
    object Loading : PedidoUiState()
    data class Success(val pedidoId: Int) : PedidoUiState()
    data class Error(val message: String) : PedidoUiState()
}