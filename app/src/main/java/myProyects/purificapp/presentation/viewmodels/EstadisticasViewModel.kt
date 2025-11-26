package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.EstadisticasProveedor
import myProyects.purificapp.data.models.RepartidorRendimiento
import myProyects.purificapp.data.repository.EstadisticasRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
 * ViewModel para estadísticas del proveedor
 */
class EstadisticasViewModel(
    private val estadisticasRepository: EstadisticasRepository = EstadisticasRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<EstadisticasUiState>(EstadisticasUiState.Loading)
    val uiState: StateFlow<EstadisticasUiState> = _uiState.asStateFlow()

    // Estadísticas generales
    private val _estadisticas = MutableStateFlow<EstadisticasProveedor?>(null)
    val estadisticas: StateFlow<EstadisticasProveedor?> = _estadisticas.asStateFlow()

    // Rendimiento de repartidores
    private val _rendimientoRepartidores = MutableStateFlow<List<RepartidorRendimiento>>(emptyList())
    val rendimientoRepartidores: StateFlow<List<RepartidorRendimiento>> = _rendimientoRepartidores.asStateFlow()

    /**
     * Cargar todas las estadísticas
     */
    fun cargarEstadisticas(proveedorId: Int) {
        viewModelScope.launch {
            _uiState.value = EstadisticasUiState.Loading

            try {
                // Obtener purificadora del proveedor
                val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

                if (purificadora == null) {
                    _uiState.value = EstadisticasUiState.Error("No se encontró la purificadora")
                    return@launch
                }

                kotlinx.coroutines.delay(300)

                // Cargar estadísticas generales
                val stats = estadisticasRepository.obtenerEstadisticasPurificadora(purificadora.id)
                _estadisticas.value = stats

                // Cargar rendimiento de repartidores
                val rendimiento = estadisticasRepository.obtenerRendimientoRepartidores(purificadora.id)
                _rendimientoRepartidores.value = rendimiento

                if (stats != null) {
                    _uiState.value = EstadisticasUiState.Success
                } else {
                    _uiState.value = EstadisticasUiState.Error("No se pudieron cargar las estadísticas")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = EstadisticasUiState.Error("Error al cargar estadísticas: ${e.message}")
            }
        }
    }

    /**
     * Recargar estadísticas
     */
    fun recargar(proveedorId: Int) {
        cargarEstadisticas(proveedorId)
    }

    /**
     * Calcular tasa de conversión
     */
    fun calcularTasaConversion(): Double {
        val stats = _estadisticas.value ?: return 0.0
        val totalPedidos = stats.pedidosEntregados + stats.pedidosCancelados

        return if (totalPedidos > 0) {
            (stats.pedidosEntregados.toDouble() / totalPedidos) * 100
        } else {
            0.0
        }
    }

    /**
     * Obtener promedio de ventas por pedido
     */
    fun promedioVentasPorPedido(): Double {
        val stats = _estadisticas.value ?: return 0.0

        return if (stats.pedidosEntregados > 0) {
            stats.ventasTotales / stats.pedidosEntregados
        } else {
            0.0
        }
    }
}

/**
 * Estados de UI para estadísticas
 */
sealed class EstadisticasUiState {
    object Loading : EstadisticasUiState()
    object Success : EstadisticasUiState()
    data class Error(val message: String) : EstadisticasUiState()
}