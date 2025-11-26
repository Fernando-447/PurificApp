package myProyects.purificapp.presentation.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import java.text.SimpleDateFormat
import java.util.Date

class AgregarRepartidorViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<RepartidorFormUiState>(RepartidorFormUiState.Idle)
    val uiState: StateFlow<RepartidorFormUiState> = _uiState.asStateFlow()

    fun agregarRepartidor(
        proveedorId: Int,
        nombre: String,
        email: String,
        telefono: String,
        password: String,
        zonaAsignada: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = RepartidorFormUiState.Error("Ingresa el nombre completo")
                    return@launch
                }
                email.isEmpty() -> {
                    _uiState.value = RepartidorFormUiState.Error("Ingresa el correo electrónico")
                    return@launch
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _uiState.value = RepartidorFormUiState.Error("Correo electrónico inválido")
                    return@launch
                }
                telefono.isEmpty() -> {
                    _uiState.value = RepartidorFormUiState.Error("Ingresa el teléfono")
                    return@launch
                }
                telefono.length != 10 -> {
                    _uiState.value = RepartidorFormUiState.Error("El teléfono debe tener 10 dígitos")
                    return@launch
                }
                password.isEmpty() -> {
                    _uiState.value = RepartidorFormUiState.Error("Ingresa la contraseña")
                    return@launch
                }
                password.length < 6 -> {
                    _uiState.value = RepartidorFormUiState.Error("La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
                zonaAsignada.isEmpty() -> {
                    _uiState.value = RepartidorFormUiState.Error("Selecciona una zona")
                    return@launch
                }
                // ✅ CAMBIADO: Usar authRepository en lugar de MockData
                authRepository.existeUsuarioPorEmail(email) -> {
                    _uiState.value = RepartidorFormUiState.Error("El correo ya está registrado")
                    return@launch
                }
            }

            _uiState.value = RepartidorFormUiState.Loading

            try {
                delay(300)

                val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

                if (purificadora == null) {
                    _uiState.value = RepartidorFormUiState.Error("Error: No se encontró la purificadora")
                    return@launch
                }

                // Crear usuario repartidor
                val nuevoUsuario = Usuario(
                    nombre = nombre,
                    email = email,
                    telefono = telefono,
                    password = password,
                    tipoUsuario = "repartidor",
                    fechaRegistro = SimpleDateFormat("yyyy-MM-dd").format(Date())
                )

                val registroExitoso = authRepository.register(nuevoUsuario)

                if (!registroExitoso) {
                    _uiState.value = RepartidorFormUiState.Error("Error al crear usuario")
                    return@launch
                }

                // ✅ CAMBIADO: Obtener el usuario por email
                val usuarioCreado = authRepository.obtenerUsuarioPorEmail(email)

                if (usuarioCreado == null) {
                    _uiState.value = RepartidorFormUiState.Error("Error al recuperar usuario creado")
                    return@launch
                }

                // Crear registro de repartidor
                val nuevoRepartidor = Repartidor(
                    usuarioId = usuarioCreado.id,
                    purificadoraId = purificadora.id,
                    zonaAsignada = zonaAsignada,
                    disponible = true,
                    pedidosCompletados = 0
                )

                repartidorRepository.crearRepartidor(nuevoRepartidor)

                _uiState.value = RepartidorFormUiState.Success

            } catch (e: Exception) {
                _uiState.value = RepartidorFormUiState.Error("Error al guardar: ${e.message}")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = RepartidorFormUiState.Idle
    }
}

sealed class RepartidorFormUiState {
    object Idle : RepartidorFormUiState()
    object Loading : RepartidorFormUiState()
    object Success : RepartidorFormUiState()
    data class Error(val message: String) : RepartidorFormUiState()
}