package myProyects.purificapp.data.repository

import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.remote.*

class AuthRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun login(email: String, password: String): Usuario? {
        return try {
            val request = LoginRequest(email, password)
            val response = apiService.login(request)

            if (response.isSuccessful && response.body()?.success == true) {
                response.body()?.usuario
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun register(usuario: Usuario): Boolean {
        return try {
            val request = RegisterRequest(
                nombre = usuario.nombre,
                email = usuario.email,
                telefono = usuario.telefono,
                password = usuario.password,
                tipoUsuario = usuario.tipoUsuario
            )

            val response = apiService.register(request)
            response.isSuccessful && response.body()?.success == true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ⭐ NUEVO: Verificar si existe usuario por email
    suspend fun existeUsuarioPorEmail(email: String): Boolean {
        return try {
            val response = apiService.obtenerUsuarioPorEmail(email)
            response.isSuccessful && response.body() != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ⭐ NUEVO: Obtener usuario por email
    suspend fun obtenerUsuarioPorEmail(email: String): Usuario? {
        return try {
            val response = apiService.obtenerUsuarioPorEmail(email)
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

    fun getCurrentUser(): Usuario? {
        return MockData.usuarioActual
    }

    fun setCurrentUser(usuario: Usuario?) {
        MockData.usuarioActual = usuario
    }

    fun logout() {
        MockData.usuarioActual = null
        MockData.purificadoraSeleccionada = null
    }

    suspend fun updateUser(usuario: Usuario): Boolean {
        return try {
            val body = mapOf(
                "nombre" to usuario.nombre,
                "telefono" to usuario.telefono
            )

            val response = apiService.updateUsuario(usuario.id, body)

            if (response.isSuccessful) {
                MockData.usuarioActual = usuario
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Cambiar contraseña
     */
    suspend fun cambiarPassword(usuarioId: Int, passwordActual: String, passwordNuevo: String): Boolean {
        return try {
            val body = mapOf(
                "passwordActual" to passwordActual,
                "passwordNuevo" to passwordNuevo
            )

            val response = apiService.cambiarPassword(usuarioId, body)

            if (response.isSuccessful && response.body()?.success == true) {
                // Actualizar el usuario en memoria local
                MockData.usuarioActual?.let { usuario ->
                    MockData.usuarioActual = usuario.copy(password = passwordNuevo)
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}