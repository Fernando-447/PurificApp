package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

class GestionProductosViewModel(
    private val productoRepository: ProductoRepository = ProductoRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun cargarProductos(proveedorId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

            if (purificadora != null) {
                val prods = productoRepository.obtenerTodosLosProductosPorPurificadora(purificadora.id)
                _productos.value = prods
            }

            _isLoading.value = false
        }
    }

    fun eliminarProducto(productoId: Int, proveedorId: Int) {
        viewModelScope.launch {
            productoRepository.eliminarProducto(productoId)
            cargarProductos(proveedorId)
        }
    }

    fun cambiarEstado(productoId: Int, activo: Boolean, proveedorId: Int) {
        viewModelScope.launch {
            productoRepository.cambiarEstadoProducto(productoId, activo)
            cargarProductos(proveedorId)
        }
    }
}