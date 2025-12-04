package myProyects.purificapp.presentation.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.RepartidorRepository

class EditarRepartidorViewModel(
    private val repartidorRepository: RepartidorRepository = RepartidorRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<EditarRepartidorUiState>(EditarRepartidorUiState.Idle)
    val uiState: StateFlow<EditarRepartidorUiState> = _uiState.asStateFlow()
    fun actualizarRepartidor(
        repartidorId: Int,
        nombre: String,
        telefono: String,
        zonaAsignada: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = EditarRepartidorUiState.Error("Ingresa el nombre completo")
                    return@launch
                }
                email.isEmpty() -> {
                    _uiState.value = EditarRepartidorUiState.Error("Ingresa el email")
                    return@launch
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _uiState.value = EditarRepartidorUiState.Error("Email no válido")
                    return@launch
                }
                telefono.isEmpty() -> {
                    _uiState.value = EditarRepartidorUiState.Error("Ingresa el teléfono")
                    return@launch
                }
                telefono.length != 10 -> {
                    _uiState.value = EditarRepartidorUiState.Error("El teléfono debe tener 10 dígitos")
                    return@launch
                }
                zonaAsignada.isEmpty() -> {
                    _uiState.value = EditarRepartidorUiState.Error("Selecciona una zona")
                    return@launch
                }
                password.isNotEmpty() && password.length < 6 -> {
                    _uiState.value = EditarRepartidorUiState.Error("La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
            }
            _uiState.value = EditarRepartidorUiState.Loading
            try {
                delay(300)

                val result = repartidorRepository.actualizarRepartidor(
                    repartidorId, nombre, telefono, zonaAsignada, email,
                    if (password.isEmpty()) null else password
                )

                result.onSuccess {
                    _uiState.value = EditarRepartidorUiState.Success
                }.onFailure { error ->
                    _uiState.value = EditarRepartidorUiState.Error(
                        error.message ?: "Error al actualizar"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = EditarRepartidorUiState.Error(e.message ?: "Error")
            }
        }
    }
    fun resetUiState() {
        _uiState.value = EditarRepartidorUiState.Idle
    }
}
sealed class EditarRepartidorUiState {
    object Idle : EditarRepartidorUiState()
    object Loading : EditarRepartidorUiState()
    object Success : EditarRepartidorUiState()
    data class Error(val message: String) : EditarRepartidorUiState()
}