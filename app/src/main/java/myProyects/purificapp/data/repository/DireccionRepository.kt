package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.remote.DireccionRequest
import myProyects.purificapp.data.remote.RetrofitClient

class DireccionRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerDireccionesUsuario(usuarioId: Int): List<Direccion> {
        return try {
            val response = apiService.getDireccionesUsuario(usuarioId)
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

    suspend fun obtenerDireccionPrincipal(usuarioId: Int): Direccion? {
        return try {
            val direcciones = obtenerDireccionesUsuario(usuarioId)
            direcciones.find { it.esPrincipal }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun obtenerDireccion(direccionId: Int): Direccion? {
        return try {
            val response = apiService.getDireccion(direccionId)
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

    suspend fun crearDireccion(direccion: Direccion) {
        try {
            val request = DireccionRequest(
                usuarioId = direccion.usuarioId,
                calleNumero = direccion.calleNumero,
                colonia = direccion.colonia,
                ciudad = direccion.ciudad,
                codigoPostal = direccion.codigoPostal,
                referencia = direccion.referencia,
                esPrincipal = direccion.esPrincipal
            )

            apiService.createDireccion(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun actualizarDireccion(direccion: Direccion): Boolean {
        return try {
            val request = DireccionRequest(
                usuarioId = direccion.usuarioId,
                calleNumero = direccion.calleNumero,
                colonia = direccion.colonia,
                ciudad = direccion.ciudad,
                codigoPostal = direccion.codigoPostal,
                referencia = direccion.referencia,
                esPrincipal = direccion.esPrincipal
            )

            val response = apiService.updateDireccion(direccion.id, request)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun eliminarDireccion(direccionId: Int): Boolean {
        return try {
            val response = apiService.deleteDireccion(direccionId)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun marcarComoPrincipal(direccionId: Int, usuarioId: Int): Boolean {
        return try {
            val body = mapOf("usuarioId" to usuarioId)
            val response = apiService.marcarComoPrincipal(direccionId, body)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun tieneDirecciones(usuarioId: Int): Boolean {
        // Esta función sincrónica ya no es tan útil con API
        // Puedes dejarla así o cambiarla a suspend
        return true
    }

    fun contarDirecciones(usuarioId: Int): Int {
        // Similar, sería mejor como suspend
        return 0
    }
}