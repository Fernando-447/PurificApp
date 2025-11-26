package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
 * ViewModel para seleccionar purificadora
 */
class SeleccionarPurificadoraViewModel(
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    // Estado de carga
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Lista de purificadoras
    private val _purificadoras = MutableStateFlow<List<Purificadora>>(emptyList())
    val purificadoras: StateFlow<List<Purificadora>> = _purificadoras.asStateFlow()

    // Error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargarPurificadoras()
    }

    /**
     * Carga las purificadoras activas
     */
    fun cargarPurificadoras() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val purifs = purificadoraRepository.obtenerPurificadorasActivas()
                _purificadoras.value = purifs
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "Error al cargar purificadoras: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Selecciona una purificadora y guarda la preferencia
     */
    fun seleccionarPurificadora(purificadoraId: Int) {
        purificadoraRepository.seleccionarPurificadora(purificadoraId)
    }
}