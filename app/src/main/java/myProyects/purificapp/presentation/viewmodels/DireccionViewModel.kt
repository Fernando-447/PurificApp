// presentation/viewmodels/DireccionViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.Direccion

/**
 * ViewModel para gestión de direcciones
 */
class DireccionViewModel(
    private val direccionRepository: DireccionRepository = DireccionRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<DireccionUiState>(DireccionUiState.Idle)
    val uiState: StateFlow<DireccionUiState> = _uiState.asStateFlow()

    // Lista de direcciones
    private val _direcciones = MutableStateFlow<List<Direccion>>(emptyList())
    val direcciones: StateFlow<List<Direccion>> = _direcciones.asStateFlow()

    // Dirección actual (para editar)
    private val _direccionActual = MutableStateFlow<Direccion?>(null)
    val direccionActual: StateFlow<Direccion?> = _direccionActual.asStateFlow()

    /**
     * Carga las direcciones de un usuario
     */
    fun cargarDirecciones(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.value = DireccionUiState.Loading

            try {
                kotlinx.coroutines.delay(200)
                val dirs = direccionRepository.obtenerDireccionesUsuario(usuarioId)
                _direcciones.value = dirs
                _uiState.value = DireccionUiState.Success
            } catch (e: Exception) {
                _uiState.value = DireccionUiState.Error("Error al cargar direcciones")
            }
        }
    }

    /**
     * Carga una dirección específica para editar
     */
    fun cargarDireccion(direccionId: Int) {
        viewModelScope.launch {
            val direccion = direccionRepository.obtenerDireccion(direccionId)
            _direccionActual.value = direccion
        }
    }

    /**
     * Crea una nueva dirección
     */
    fun crearDireccion(
        usuarioId: Int,
        calleNumero: String,
        colonia: String,
        ciudad: String,
        codigoPostal: String,
        referencia: String,
        esPrincipal: Boolean
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                calleNumero.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la calle y número")
                    return@launch
                }
                colonia.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la colonia")
                    return@launch
                }
                ciudad.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la ciudad")
                    return@launch
                }
                codigoPostal.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa el código postal")
                    return@launch
                }
                codigoPostal.length != 5 -> {
                    _uiState.value = DireccionUiState.Error("El código postal debe tener 5 dígitos")
                    return@launch
                }
            }

            _uiState.value = DireccionUiState.Loading

            try {
                kotlinx.coroutines.delay(300)

                val nuevaDireccion = Direccion(
                    usuarioId = usuarioId,
                    calleNumero = calleNumero,
                    colonia = colonia,
                    ciudad = ciudad,
                    codigoPostal = codigoPostal,
                    referencia = referencia,
                    esPrincipal = esPrincipal
                )

                direccionRepository.crearDireccion(nuevaDireccion)

                // Recargar direcciones
                cargarDirecciones(usuarioId)

                _uiState.value = DireccionUiState.Saved

            } catch (e: Exception) {
                _uiState.value = DireccionUiState.Error("Error al guardar dirección")
            }
        }
    }

    /**
     * Actualiza una dirección existente
     */
    fun actualizarDireccion(
        direccion: Direccion,
        calleNumero: String,
        colonia: String,
        ciudad: String,
        codigoPostal: String,
        referencia: String,
        esPrincipal: Boolean
    ) {
        viewModelScope.launch {
            // Validaciones (mismas que crear)
            when {
                calleNumero.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la calle y número")
                    return@launch
                }
                colonia.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la colonia")
                    return@launch
                }
                ciudad.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa la ciudad")
                    return@launch
                }
                codigoPostal.isEmpty() -> {
                    _uiState.value = DireccionUiState.Error("Ingresa el código postal")
                    return@launch
                }
                codigoPostal.length != 5 -> {
                    _uiState.value = DireccionUiState.Error("El código postal debe tener 5 dígitos")
                    return@launch
                }
            }

            _uiState.value = DireccionUiState.Loading

            try {
                kotlinx.coroutines.delay(300)

                val direccionActualizada = direccion.copy(
                    calleNumero = calleNumero,
                    colonia = colonia,
                    ciudad = ciudad,
                    codigoPostal = codigoPostal,
                    referencia = referencia,
                    esPrincipal = esPrincipal
                )

                direccionRepository.actualizarDireccion(direccionActualizada)

                // Si se marcó como principal, actualizar
                if (esPrincipal && !direccion.esPrincipal) {
                    direccionRepository.marcarComoPrincipal(direccion.id, direccion.usuarioId)
                }

                // Recargar
                cargarDirecciones(direccion.usuarioId)

                _uiState.value = DireccionUiState.Saved

            } catch (e: Exception) {
                _uiState.value = DireccionUiState.Error("Error al actualizar dirección")
            }
        }
    }

    /**
     * Elimina una dirección
     */
    fun eliminarDireccion(direccion: Direccion) {
        viewModelScope.launch {
            try {
                direccionRepository.eliminarDireccion(direccion.id)

                // Recargar
                cargarDirecciones(direccion.usuarioId)

                _uiState.value = DireccionUiState.Deleted

            } catch (e: Exception) {
                _uiState.value = DireccionUiState.Error("Error al eliminar dirección")
            }
        }
    }

    /**
     * Marca una dirección como principal
     */
    fun marcarComoPrincipal(direccionId: Int, usuarioId: Int) {
        viewModelScope.launch {
            try {
                direccionRepository.marcarComoPrincipal(direccionId, usuarioId)
                cargarDirecciones(usuarioId)
            } catch (e: Exception) {
                _uiState.value = DireccionUiState.Error("Error al actualizar")
            }
        }
    }

    /**
     * Resetea el estado
     */
    fun resetUiState() {
        _uiState.value = DireccionUiState.Idle
    }
}

/**
 * Estados de UI de direcciones
 */
sealed class DireccionUiState {
    object Idle : DireccionUiState()
    object Loading : DireccionUiState()
    object Success : DireccionUiState()
    object Saved : DireccionUiState()
    object Deleted : DireccionUiState()
    data class Error(val message: String) : DireccionUiState()
}