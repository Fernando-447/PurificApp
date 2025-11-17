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
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.data.models.Repartidor

/**
 * ViewModel para el panel de proveedor
 */
class ProveedorViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository(),
    private val repartidorRepository: RepartidorRepository = RepartidorRepository()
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

                // Simular delay
                kotlinx.coroutines.delay(300)

                // Cargar pedidos pendientes
                val pedidos = pedidoRepository.obtenerPedidosPendientes(purif.id)
                _pedidosPendientes.value = pedidos

                // Cargar repartidores disponibles
                val repartidores = repartidorRepository.obtenerRepartidoresDisponibles(purif.id)
                _repartidoresDisponibles.value = repartidores

                _uiState.value = ProveedorUiState.Success

            } catch (e: Exception) {
                _uiState.value = ProveedorUiState.Error("Error al cargar datos: ${e.message}")
            }
        }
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