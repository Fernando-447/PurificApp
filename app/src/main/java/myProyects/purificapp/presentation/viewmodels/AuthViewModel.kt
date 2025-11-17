// presentation/viewmodels/AuthViewModel.kt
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
 * ViewModel para manejo de autenticación
 * Maneja el estado de login/registro y comunica con el Repository
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // Estado de UI
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Usuario actual
    private val _currentUser = MutableStateFlow<Usuario?>(null)
    val currentUser: StateFlow<Usuario?> = _currentUser.asStateFlow()

    init {
        // Cargar usuario actual si existe
        _currentUser.value = authRepository.getCurrentUser()
    }

    /**
     * Intenta hacer login
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            // Validar campos
            if (email.isEmpty() || password.isEmpty()) {
                _uiState.value = AuthUiState.Error("Por favor completa todos los campos")
                return@launch
            }

            _uiState.value = AuthUiState.Loading

            // Simular delay de red (remover cuando uses API real)
            kotlinx.coroutines.delay(500)

            val usuario = authRepository.login(email, password)

            if (usuario != null) {
                authRepository.setCurrentUser(usuario)
                _currentUser.value = usuario
                _uiState.value = AuthUiState.Success(usuario)
            } else {
                _uiState.value = AuthUiState.Error("Correo o contraseña incorrectos")
            }
        }
    }

    /**
     * Registra un nuevo usuario
     */
    fun register(
        nombre: String,
        email: String,
        telefono: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() || email.isEmpty() || telefono.isEmpty() ||
                        password.isEmpty() || confirmPassword.isEmpty() -> {
                    _uiState.value = AuthUiState.Error("Por favor completa todos los campos")
                    return@launch
                }
                telefono.length != 10 -> {
                    _uiState.value = AuthUiState.Error("El teléfono debe tener 10 dígitos")
                    return@launch
                }
                password.length < 6 -> {
                    _uiState.value = AuthUiState.Error("La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
                password != confirmPassword -> {
                    _uiState.value = AuthUiState.Error("Las contraseñas no coinciden")
                    return@launch
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _uiState.value = AuthUiState.Error("Correo electrónico inválido")
                    return@launch
                }
            }

            _uiState.value = AuthUiState.Loading

            // Simular delay de red
            kotlinx.coroutines.delay(500)

            val nuevoUsuario = Usuario(
                nombre = nombre,
                email = email,
                telefono = telefono,
                password = password,
                tipoUsuario = "cliente",
                fechaRegistro = java.text.SimpleDateFormat("yyyy-MM-dd")
                    .format(java.util.Date())
            )

            val registroExitoso = authRepository.register(nuevoUsuario)

            if (registroExitoso) {
                // Auto-login después de registro
                login(email, password)
            } else {
                _uiState.value = AuthUiState.Error("El correo ya está registrado")
            }
        }
    }

    /**
     * Cierra la sesión
     */
    fun logout() {
        authRepository.logout()
        _currentUser.value = null
        _uiState.value = AuthUiState.Idle
    }

    /**
     * Actualiza el usuario actual
     */
    fun updateUser(usuario: Usuario) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val success = authRepository.updateUser(usuario)

            if (success) {
                _currentUser.value = usuario
                _uiState.value = AuthUiState.UpdateSuccess
            } else {
                _uiState.value = AuthUiState.Error("Error al actualizar perfil")
            }
        }
    }

    /**
     * Resetea el estado de UI
     */
    fun resetUiState() {
        _uiState.value = AuthUiState.Idle
    }
}

/**
 * Estados posibles de la UI de autenticación
 */
sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val usuario: Usuario) : AuthUiState()
    object UpdateSuccess : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}