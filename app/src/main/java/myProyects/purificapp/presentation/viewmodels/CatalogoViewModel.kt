// presentation/viewmodels/CatalogoViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.models.Purificadora

/**
 * ViewModel para la pantalla de catálogo de productos
 */
class CatalogoViewModel(
    private val productoRepository: ProductoRepository = ProductoRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<CatalogoUiState>(CatalogoUiState.Loading)
    val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

    // Purificadora actual
    private val _purificadora = MutableStateFlow<Purificadora?>(null)
    val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

    // Productos
    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    /**
     * Carga los productos de una purificadora
     */
    fun cargarProductos(purificadoraId: Int) {
        viewModelScope.launch {
            _uiState.value = CatalogoUiState.Loading

            try {
                // Guardar selección de purificadora
                purificadoraRepository.seleccionarPurificadora(purificadoraId)

                // Cargar purificadora
                val purif = purificadoraRepository.obtenerPurificadora(purificadoraId)
                _purificadora.value = purif

                if (purif == null) {
                    _uiState.value = CatalogoUiState.Error("Purificadora no encontrada")
                    return@launch
                }

                // Simular delay de carga (remover con API real)
                kotlinx.coroutines.delay(300)

                // Cargar productos
                val prods = productoRepository.obtenerProductosPorPurificadora(purificadoraId)
                _productos.value = prods

                _uiState.value = if (prods.isEmpty()) {
                    CatalogoUiState.Empty
                } else {
                    CatalogoUiState.Success
                }

            } catch (e: Exception) {
                _uiState.value = CatalogoUiState.Error("Error al cargar productos: ${e.message}")
            }
        }
    }

    /**
     * Recarga los productos
     */
    fun recargar() {
        _purificadora.value?.let { purif ->
            cargarProductos(purif.id)
        }
    }

    /**
     * Verifica si un producto tiene stock disponible
     */
    fun tieneStock(productoId: Int): Boolean {
        return _productos.value.find { it.id == productoId }?.stock ?: 0 > 0
    }

    /**
     * Obtiene un producto específico
     */
    fun obtenerProducto(productoId: Int): Producto? {
        return _productos.value.find { it.id == productoId }
    }
}

/**
 * Estados posibles de la UI de catálogo
 */
sealed class CatalogoUiState {
    object Loading : CatalogoUiState()
    object Success : CatalogoUiState()
    object Empty : CatalogoUiState()
    data class Error(val message: String) : CatalogoUiState()
}