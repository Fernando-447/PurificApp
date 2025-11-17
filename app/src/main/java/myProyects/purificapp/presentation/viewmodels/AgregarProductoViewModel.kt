package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.presentation.screens.ProductoUiState

class AgregarProductoViewModel(
    private val productoRepository: ProductoRepository = ProductoRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductoUiState>(ProductoUiState.Idle)
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    fun agregarProducto(
        proveedorId: Int,
        nombre: String,
        descripcion: String,
        precio: String,
        stock: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el nombre del producto")
                    return@launch
                }
                descripcion.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa una descripción")
                    return@launch
                }
                precio.isEmpty() || precio.toDoubleOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa un precio válido")
                    return@launch
                }
                precio.toDouble() <= 0 -> {
                    _uiState.value = ProductoUiState.Error("El precio debe ser mayor a 0")
                    return@launch
                }
                stock.isEmpty() || stock.toIntOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el stock inicial")
                    return@launch
                }
                stock.toInt() < 0 -> {
                    _uiState.value = ProductoUiState.Error("El stock no puede ser negativo")
                    return@launch
                }
            }

            _uiState.value = ProductoUiState.Loading

            try {
                delay(300)

                val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

                if (purificadora == null) {
                    _uiState.value = ProductoUiState.Error("Error: No se encontró la purificadora")
                    return@launch
                }

                val nuevoProducto = Producto(
                    purificadoraId = purificadora.id,
                    nombre = nombre,
                    descripcion = descripcion,
                    precio = precio.toDouble(),
                    stock = stock.toInt(),
                    activo = true
                )

                productoRepository.crearProducto(nuevoProducto)
                _uiState.value = ProductoUiState.Success

            } catch (e: Exception) {
                _uiState.value = ProductoUiState.Error("Error al guardar: ${e.message}")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = ProductoUiState.Idle
    }
}