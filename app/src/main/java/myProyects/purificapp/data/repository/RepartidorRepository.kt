package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.remote.RetrofitClient

class RepartidorRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerRepartidoresPorPurificadora(purificadoraId: Int): List<Repartidor> {
        return try {
            val response = apiService.getRepartidoresByPurificadora(purificadoraId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obtenerRepartidoresDisponibles(purificadoraId: Int): List<Repartidor> {
        return try {
            val response = apiService.getRepartidoresDisponibles(purificadoraId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obtenerRepartidor(repartidorId: Int): Repartidor? {
        return try {
            val response = apiService.getRepartidor(repartidorId)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun obtenerRepartidorPorUsuario(usuarioId: Int): Repartidor? {
        return try {
            val response = apiService.getRepartidorByUsuario(usuarioId)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Estas funciones (crear, actualizar) se manejan automáticamente en el backend
    // cuando se crean usuarios tipo repartidor o se asignan pedidos

    suspend fun crearRepartidor(repartidor: Repartidor): Int {
        return try {
            // Por ahora retorna 0 ya que el repartidor se crea automáticamente
            // en el backend cuando se registra un usuario tipo "repartidor"
            0
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    fun actualizarDisponibilidad(repartidorId: Int, disponible: Boolean): Boolean {
        // Esto se maneja automáticamente al asignar/completar pedidos
        return true
    }

    fun incrementarPedidosCompletados(repartidorId: Int): Boolean {
        // Esto se maneja automáticamente al marcar pedido como entregado
        return true
    }

    suspend fun obtenerEstadisticas(repartidorId: Int): RepartidorEstadisticas? {
        val repartidor = obtenerRepartidor(repartidorId) ?: return null
        // TODO: Agregar endpoint específico si necesitas datos en tiempo real
        return RepartidorEstadisticas(
            pedidosCompletados = repartidor.pedidosCompletados,
            pedidosActivos = 0,
            disponible = repartidor.disponible
        )
    }
}

data class RepartidorEstadisticas(
    val pedidosCompletados: Int,
    val pedidosActivos: Int,
    val disponible: Boolean
)