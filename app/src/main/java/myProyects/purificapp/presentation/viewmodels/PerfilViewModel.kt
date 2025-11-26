package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Usuario

/**
 * ViewModel para gestión de perfil de usuario
 */
class PerfilViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<PerfilUiState>(PerfilUiState.Idle)
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    // Usuario actual
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    init {
        cargarUsuarioActual()
    }

    /**
     * Carga el usuario actual
     */
    fun cargarUsuarioActual() {
        viewModelScope.launch {
            _usuario.value = authRepository.getCurrentUser()
        }
    }

    /**
     * Actualiza información del perfil
     */
    fun actualizarPerfil(
        nombre: String,
        telefono: String
    ) {
        viewModelScope.launch {
            val usuarioActual = _usuario.value

            if (usuarioActual == null) {
                _uiState.value = PerfilUiState.Error("No hay sesión activa")
                return@launch
            }

            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = PerfilUiState.Error("Ingresa tu nombre")
                    return@launch
                }
                telefono.isEmpty() -> {
                    _uiState.value = PerfilUiState.Error("Ingresa tu teléfono")
                    return@launch
                }
                telefono.length != 10 -> {
                    _uiState.value = PerfilUiState.Error("El teléfono debe tener 10 dígitos")
                    return@launch
                }
            }

            _uiState.value = PerfilUiState.Loading

            try {
                kotlinx.coroutines.delay(300)

                val usuarioActualizado = usuarioActual.copy(
                    nombre = nombre,
                    telefono = telefono
                )

                val success = authRepository.updateUser(usuarioActualizado)

                if (success) {
                    _usuario.value = usuarioActualizado
                    _uiState.value = PerfilUiState.UpdateSuccess("Perfil actualizado correctamente")
                } else {
                    _uiState.value = PerfilUiState.Error("Error al actualizar perfil")
                }

            } catch (e: Exception) {
                _uiState.value = PerfilUiState.Error("Error al actualizar: ${e.message}")
            }
        }
    }

    /**
     * Cambia la contraseña del usuario
     */
    fun cambiarPassword(
        passwordActual: String,
        passwordNuevo: String,
        passwordConfirmar: String
    ) {
        viewModelScope.launch {
            val usuarioActual = _usuario.value

            if (usuarioActual == null) {
                _uiState.value = PerfilUiState.Error("No hay sesión activa")
                return@launch
            }

            // Validaciones
            when {
                passwordActual.isEmpty() -> {
                    _uiState.value = PerfilUiState.Error("Ingresa la contraseña actual")
                    return@launch
                }
                passwordNuevo.length < 6 -> {
                    _uiState.value = PerfilUiState.Error("La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
                passwordNuevo != passwordConfirmar -> {
                    _uiState.value = PerfilUiState.Error("Las contraseñas no coinciden")
                    return@launch
                }
            }

            _uiState.value = PerfilUiState.Loading

            try {
                kotlinx.coroutines.delay(300)

                // Usar la API en lugar de comparar localmente
                val success = authRepository.cambiarPassword(
                    usuarioActual.id,
                    passwordActual,
                    passwordNuevo
                )

                if (success) {
                    _uiState.value = PerfilUiState.PasswordChanged("Contraseña actualizada correctamente")
                } else {
                    _uiState.value = PerfilUiState.Error("Contraseña actual incorrecta")
                }

            } catch (e: Exception) {
                _uiState.value = PerfilUiState.Error("Error: ${e.message}")
            }
        }
    }

    /**
     * Resetea el estado
     */
    fun resetUiState() {
        _uiState.value = PerfilUiState.Idle
    }
}

/**
 * Estados de UI del perfil
 */
sealed class PerfilUiState {
    object Idle : PerfilUiState()
    object Loading : PerfilUiState()
    data class UpdateSuccess(val message: String) : PerfilUiState()
    data class PasswordChanged(val message: String) : PerfilUiState()
    data class Error(val message: String) : PerfilUiState()
}