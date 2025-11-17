package myProyects.purificapp.data.repository

import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.data.remote.RetrofitClient

class PurificadoraRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerPurificadorasActivas(): List<Purificadora> {
        return try {
            val response = apiService.getPurificadoras()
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

    suspend fun obtenerPurificadora(id: Int): Purificadora? {
        return try {
            val response = apiService.getPurificadora(id)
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

    suspend fun obtenerPurificadoraDeProveedor(proveedorId: Int): Purificadora? {
        return try {
            val response = apiService.getPurificadoraByProveedor(proveedorId)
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

    // Selección local (esto sí se mantiene en MockData)
    fun obtenerPurificadoraSeleccionada(): Int? {
        return MockData.purificadoraSeleccionada
    }

    fun seleccionarPurificadora(purificadoraId: Int) {
        MockData.purificadoraSeleccionada = purificadoraId
    }

    fun limpiarSeleccion() {
        MockData.purificadoraSeleccionada = null
    }

    fun hayPurificadoraSeleccionada(): Boolean {
        return MockData.purificadoraSeleccionada != null
    }
}