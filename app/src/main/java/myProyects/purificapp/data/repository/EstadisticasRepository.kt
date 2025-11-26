package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.EstadisticasProveedor
import myProyects.purificapp.data.models.RepartidorRendimiento
import myProyects.purificapp.data.remote.RetrofitClient

class EstadisticasRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerEstadisticasPurificadora(purificadoraId: Int): EstadisticasProveedor? {
        return try {
            val response = apiService.getEstadisticasPurificadora(purificadoraId)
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

    suspend fun obtenerRendimientoRepartidores(purificadoraId: Int): List<RepartidorRendimiento> {
        return try {
            val response = apiService.getRendimientoRepartidores(purificadoraId)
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
}