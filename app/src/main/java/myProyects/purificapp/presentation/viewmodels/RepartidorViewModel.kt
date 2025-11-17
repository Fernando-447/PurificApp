// presentation/viewmodels/RepartidorViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Repartidor

/**
 * ViewModel para el panel de repartidor
 */
class RepartidorViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val repartidorRepository: RepartidorRepository = RepartidorRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<RepartidorUiState>(RepartidorUiState.Loading)
    val uiState: StateFlow<RepartidorUiState> = _uiState.asStateFlow()

    // Información del repartidor
    private val _repartidor = MutableStateFlow<Repartidor?>(null)
    val repartidor: StateFlow<Repartidor?> = _repartidor.asStateFlow()

    // Pedidos asignados
    private val _pedidosAsignados = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidosAsignados: StateFlow<List<Pedido>> = _pedidosAsignados.asStateFlow()

    /**
     * Carga los datos del repartidor
     */
    fun cargarDatos(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.value = RepartidorUiState.Loading

            try {
                // Cargar información del repartidor
                val rep = repartidorRepository.obtenerRepartidorPorUsuario(usuarioId)
                _repartidor.value = rep

                if (rep == null) {
                    _uiState.value = RepartidorUiState.Error("No se encontró información del repartidor")
                    return@launch
                }

                // Simular delay
                kotlinx.coroutines.delay(300)

                // Cargar pedidos asignados
                val pedidos = pedidoRepository.obtenerPedidosActivosRepartidor(usuarioId)
                _pedidosAsignados.value = pedidos

                _uiState.value = RepartidorUiState.Success

            } catch (e: Exception) {
                _uiState.value = RepartidorUiState.Error("Error al cargar datos: ${e.message}")
            }
        }
    }

    /**
     * Marca un pedido como entregado
     */
    fun marcarComoEntregado(pedidoId: Int, observaciones: String = "") {
        viewModelScope.launch {
            try {
                val obs = observaciones.ifEmpty { "Entregado exitosamente" }
                pedidoRepository.marcarComoEntregado(pedidoId, obs)

                // Recargar datos
                _repartidor.value?.let { rep ->
                    cargarDatos(rep.usuarioId)
                }

                _uiState.value = RepartidorUiState.PedidoEntregado

            } catch (e: Exception) {
                _uiState.value = RepartidorUiState.Error("Error al marcar como entregado: ${e.message}")
            }
        }
    }

    /**
     * Recarga los datos
     */
    fun recargar() {
        _repartidor.value?.let { rep ->
            cargarDatos(rep.usuarioId)
        }
    }

    /**
     * Obtiene estadísticas del repartidor
     */
    fun obtenerEstadisticas(): RepartidorEstadisticas? {
        val rep = _repartidor.value ?: return null

        return RepartidorEstadisticas(
            pedidosCompletados = rep.pedidosCompletados,
            pedidosPendientes = _pedidosAsignados.value.size,
            zonaAsignada = rep.zonaAsignada,
            disponible = rep.disponible
        )
    }

    /**
     * Resetea el estado después de entregar
     */
    fun resetUiState() {
        _uiState.value = RepartidorUiState.Success
    }
}

/**
 * Estados de UI del repartidor
 */
sealed class RepartidorUiState {
    object Loading : RepartidorUiState()
    object Success : RepartidorUiState()
    object PedidoEntregado : RepartidorUiState()
    data class Error(val message: String) : RepartidorUiState()
}

/**
 * Estadísticas del repartidor
 */
data class RepartidorEstadisticas(
    val pedidosCompletados: Int,
    val pedidosPendientes: Int,
    val zonaAsignada: String,
    val disponible: Boolean
)