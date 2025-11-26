package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.remote.RetrofitClient

/**
 * Repository para gestionar usuarios
 * Incluye cache para optimizar llamadas repetidas
 */
class UsuarioRepository {

    private val apiService = RetrofitClient.apiService

    // Cache simple para evitar múltiples llamadas a la API
    private val usuariosCache = mutableMapOf<Int, Usuario>()

    /**
     * Obtiene un usuario por ID (sin cache)
     */
    suspend fun obtenerUsuario(usuarioId: Int): Usuario? {
        return try {
            val response = apiService.getUsuario(usuarioId)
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

    /**
     * Obtiene un usuario por ID con cache
     * Útil para evitar múltiples llamadas al mismo usuario
     */
    suspend fun obtenerUsuarioConCache(usuarioId: Int): Usuario? {
        return usuariosCache[usuarioId] ?: obtenerUsuario(usuarioId)?.also {
            usuariosCache[usuarioId] = it
        }
    }

    /**
     * Obtiene múltiples usuarios por sus IDs
     * Retorna un mapa de ID -> Usuario
     */
    suspend fun obtenerUsuarios(usuarioIds: List<Int>): Map<Int, Usuario> {
        val resultado = mutableMapOf<Int, Usuario>()

        usuarioIds.distinct().forEach { id ->
            obtenerUsuarioConCache(id)?.let { usuario ->
                resultado[id] = usuario
            }
        }

        return resultado
    }

    /**
     * Limpia el cache de usuarios
     */
    fun limpiarCache() {
        usuariosCache.clear()
    }

    /**
     * Actualiza el cache con un usuario
     */
    fun actualizarCache(usuario: Usuario) {
        usuariosCache[usuario.id] = usuario
    }
}