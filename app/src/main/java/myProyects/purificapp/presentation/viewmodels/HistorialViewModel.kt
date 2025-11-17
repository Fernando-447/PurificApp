package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.PedidoRepository

class HistorialViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository()
) : ViewModel() {

    // Estado del usuario actual (obtenerlo de MockData por ahora)
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Lista de pedidos
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    // Estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensajes de error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Purificadora seleccionada (para navegación)
    val purificadoraSeleccionada: Int?
        get() = MockData.purificadoraSeleccionada

    init {
        // Cargar usuario actual desde MockData al inicializar
        _usuarioActual.value = MockData.usuarioActual
    }

    /**
     * Establece el usuario actual manualmente
     */
    fun setUsuarioActual(usuario: Usuario?) {
        _usuarioActual.value = usuario
    }

    /**
     * Carga los pedidos del cliente desde la API
     */
    fun cargarPedidos(clienteId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                println("🔍 Cargando pedidos para cliente: $clienteId")
                val pedidos = pedidoRepository.obtenerPedidosCliente(clienteId)
                println("✅ Recibidos ${pedidos.size} pedidos")

                _pedidos.value = pedidos.sortedByDescending { it.fechaPedido }
            } catch (e: Exception) {
                println("❌ Error cargando pedidos: ${e.message}")
                e.printStackTrace()
                _error.value = "Error al cargar pedidos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Recarga los pedidos
     */
    fun recargar(clienteId: Int) {
        cargarPedidos(clienteId)
    }
}