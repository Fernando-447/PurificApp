package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository

class GestionRepartidoresViewModel(
    private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
    private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _repartidores = MutableStateFlow<List<Repartidor>>(emptyList())
    val repartidores: StateFlow<List<Repartidor>> = _repartidores.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun cargarRepartidores(proveedorId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

            if (purificadora != null) {
                val reps = repartidorRepository.obtenerRepartidoresPorPurificadora(purificadora.id)
                _repartidores.value = reps
            }

            _isLoading.value = false
        }
    }
}