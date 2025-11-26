package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository

/**
 * ViewModel para gestión de repartidores
 * ✅ COMPLETO con cache de usuarios
 */
class GestionRepartidoresViewModel(
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository(),
    private val usuarioRepository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _repartidores = MutableStateFlow<List<Repartidor>>(emptyList())
    val repartidores: StateFlow<List<Repartidor>> = _repartidores.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ✅ Cache de usuarios
    private val _usuariosCache = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
    val usuariosCache: StateFlow<Map<Int, Usuario>> = _usuariosCache.asStateFlow()

    fun cargarRepartidores(proveedorId: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

                if (purificadora != null) {
                    val reps = repartidorRepository.obtenerRepartidoresPorPurificadora(purificadora.id)
                    _repartidores.value = reps

                    // ✅ Cargar usuarios de los repartidores
                    val usuariosIds = reps.map { it.usuarioId }
                    val usuariosMap = usuarioRepository.obtenerUsuarios(usuariosIds)
                    _usuariosCache.value = usuariosMap
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ✅ Función para obtener usuario
    fun obtenerUsuario(usuarioId: Int): Usuario? {
        return _usuariosCache.value[usuarioId]
    }
}