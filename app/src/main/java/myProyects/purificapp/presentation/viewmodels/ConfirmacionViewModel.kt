package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.repository.PedidoRepository

/**
 * ViewModel para la pantalla de confirmación de pedido
 */
class ConfirmacionViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository()
) : ViewModel() {

    // Estado de carga
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Pedido
    private val _pedido = MutableStateFlow<Pedido?>(null)
    val pedido: StateFlow<Pedido?> = _pedido.asStateFlow()

    // Dirección de entrega
    private val _direccion = MutableStateFlow<Direccion?>(null)
    val direccion: StateFlow<Direccion?> = _direccion.asStateFlow()

    // Detalles del pedido
    private val _detalles = MutableStateFlow<List<DetallePedido>>(emptyList())
    val detalles: StateFlow<List<DetallePedido>> = _detalles.asStateFlow()

    /**
     * Carga toda la información del pedido
     */
    fun cargarPedido(pedidoId: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                // Cargar pedido
                val pedido = pedidoRepository.obtenerPedido(pedidoId)
                _pedido.value = pedido

                if (pedido != null) {
                    // Cargar dirección
                    val direccion = direccionRepository.obtenerDireccion(pedido.direccionId)
                    _direccion.value = direccion

                    // Cargar detalles
                    val detalles = pedidoRepository.obtenerDetallesPedido(pedidoId)
                    _detalles.value = detalles
                }

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Calcula la cantidad total de productos
     */
    fun getCantidadTotal(): Int {
        return _detalles.value.sumOf { it.cantidad }
    }
}