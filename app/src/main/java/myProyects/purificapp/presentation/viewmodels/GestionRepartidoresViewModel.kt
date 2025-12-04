package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository

class GestionRepartidoresViewModel(
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository(),
    private val usuarioRepository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _repartidores = MutableStateFlow<List<Repartidor>>(emptyList())
    val repartidores: StateFlow<List<Repartidor>> = _repartidores.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _usuariosMap = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
    val usuariosMap: StateFlow<Map<Int, Usuario>> = _usuariosMap.asStateFlow()

    suspend fun cargarRepartidores(proveedorId: Int) {
        _isLoading.value = true
        try {
            val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)
            if (purificadora != null) {
                val reps = repartidorRepository.obtenerRepartidoresPorPurificadora(purificadora.id)
                _repartidores.value = reps

                // Cargar usuarios de los repartidores
                val usuarios = mutableMapOf<Int, Usuario>()
                reps.forEach { rep ->
                    usuarioRepository.obtenerUsuario(rep.usuarioId)?.let { user ->
                        usuarios[user.id] = user
                    }
                }
                _usuariosMap.value = usuarios
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            _isLoading.value = false
        }
    }

    fun eliminarRepartidor(repartidorId: Int) {
        viewModelScope.launch {
            try {
                val result = repartidorRepository.eliminarRepartidor(repartidorId)

                if (result.isSuccess) {
                    // Recargar lista después de eliminar
                    val purificadoraId = MockData.usuarioActual?.id ?: return@launch
                    val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(purificadoraId)
                    if (purificadora != null) {
                        cargarRepartidores(purificadoraId)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}