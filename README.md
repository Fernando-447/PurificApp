# PurificApp - Aplicación Móvil

Aplicación móvil nativa Android para la venta y distribución de agua purificada. Permite a los usuarios realizar pedidos, rastrear repartidores y gestionar sus direcciones, mientras ofrece a los administradores y repartidores herramientas para gestionar el negocio.

## 📱 Características

*   **Login y Registro:** Acceso seguro para clientes y personal.
*   **Catálogo de Productos:** Visualización de garrafones y accesorios disponibles.
*   **Carrito de Compras:** Gestión de pedidos simple e intuitiva.
*   **Rastreo de Pedidos:** Estado del pedido en tiempo real.
*   **Gestión de Direcciones:** Guardado de múltiples direcciones de entrega.
*   **Perfil de Usuario:** Administración de datos personales.

## 🛠️ Tecnologías

*   **Lenguaje:** Kotlin
*   **UI Toolkit:** Jetpack Compose
*   **Arquitectura:** MVVM (Model-View-ViewModel)
*   **Networking:** Retrofit
*   **Inyección de Dependencias:** Hilt (si aplica) / Manual
*   **Mapas:** Google Maps SDK (si aplica)

## 📸 Capturas de Pantalla
| Login | Home Cliente | Pedidos |
|:---:|:---:|:---:|
|<img width="263" height="579" alt="image" src="https://github.com/user-attachments/assets/129efc9b-3c8e-403a-a57f-e0b6e0d21e7a" />|<img width="261" height="574" alt="image" src="https://github.com/user-attachments/assets/5d4a1005-6f6a-4048-a13d-d0e2845985bd" />|<img width="260" height="576" alt="image" src="https://github.com/user-attachments/assets/bdffd5d0-30cd-4ebf-81ba-1268f7d201c7" />|

Las capturas de pantalla del funcionamiento de la App se encuentran en la carpeta docs/screenshots.


## 2 ejemplos de código documentado
### Confirmación View Model
```kotlin
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.repository.PedidoRepository

/**
 * ViewModel para la pantalla de confirmación de pedido
 */
class ConfirmacionViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository(),
    private val direccionRepository: DireccionRepository = DireccionRepository()
) : ViewModel() {

    // Estado de carga
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Pedido
    private val _pedido = MutableStateFlow<Pedido?>(null)
    val pedido: StateFlow<Pedido?> = _pedido.asStateFlow()

    // Dirección de entrega
    private val _direccion = MutableStateFlow<Direccion?>(null)
    val direccion: StateFlow<Direccion?> = _direccion.asStateFlow()

    // Detalles del pedido
    private val _detalles = MutableStateFlow<List<DetallePedido>>(emptyList())
    val detalles: StateFlow<List<DetallePedido>> = _detalles.asStateFlow()

    /**
     * Carga toda la información del pedido
     */
    fun cargarPedido(pedidoId: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                // Cargar pedido
                val pedido = pedidoRepository.obtenerPedido(pedidoId)
                _pedido.value = pedido

                if (pedido != null) {
                    // Cargar dirección
                    val direccion = direccionRepository.obtenerDireccion(pedido.direccionId)
                    _direccion.value = direccion

                    // Cargar detalles
                    val detalles = pedidoRepository.obtenerDetallesPedido(pedidoId)
                    _detalles.value = detalles
                }

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Calcula la cantidad total de productos
     */
    fun getCantidadTotal(): Int {
        return _detalles.value.sumOf { it.cantidad }
    }
}
```

### Historial View Model
```kotlin
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.PedidoRepository

class HistorialViewModel(
    private val pedidoRepository: PedidoRepository = PedidoRepository()
) : ViewModel() {

    // Estado del usuario actual (obtenerlo de MockData por ahora)
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Lista de pedidos
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    // Estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensajes de error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Purificadora seleccionada (para navegación)
    val purificadoraSeleccionada: Int?
        get() = MockData.purificadoraSeleccionada

    init {
        // Cargar usuario actual desde MockData al inicializar
        _usuarioActual.value = MockData.usuarioActual
    }

    /**
     * Establece el usuario actual manualmente
     */
    fun setUsuarioActual(usuario: Usuario?) {
        _usuarioActual.value = usuario
    }

    /**
     * Carga los pedidos del cliente desde la API
     */
    fun cargarPedidos(clienteId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                println("Cargando pedidos para cliente: $clienteId")
                val pedidos = pedidoRepository.obtenerPedidosCliente(clienteId)
                println("Recibidos ${pedidos.size} pedidos")

                _pedidos.value = pedidos.sortedByDescending { it.fechaPedido }
            } catch (e: Exception) {
                println("Error cargando pedidos: ${e.message}")
                e.printStackTrace()
                _error.value = "Error al cargar pedidos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Recarga los pedidos
     */
    fun recargar(clienteId: Int) {
        cargarPedidos(clienteId)
    }
}
```

 
## Resultado de Pruebas con usuarios:
Se observa una alta satisfacción por parte de los usuarios.

<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153446" src="https://github.com/user-attachments/assets/550f8c36-edd2-47fd-a60e-aef00e319376" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153402" src="https://github.com/user-attachments/assets/f61eb9f5-8e59-4dd4-9248-e2bf8ebb262f" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153346" src="https://github.com/user-attachments/assets/d4e29d4a-e12a-4c29-9890-9637b9314320" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153252" src="https://github.com/user-attachments/assets/0f7e8bd0-8b7c-4e59-ad65-869763d73c28" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153229" src="https://github.com/user-attachments/assets/34cbf752-bc11-481c-bcfa-1b46d0d82e57" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153514" src="https://github.com/user-attachments/assets/dc466b13-0437-4dd7-8729-89a84463c023" />


## Equipo de Desarrollo o creador:
|Nombre|Correo electrónico|Número de teléfono|
|:---:|:---:|:---:|
|Vega Negrete Fernando|1224100720.fvn@gmail.com|4281273512|


## 🚀 Cómo Ejecutar

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/tu-usuario/PurificApp.git
    ```
2.  **Abrir en Android Studio:**
    Selecciona la carpeta raíz del proyecto.
3.  **Configurar API URL:**
    Si usas un dispositivo físico, asegúrate de que la URL base de Retrofit apunte a tu servidor local (IP) o a tu túnel de **Ngrok** (ej. `https://tu-url.ngrok-free.app`).
4.  **Sincronizar Gradle:**
    Espera a que se descarguen las dependencias.
4.  **Ejecutar:**
    Conecta un dispositivo físico o inicia un emulador y presiona "Run".

## 📄 Licencia

© 2025 Vega Negrete Fernando. Todos los derechos reservados.

Este proyecto fue desarrollado como parte del curso de Desarrollo de Aplicaciones Móviles en la UTNG.
El código fuente es privado y no se permite su uso, distribución o modificación sin autorización del autor.


## Todo el codigo del proyecto documentado

MockData.kt
```kotlin
package myProyects.purificapp.data.local

import myProyects.purificapp.data.models.Usuario

/**
* MockData - SIMPLIFICADO
*
* Ahora SOLO almacena:
* - Usuario actual (sesión local)
* - Purificadora seleccionada (preferencia local)
*
* Todo lo demás viene de la API a través de Repositories
  */
  object MockData {

  /**
    * Usuario actualmente autenticado
    * Se guarda aquí para mantener la sesión activa en memoria
      */
      var usuarioActual: Usuario? = null

  /**
    * ID de la purificadora seleccionada por el usuario
    * Se guarda para recordar la preferencia del cliente
      */
      var purificadoraSeleccionada: Int? = null

  // ========== TODO LO DEMÁS FUE ELIMINADO ==========
  // Los datos ahora vienen de la API:
  // - Usuarios → AuthRepository
  // - Productos → ProductoRepository
  // - Pedidos → PedidoRepository
  // - Direcciones → DireccionRepository
  // - Purificadoras → PurificadoraRepository
  // - Repartidores → RepartidorRepository
  }
```

package myProyects.purificapp.data.models

data class DetallePedido(
val id: Int = 0,
val pedidoId: Int,
val productoId: Int,
val cantidad: Int,
val precioUnitario: Double,
val subTotal: Double
)

package myProyects.purificapp.data.models

data class Direccion(
val id: Int = 0,
val usuarioId: Int,
val calleNumero: String,
val colonia: String,
val ciudad: String,
val codigoPostal: String,
val referencia: String = "",
val esPrincipal: Boolean = false
)

package myProyects.purificapp.data.models

data class EstadisticasProveedor(
val ventasTotales: Double,
val pedidosEntregados: Int,
val pedidosPendientes: Int,
val pedidosEnProceso: Int,
val pedidosCancelados: Int,
val clientesUnicos: Int,
val totalRepartidores: Int,
val productosMasVendidos: List<ProductoEstadistica>
)

data class ProductoEstadistica(
val nombre: String,
val cantidadVendida: Int
)

data class RepartidorRendimiento(
val nombre: String,
val pedidosCompletados: Int,
val pedidosActivos: Int,
val zonaAsignada: String,
val disponible: Boolean
)

package myProyects.purificapp.data.models

data class Pedido(
val id: Int = 0,
val clienteId: Int,
val purificadoraId: Int,
val repartidorId: Int? = null,
val direccionId: Int,
val total: Double,
val estado: String,
val fechaPedido: String,
val fechaEntrega: String? = null,
val tiempoEspera: Int = 30,
val referenciasAdicionales: String = ""
)

package myProyects.purificapp.data.models

data class PedidoHistorial(
val id: Int = 0,
val pedidoId: Int,
val estadoAnterior: String,
val estadoNuevo: String,
val fechaCambio: String,
val observaciones: String = ""
)

package myProyects.purificapp.data.models

data class Producto(
val id: Int = 0,
val purificadoraId: Int,
val nombre: String,
val descripcion: String,
val precio: Double,
val stock: Int = 0,
val activo: Boolean = true,
val fechaCreacion: String = ""
)

package myProyects.purificapp.data.models

data class Purificadora(
val id: Int = 0,
val nombre: String,
val descripcion: String,
val direccion: String,
val telefono: String,
val email: String,
val horarioAtencion: String,
val zonaCobertura: String,
val proveedorPrincipalId: Int, // Usuario dueño
val activo: Boolean = true,
val calificacion: Double = 0.0,
val totalPedidos: Int = 0,
val fechaRegistro: String = ""
)

package myProyects.purificapp.data.models

data class Repartidor(
val id: Int = 0,
val usuarioId: Int,
val purificadoraId: Int,
val zonaAsignada: String,
val disponible: Boolean = true,
val pedidosCompletados: Int = 0
)

package myProyects.purificapp.data.models

data class Usuario(
val id: Int = 0,
val nombre: String,
val email: String,
val telefono: String,
val password: String,
val tipoUsuario: String,
val fechaRegistro: String = ""
)

package myProyects.purificapp.data.remote

import myProyects.purificapp.data.models.*
import retrofit2.Response
import retrofit2.http.*

/**
* Interfaz con todos los endpoints de la API
  */
  interface ApiService {

  // ========== AUTH ==========

  @POST("auth/login")
  suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

  @POST("auth/register")
  suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

  @GET("auth/usuario/{id}")
  suspend fun getUsuario(@Path("id") id: Int): Response<Usuario>

  @PUT("auth/usuario/{id}")
  suspend fun updateUsuario(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<ApiResponse<Unit>>

  @PATCH("auth/usuario/{id}/password")
  suspend fun cambiarPassword(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<ApiResponse<Unit>>

  @GET("auth/usuario/email/{email}")
  suspend fun obtenerUsuarioPorEmail(@Path("email") email: String): Response<Usuario>

  // ========== PRODUCTOS ==========

  @GET("productos/purificadora/{id}")
  suspend fun getProductosPorPurificadora(@Path("id") id: Int): Response<List<Producto>>

  @GET("productos/purificadora/{id}/todos")
  suspend fun getTodosLosProductos(@Path("id") id: Int): Response<List<Producto>>

  @GET("productos/{id}")
  suspend fun getProducto(@Path("id") id: Int): Response<Producto>

  @POST("productos")
  suspend fun createProducto(@Body request: ProductoRequest): Response<Producto>

  @PUT("productos/{id}")
  suspend fun updateProducto(
  @Path("id") id: Int,
  @Body request: ProductoRequest
  ): Response<ApiResponse<Unit>>

  @DELETE("productos/{id}")
  suspend fun deleteProducto(@Path("id") id: Int): Response<ApiResponse<Unit>>

  @PATCH("productos/{id}/estado")
  suspend fun cambiarEstadoProducto(
  @Path("id") id: Int,
  @Body body: Map<String, Boolean>
  ): Response<ApiResponse<Unit>>

  // ========== DIRECCIONES ==========

  @GET("direcciones/usuario/{id}")
  suspend fun getDireccionesUsuario(@Path("id") id: Int): Response<List<Direccion>>

  @GET("direcciones/{id}")
  suspend fun getDireccion(@Path("id") id: Int): Response<Direccion>

  @POST("direcciones")
  suspend fun createDireccion(@Body request: DireccionRequest): Response<Direccion>

  @PUT("direcciones/{id}")
  suspend fun updateDireccion(
  @Path("id") id: Int,
  @Body request: DireccionRequest
  ): Response<ApiResponse<Unit>>

  @DELETE("direcciones/{id}")
  suspend fun deleteDireccion(@Path("id") id: Int): Response<ApiResponse<Unit>>

  @PATCH("direcciones/{id}/principal")
  suspend fun marcarComoPrincipal(
  @Path("id") id: Int,
  @Body body: Map<String, Int>
  ): Response<ApiResponse<Unit>>

  // ========== PEDIDOS ==========

  @POST("pedidos")
  suspend fun createPedido(@Body request: CrearPedidoRequest): Response<Pedido>

  @GET("pedidos/{id}")
  suspend fun getPedido(@Path("id") id: Int): Response<Pedido>

  @GET("pedidos/cliente/{id}")
  suspend fun getPedidosCliente(@Path("id") id: Int): Response<List<Pedido>>

  @GET("pedidos/purificadora/{id}/pendientes")
  suspend fun getPedidosPendientes(@Path("id") id: Int): Response<List<Pedido>>

  @GET("pedidos/repartidor/{id}")
  suspend fun getPedidosRepartidor(@Path("id") id: Int): Response<List<Pedido>>

  @GET("pedidos/{id}/detalles")
  suspend fun getDetallesPedido(@Path("id") id: Int): Response<List<DetallePedido>>

  @PATCH("pedidos/{id}/asignar-repartidor")
  suspend fun asignarRepartidor(
  @Path("id") id: Int,
  @Body body: Map<String, Int>
  ): Response<ApiResponse<Unit>>

  @PATCH("pedidos/{id}/estado")
  suspend fun actualizarEstadoPedido(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<ApiResponse<Unit>>

  @PATCH("pedidos/{id}/entregar")
  suspend fun marcarComoEntregado(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<ApiResponse<Unit>>

  @PATCH("pedidos/{id}/cancelar")
  suspend fun cancelarPedido(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<Map<String, Any>>

  // ========== PURIFICADORAS ==========

  @GET("purificadoras")
  suspend fun getPurificadoras(): Response<List<Purificadora>>

  @GET("purificadoras/{id}")
  suspend fun getPurificadora(@Path("id") id: Int): Response<Purificadora>

  @GET("purificadoras/proveedor/{id}")
  suspend fun getPurificadoraByProveedor(@Path("id") id: Int): Response<Purificadora>

  // ========== ESTADÍSTICAS ==========

  @GET("estadisticas/purificadora/{id}")
  suspend fun getEstadisticasPurificadora(@Path("id") id: Int): Response<EstadisticasProveedor>

  @GET("estadisticas/repartidores/{purificadoraId}")
  suspend fun getRendimientoRepartidores(@Path("purificadoraId") id: Int): Response<List<RepartidorRendimiento>>

  // ========== REPARTIDORES ==========
  @GET("repartidores/purificadora/{id}")
  suspend fun getRepartidoresByPurificadora(@Path("id") id: Int): Response<List<Repartidor>>
  @GET("repartidores/purificadora/{id}/disponibles")
  suspend fun getRepartidoresDisponibles(@Path("id") id: Int): Response<List<Repartidor>>
  @GET("repartidores/{id}")
  suspend fun getRepartidor(@Path("id") id: Int): Response<Repartidor>
  @GET("repartidores/usuario/{id}")
  suspend fun getRepartidorByUsuario(@Path("id") id: Int): Response<Repartidor>
  @PUT("repartidores/{id}")
  suspend fun actualizarRepartidor(
  @Path("id") id: Int,
  @Body body: Map<String, String>
  ): Response<Map<String, String>>
  @DELETE("repartidores/{id}")
  suspend fun eliminarRepartidor(@Path("id") id: Int): Response<Map<String, String>>
  }

// ========== MODELOS AUXILIARES ==========

data class LoginRequest(
val email: String,
val password: String
)

data class LoginResponse(
val success: Boolean,
val message: String,
val usuario: Usuario? = null
)

data class RegisterRequest(
val nombre: String,
val email: String,
val telefono: String,
val password: String,
val tipoUsuario: String = "cliente"
)

data class ProductoRequest(
val purificadoraId: Int,
val nombre: String,
val descripcion: String,
val precio: Double,
val stock: Int
)

data class DireccionRequest(
val usuarioId: Int,
val calleNumero: String,
val colonia: String,
val ciudad: String,
val codigoPostal: String,
val referencia: String = "",
val esPrincipal: Boolean = false
)

data class CrearPedidoRequest(
val clienteId: Int,
val purificadoraId: Int,
val direccionId: Int,
val productoId: Int,
val cantidad: Int,
val referenciasAdicionales: String = ""
)

data class ApiResponse<T>(
val success: Boolean,
val message: String,
val data: T? = null
)

package myProyects.purificapp.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Emulador Android: usa 10.0.2.2
    // Dispositivo físico: usa la IP de tu PC (ej: 192.168.1.100)
    private const val BASE_URL = "https://thiolic-mavis-faunal.ngrok-free.dev/api/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}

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

package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.PedidoHistorial
import myProyects.purificapp.data.remote.CrearPedidoRequest
import myProyects.purificapp.data.remote.RetrofitClient

class PedidoRepository {

    private val apiService = RetrofitClient.apiService

    // ========== CREAR PEDIDOS ==========

    suspend fun crearPedido(pedido: Pedido, detalles: List<DetallePedido>): Int {
        return try {
            // Convertir al formato que espera la API
            val detalle = detalles.firstOrNull() ?: return 0

            val request = CrearPedidoRequest(
                clienteId = pedido.clienteId,
                purificadoraId = pedido.purificadoraId,
                direccionId = pedido.direccionId,
                productoId = detalle.productoId,
                cantidad = detalle.cantidad,
                referenciasAdicionales = pedido.referenciasAdicionales
            )

            val response = apiService.createPedido(request)
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.id
            } else {
                0
            }
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    // ========== CONSULTAR PEDIDOS ==========

    suspend fun obtenerPedidosCliente(clienteId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosCliente(clienteId)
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

    suspend fun obtenerPedidosPendientes(purificadoraId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosPendientes(purificadoraId)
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

    suspend fun obtenerPedidosRepartidor(repartidorId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosRepartidor(repartidorId)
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

    suspend fun obtenerPedidosActivosRepartidor(usuarioId: Int): List<Pedido> {
        // Usa el mismo endpoint que obtenerPedidosRepartidor
        return obtenerPedidosRepartidor(usuarioId)
    }

    suspend fun obtenerPedido(pedidoId: Int): Pedido? {
        return try {
            val response = apiService.getPedido(pedidoId)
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

    // ========== DETALLES DE PEDIDO ==========

    suspend fun obtenerDetallesPedido(pedidoId: Int): List<DetallePedido> {
        return try {
            val response = apiService.getDetallesPedido(pedidoId)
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

    // ========== HISTORIAL ==========

    suspend fun obtenerHistorialPedido(pedidoId: Int): List<PedidoHistorial> {
        // El backend no tiene endpoint de historial todavía
        // Por ahora devuelve lista vacía
        // TODO: Agregar endpoint en backend si es necesario
        return emptyList()
    }

    // ========== ACTUALIZAR ESTADO ==========

    suspend fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        try {
            val body = mapOf("repartidorId" to repartidorId)
            apiService.asignarRepartidor(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun actualizarEstadoPedido(
        pedidoId: Int,
        nuevoEstado: String,
        observaciones: String = ""
    ) {
        try {
            val body = mapOf(
                "estado" to nuevoEstado,
                "observaciones" to observaciones
            )
            apiService.actualizarEstadoPedido(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun marcarComoEntregado(pedidoId: Int, observaciones: String = "") {
        try {
            val body = mapOf("observaciones" to observaciones)
            apiService.marcarComoEntregado(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun cancelarPedido(pedidoId: Int, motivo: String): Result<String> {
        return try {
            val body = mapOf("motivo" to motivo)
            val response = apiService.cancelarPedido(pedidoId, body)

            if (response.isSuccessful) {
                val result = response.body()
                if (result?.get("success") == "true") {  // Cambio aquí
                    Result.success(result["message"] as? String ?: "Pedido cancelado exitosamente")
                } else {
                    Result.failure(Exception(result?.get("error") as? String ?: "Error al cancelar"))
                }
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ========== ESTADÍSTICAS ==========

    suspend fun obtenerTotalGastado(clienteId: Int): Double {
        return try {
            val pedidos = obtenerPedidosCliente(clienteId)
            pedidos.filter { it.estado == "Entregado" }.sumOf { it.total }
        } catch (e: Exception) {
            0.0
        }
    }

    suspend fun obtenerTotalPedidos(clienteId: Int): Int {
        return try {
            val pedidos = obtenerPedidosCliente(clienteId)
            pedidos.size
        } catch (e: Exception) {
            0
        }
    }
}

package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.remote.ProductoRequest
import myProyects.purificapp.data.remote.RetrofitClient

class ProductoRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerProductosPorPurificadora(purificadoraId: Int): List<Producto> {
        return try {
            val response = apiService.getProductosPorPurificadora(purificadoraId)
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

    suspend fun obtenerTodosLosProductosPorPurificadora(purificadoraId: Int): List<Producto> {
        return try {
            val response = apiService.getTodosLosProductos(purificadoraId)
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

    suspend fun obtenerProducto(productoId: Int): Producto? {
        return try {
            val response = apiService.getProducto(productoId)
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

    suspend fun crearProducto(producto: Producto): Int {
        return try {
            val request = ProductoRequest(
                purificadoraId = producto.purificadoraId,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                precio = producto.precio,
                stock = producto.stock
            )

            val response = apiService.createProducto(request)
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.id
            } else {
                0
            }
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    suspend fun actualizarProducto(producto: Producto): Boolean {
        return try {
            val request = ProductoRequest(
                purificadoraId = producto.purificadoraId,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                precio = producto.precio,
                stock = producto.stock
            )

            val response = apiService.updateProducto(producto.id, request)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun eliminarProducto(productoId: Int): Boolean {
        return try {
            val response = apiService.deleteProducto(productoId)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun cambiarEstadoProducto(productoId: Int, activo: Boolean): Boolean {
        return try {
            val body = mapOf("activo" to activo)
            val response = apiService.cambiarEstadoProducto(productoId, body)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun reducirStock(productoId: Int, cantidad: Int): Boolean {
        // Esto se maneja automáticamente en el backend al crear pedido
        return true
    }
}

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

    suspend fun actualizarRepartidor(
        id: Int,
        nombre: String,
        telefono: String,
        zonaAsignada: String,
        email: String,
        password: String? = null
    ): Result<String> {
        return try {
            val body = mutableMapOf(
                "nombre" to nombre,
                "telefono" to telefono,
                "zonaAsignada" to zonaAsignada,
                "email" to email
            )

            // Solo incluir password si tiene valor
            if (!password.isNullOrEmpty()) {
                body["password"] = password
            }

            val response = apiService.actualizarRepartidor(id, body)

            if (response.isSuccessful) {
                val result = response.body()
                if (result?.get("success") == "true") {
                    Result.success(result["message"] ?: "Repartidor actualizado")
                } else {
                    Result.failure(Exception(result?.get("error") ?: "Error al actualizar"))
                }
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    suspend fun eliminarRepartidor(id: Int): Result<String> {
        return try {
            val response = apiService.eliminarRepartidor(id)

            if (response.isSuccessful) {
                val result = response.body()
                if (result?.get("success") == "true") {
                    Result.success(result["message"] ?: "Repartidor eliminado")
                } else {
                    Result.failure(Exception(result?.get("error") ?: "Error al eliminar"))
                }
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

data class RepartidorEstadisticas(
val pedidosCompletados: Int,
val pedidosActivos: Int,
val disponible: Boolean
)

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

package myProyects.purificapp.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
* Efecto Shimmer - Animación de carga
  */
  @Composable
  fun shimmerBrush(showShimmer: Boolean = true, targetValue: Float = 1000f): Brush {
  return if (showShimmer) {
  val shimmerColors = listOf(
  Color.LightGray.copy(alpha = 0.6f),
  Color.LightGray.copy(alpha = 0.2f),
  Color.LightGray.copy(alpha = 0.6f),
  )

       val transition = rememberInfiniteTransition(label = "shimmer")
       val translateAnimation = transition.animateFloat(
           initialValue = 0f,
           targetValue = targetValue,
           animationSpec = infiniteRepeatable(
               animation = tween(800),
               repeatMode = RepeatMode.Restart
           ),
           label = "shimmer"
       )

       Brush.linearGradient(
           colors = shimmerColors,
           start = Offset.Zero,
           end = Offset(x = translateAnimation.value, y = translateAnimation.value)
       )
  } else {
  Brush.linearGradient(
  colors = listOf(Color.Transparent, Color.Transparent),
  start = Offset.Zero,
  end = Offset.Zero
  )
  }
  }

/**
* Skeleton para ProductoCard
  */
  @Composable
  fun ShimmerProductoCard() {
  Card(
  modifier = Modifier.fillMaxWidth(),
  elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
  ) {
  Row(
  modifier = Modifier
  .fillMaxWidth()
  .padding(16.dp),
  verticalAlignment = Alignment.CenterVertically
  ) {
  // Icono circular
  Box(
  modifier = Modifier
  .size(48.dp)
  .clip(CircleShape)
  .background(shimmerBrush())
  )

           Spacer(modifier = Modifier.width(16.dp))

           Column(modifier = Modifier.weight(1f)) {
               // Línea de título
               Box(
                   modifier = Modifier
                       .fillMaxWidth(0.7f)
                       .height(20.dp)
                       .clip(RoundedCornerShape(4.dp))
                       .background(shimmerBrush())
               )

               Spacer(modifier = Modifier.height(8.dp))

               // Línea de descripción
               Box(
                   modifier = Modifier
                       .fillMaxWidth(0.5f)
                       .height(16.dp)
                       .clip(RoundedCornerShape(4.dp))
                       .background(shimmerBrush())
               )
           }

           Spacer(modifier = Modifier.width(16.dp))

           // Precio
           Box(
               modifier = Modifier
                   .width(60.dp)
                   .height(24.dp)
                   .clip(RoundedCornerShape(4.dp))
                   .background(shimmerBrush())
           )
       }

       Spacer(modifier = Modifier.height(12.dp))

       // Botón
       Box(
           modifier = Modifier
               .fillMaxWidth()
               .padding(horizontal = 16.dp)
               .height(40.dp)
               .clip(RoundedCornerShape(8.dp))
               .background(shimmerBrush())
       )

       Spacer(modifier = Modifier.height(16.dp))
  }
  }

/**
* Skeleton para PedidoCard
  */
  @Composable
  fun ShimmerPedidoCard() {
  Card(
  modifier = Modifier.fillMaxWidth(),
  elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
  ) {
  Column(modifier = Modifier.padding(16.dp)) {
  Row(
  modifier = Modifier.fillMaxWidth(),
  horizontalArrangement = Arrangement.SpaceBetween
  ) {
  Box(
  modifier = Modifier
  .width(100.dp)
  .height(20.dp)
  .clip(RoundedCornerShape(4.dp))
  .background(shimmerBrush())
  )

               Box(
                   modifier = Modifier
                       .width(80.dp)
                       .height(20.dp)
                       .clip(RoundedCornerShape(8.dp))
                       .background(shimmerBrush())
               )
           }

           Spacer(modifier = Modifier.height(12.dp))

           repeat(3) {
               Box(
                   modifier = Modifier
                       .fillMaxWidth(if (it == 2) 0.6f else 0.8f)
                       .height(16.dp)
                       .clip(RoundedCornerShape(4.dp))
                       .background(shimmerBrush())
               )
               Spacer(modifier = Modifier.height(8.dp))
           }

           Spacer(modifier = Modifier.height(12.dp))

           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.spacedBy(8.dp)
           ) {
               Box(
                   modifier = Modifier
                       .weight(1f)
                       .height(36.dp)
                       .clip(RoundedCornerShape(8.dp))
                       .background(shimmerBrush())
               )
               Box(
                   modifier = Modifier
                       .weight(1f)
                       .height(36.dp)
                       .clip(RoundedCornerShape(8.dp))
                       .background(shimmerBrush())
               )
           }
       }
  }
  }

/**
* Skeleton para DireccionCard
  */
  @Composable
  fun ShimmerDireccionCard() {
  Card(
  modifier = Modifier.fillMaxWidth(),
  elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
  Column(modifier = Modifier.padding(16.dp)) {
  Row(verticalAlignment = Alignment.CenterVertically) {
  Box(
  modifier = Modifier
  .size(24.dp)
  .clip(CircleShape)
  .background(shimmerBrush())
  )
  Spacer(modifier = Modifier.width(8.dp))
  Box(
  modifier = Modifier
  .width(100.dp)
  .height(16.dp)
  .clip(RoundedCornerShape(4.dp))
  .background(shimmerBrush())
  )
  }

           Spacer(modifier = Modifier.height(12.dp))

           repeat(3) {
               Box(
                   modifier = Modifier
                       .fillMaxWidth(if (it == 2) 0.7f else 0.9f)
                       .height(16.dp)
                       .clip(RoundedCornerShape(4.dp))
                       .background(shimmerBrush())
               )
               Spacer(modifier = Modifier.height(8.dp))
           }
       }
  }
  }

/**
* EJEMPLO DE USO:
*
* when (uiState) {
*     is Loading -> {
*         repeat(5) {
*             ShimmerProductoCard()
*             Spacer(modifier = Modifier.height(12.dp))
*         }
*     }
*     is Success -> {
*         items(productos) { producto ->
*             ProductoCard(producto)
*         }
*     }
* }
  */

package myProyects.purificapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
* Navigation Guards - Verifican permisos antes de acceder a rutas
* ACTUALIZADO: Ya no usa MockData, usa Repositories
  */

/**
* Guard para rutas que requieren autenticación
  */
  @Composable
  fun RequireAuth(
  navController: NavController,
  authRepository: AuthRepository = AuthRepository(),
  content: @Composable () -> Unit
  ) {
  val usuario = authRepository.getCurrentUser()

  LaunchedEffect(usuario) {
  if (usuario == null) {
  navController.navigate("welcome") {
  popUpTo("welcome") { inclusive = true }
  }
  }
  }

  if (usuario != null) {
  content()
  }
  }

/**
* Guard para rutas de CLIENTE
  */
  @Composable
  fun RequireCliente(
  navController: NavController,
  authRepository: AuthRepository = AuthRepository(),
  content: @Composable () -> Unit
  ) {
  val usuario = authRepository.getCurrentUser()

  LaunchedEffect(usuario) {
  when {
  usuario == null -> {
  navController.navigate("welcome") {
  popUpTo("welcome") { inclusive = true }
  }
  }
  usuario.tipoUsuario != "cliente" -> {
  redirectToCorrectPanel(navController, usuario, authRepository)
  }
  }
  }

  if (usuario?.tipoUsuario == "cliente") {
  content()
  }
  }

/**
* Guard para rutas de PROVEEDOR
  */
  @Composable
  fun RequireProveedor(
  navController: NavController,
  authRepository: AuthRepository = AuthRepository(),
  content: @Composable () -> Unit
  ) {
  val usuario = authRepository.getCurrentUser()

  LaunchedEffect(usuario) {
  when {
  usuario == null -> {
  navController.navigate("welcome") {
  popUpTo("welcome") { inclusive = true }
  }
  }
  usuario.tipoUsuario != "proveedor" -> {
  redirectToCorrectPanel(navController, usuario, authRepository)
  }
  }
  }

  if (usuario?.tipoUsuario == "proveedor") {
  content()
  }
  }

/**
* Guard para rutas de REPARTIDOR
  */
  @Composable
  fun RequireRepartidor(
  navController: NavController,
  authRepository: AuthRepository = AuthRepository(),
  content: @Composable () -> Unit
  ) {
  val usuario = authRepository.getCurrentUser()

  LaunchedEffect(usuario) {
  when {
  usuario == null -> {
  navController.navigate("welcome") {
  popUpTo("welcome") { inclusive = true }
  }
  }
  usuario.tipoUsuario != "repartidor" -> {
  redirectToCorrectPanel(navController, usuario, authRepository)
  }
  }
  }

  if (usuario?.tipoUsuario == "repartidor") {
  content()
  }
  }

/**
* Redirige al usuario a su panel correspondiente
  */
  private fun redirectToCorrectPanel(
  navController: NavController,
  usuario: Usuario,
  authRepository: AuthRepository = AuthRepository()
  ) {
  val purificadoraRepository = PurificadoraRepository()

  when (usuario.tipoUsuario) {
  "cliente" -> {
  val purificadoraId = purificadoraRepository.obtenerPurificadoraSeleccionada()
  if (purificadoraId != null) {
  navController.navigate("catalogo/$purificadoraId") {
  popUpTo("catalogo/$purificadoraId") { inclusive = true }
  }
  } else {
  navController.navigate("seleccionar_purificadora") {
  popUpTo("seleccionar_purificadora") { inclusive = true }
  }
  }
  }
  "proveedor" -> {
  navController.navigate("proveedor") {
  popUpTo("proveedor") { inclusive = true }
  }
  }
  "repartidor" -> {
  navController.navigate("repartidor") {
  popUpTo("repartidor") { inclusive = true }
  }
  }
  }
  }
  package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.DireccionViewModel
import myProyects.purificapp.presentation.viewmodels.DireccionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarDireccionScreen(
navController: NavController,
viewModel: DireccionViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()
val direcciones by viewModel.direcciones.collectAsState()

    var calleNumero by remember { mutableStateOf("") }
    var colonia by remember { mutableStateOf("") }
    var ciudad by remember { mutableStateOf("Dolores Hidalgo") }
    var codigoPostal by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var esPrincipal by remember { mutableStateOf(direcciones.isEmpty()) }

    // Cargar direcciones para saber si es la primera
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDirecciones(it.id)
        }
    }

    // Actualizar esPrincipal si es la primera dirección
    LaunchedEffect(direcciones) {
        if (direcciones.isEmpty()) {
            esPrincipal = true
        }
    }

    // Navegar de regreso cuando se guarde exitosamente
    LaunchedEffect(uiState) {
        if (uiState is DireccionUiState.Saved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Dirección") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.AddLocation,
                null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = calleNumero,
                onValueChange = {
                    calleNumero = it
                    viewModel.resetUiState()
                },
                label = { Text("Calle y número") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Home, null) },
                enabled = uiState !is DireccionUiState.Loading,
                placeholder = { Text("Ej: Av. Juárez #123") },
                isError = uiState is DireccionUiState.Error && calleNumero.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = colonia,
                onValueChange = {
                    colonia = it
                    viewModel.resetUiState()
                },
                label = { Text("Colonia") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.LocationCity, null) },
                enabled = uiState !is DireccionUiState.Loading,
                isError = uiState is DireccionUiState.Error && colonia.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = ciudad,
                onValueChange = {
                    ciudad = it
                    viewModel.resetUiState()
                },
                label = { Text("Ciudad") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                enabled = uiState !is DireccionUiState.Loading,
                isError = uiState is DireccionUiState.Error && ciudad.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = codigoPostal,
                onValueChange = {
                    if (it.length <= 5 && it.all { char -> char.isDigit() }) {
                        codigoPostal = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Código Postal") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Pin, null) },
                enabled = uiState !is DireccionUiState.Loading,
                placeholder = { Text("5 dígitos") },
                isError = uiState is DireccionUiState.Error && codigoPostal.length != 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = referencia,
                onValueChange = {
                    referencia = it
                    viewModel.resetUiState()
                },
                label = { Text("Referencias (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                leadingIcon = { Icon(Icons.Default.Description, null) },
                enabled = uiState !is DireccionUiState.Loading,
                placeholder = { Text("Color de casa, entre qué calles, etc.") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (direcciones.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = esPrincipal,
                            onCheckedChange = { esPrincipal = it },
                            enabled = uiState !is DireccionUiState.Loading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Establecer como dirección principal",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Esta será tu dirección predeterminada",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            if (uiState is DireccionUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            (uiState as DireccionUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    usuario?.let {
                        viewModel.crearDireccion(
                            usuarioId = it.id,
                            calleNumero = calleNumero,
                            colonia = colonia,
                            ciudad = ciudad,
                            codigoPostal = codigoPostal,
                            referencia = referencia,
                            esPrincipal = esPrincipal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is DireccionUiState.Loading
            ) {
                if (uiState is DireccionUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Save, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Dirección", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cancelar", fontSize = 18.sp)
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.AgregarProductoViewModel

sealed class ProductoUiState {
object Idle : ProductoUiState()
object Loading : ProductoUiState()
object Success : ProductoUiState()
data class Error(val message: String) : ProductoUiState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProductoScreen(
navController: NavController,
viewModel: AgregarProductoViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }

    // Navegar de regreso cuando se guarde
    LaunchedEffect(uiState) {
        if (uiState is ProductoUiState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Inventory,
                null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    viewModel.resetUiState()
                },
                label = { Text("Nombre del producto") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.WaterDrop, null) },
                enabled = uiState !is ProductoUiState.Loading,
                isError = uiState is ProductoUiState.Error && nombre.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    descripcion = it
                    viewModel.resetUiState()
                },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                leadingIcon = { Icon(Icons.Default.Description, null) },
                enabled = uiState !is ProductoUiState.Loading,
                isError = uiState is ProductoUiState.Error && descripcion.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                        precio = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                enabled = uiState !is ProductoUiState.Loading,
                prefix = { Text("$") },
                isError = uiState is ProductoUiState.Error && precio.isEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = stock,
                onValueChange = {
                    if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                        stock = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Stock inicial") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Inventory2, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = uiState !is ProductoUiState.Loading,
                suffix = { Text("unidades") },
                isError = uiState is ProductoUiState.Error && stock.isEmpty()
            )

            if (uiState is ProductoUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            (uiState as ProductoUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    usuario?.let {
                        viewModel.agregarProducto(
                            proveedorId = it.id,
                            nombre = nombre,
                            descripcion = descripcion,
                            precio = precio,
                            stock = stock
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is ProductoUiState.Loading
            ) {
                if (uiState is ProductoUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Save, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Producto", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cancelar", fontSize = 18.sp)
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.AgregarRepartidorViewModel
import myProyects.purificapp.presentation.viewmodels.RepartidorFormUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarRepartidorScreen(
navController: NavController,
viewModel: AgregarRepartidorViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var zonaAsignada by remember { mutableStateOf("") }

    val zonasDisponibles = listOf("Centro", "Norte", "Sur", "Este", "Oeste")
    var expanded by remember { mutableStateOf(false) }

    // Navegar de regreso cuando se guarde
    LaunchedEffect(uiState) {
        if (uiState is RepartidorFormUiState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Repartidor") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.PersonAdd,
                null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    "Se creará una cuenta de usuario tipo repartidor",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    viewModel.resetUiState()
                },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, null) },
                enabled = uiState !is RepartidorFormUiState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.resetUiState()
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Email, null) },
                enabled = uiState !is RepartidorFormUiState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        telefono = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                enabled = uiState !is RepartidorFormUiState.Loading,
                placeholder = { Text("10 dígitos") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.resetUiState()
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                enabled = uiState !is RepartidorFormUiState.Loading,
                supportingText = { Text("Mínimo 6 caracteres") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = zonaAsignada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Zona asignada") },
                    trailingIcon = {
                        Icon(
                            if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    leadingIcon = { Icon(Icons.Default.Map, null) },
                    enabled = uiState !is RepartidorFormUiState.Loading
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    zonasDisponibles.forEach { zona ->
                        DropdownMenuItem(
                            text = { Text(zona) },
                            onClick = {
                                zonaAsignada = zona
                                expanded = false
                                viewModel.resetUiState()
                            }
                        )
                    }
                }
            }

            if (uiState is RepartidorFormUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            (uiState as RepartidorFormUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    usuario?.let {
                        viewModel.agregarRepartidor(
                            proveedorId = it.id,
                            nombre = nombre,
                            email = email,
                            telefono = telefono,
                            password = password,
                            zonaAsignada = zonaAsignada
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is RepartidorFormUiState.Loading
            ) {
                if (uiState is RepartidorFormUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Save, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Repartidor", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cancelar", fontSize = 18.sp)
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.presentation.viewmodels.CatalogoViewModel
import myProyects.purificapp.presentation.viewmodels.CatalogoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
navController: NavController,
purificadoraId: Int,
viewModel: CatalogoViewModel = viewModel()
) {
val uiState by viewModel.uiState.collectAsState()
val purificadora by viewModel.purificadora.collectAsState()
val productos by viewModel.productos.collectAsState()

    var showMenuDrawer by remember { mutableStateOf(false) }

    // Cargar datos al iniciar
    LaunchedEffect(purificadoraId) {
        viewModel.cargarProductos(purificadoraId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Catálogo de Productos")
                        purificadora?.let {
                            Text(
                                it.nombre,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showMenuDrawer = true }) {
                        Icon(Icons.Default.Menu, "Menu")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("historial") }) {
                        Icon(Icons.Default.History, "Historial")
                    }
                    IconButton(onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is CatalogoUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is CatalogoUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay productos disponibles", fontSize = 18.sp)
                    }
                }
            }

            is CatalogoUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as CatalogoUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is CatalogoUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(productos) { producto ->
                        ProductoCard(
                            producto = producto,
                            purificadoraId = purificadoraId,
                            navController = navController
                        )
                    }
                }
            }
        }
    }

    // Menú lateral
    if (showMenuDrawer) {
        ModalBottomSheet(
            onDismissRequest = { showMenuDrawer = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    "Menú",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                MenuOption(
                    icon = Icons.Default.Store,
                    text = "Cambiar de Purificadora",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("seleccionar_purificadora")
                    }
                )

                MenuOption(
                    icon = Icons.Default.Person,
                    text = "Mi Perfil",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("perfil")
                    }
                )

                MenuOption(
                    icon = Icons.Default.LocationOn,
                    text = "Mis Direcciones",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("mis_direcciones")
                    }
                )

                MenuOption(
                    icon = Icons.Default.History,
                    text = "Historial de Pedidos",
                    onClick = {
                        showMenuDrawer = false
                        navController.navigate("historial")
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                MenuOption(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    text = "Cerrar Sesión",
                    onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MenuOption(
icon: ImageVector,
text: String,
onClick: () -> Unit
) {
Card(
modifier = Modifier
.fillMaxWidth()
.padding(vertical = 4.dp),
onClick = onClick
) {
Row(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
verticalAlignment = Alignment.CenterVertically
) {
Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
Spacer(modifier = Modifier.width(16.dp))
Text(text, fontSize = 16.sp)
}
}
}

@Composable
fun ProductoCard(
producto: Producto,
purificadoraId: Int,
navController: NavController
) {
Card(
modifier = Modifier.fillMaxWidth(),
elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
) {
Column(
modifier = Modifier.padding(16.dp)
) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Icon(
imageVector = Icons.Default.WaterDrop,
contentDescription = null,
modifier = Modifier.size(48.dp),
tint = MaterialTheme.colorScheme.primary
)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = producto.descripcion,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    if (producto.stock < 10) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Solo quedan ${producto.stock} disponibles",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "$${"%.2f".format(producto.precio)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    navController.navigate("pedido/$purificadoraId")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = producto.stock > 0
            ) {
                if (producto.stock > 0) {
                    Text("Hacer Pedido")
                } else {
                    Text("Agotado")
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.ConfirmacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmacionScreen(
navController: NavController,
pedidoId: Int = 0,
viewModel: ConfirmacionViewModel = viewModel() // ✅ Usar ViewModel
) {
// ✅ Observar estados del ViewModel
val isLoading by viewModel.isLoading.collectAsState()
val pedido by viewModel.pedido.collectAsState()
val direccion by viewModel.direccion.collectAsState()
val detalles by viewModel.detalles.collectAsState()

    val cantidadTotal = detalles.sumOf { it.cantidad }

    // ✅ Cargar pedido al iniciar
    LaunchedEffect(pedidoId) {
        if (pedidoId > 0) {
            viewModel.cargarPedido(pedidoId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pedido Confirmado") })
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Confirmado",
                    modifier = Modifier.size(100.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "¡Pedido Confirmado!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tu pedido ha sido registrado exitosamente",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        InfoRow("Pedido #", pedido?.id?.toString() ?: "N/A")

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.WaterDrop,
                                    null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cantidad", fontWeight = FontWeight.Bold)
                            }
                            Text("$cantidadTotal garrafón${if (cantidadTotal != 1) "es" else ""}")
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Dirección", fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = direccion?.calleNumero ?: "N/A",
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    text = "Col. ${direccion?.colonia ?: "N/A"}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        InfoRow("Estado", pedido?.estado ?: "N/A")

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "TOTAL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "$${"%.2f".format(pedido?.total ?: 0.0)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Text(
                                text = "⏱️ Tiempo estimado: ${pedido?.tiempoEspera ?: 30} minutos",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        navController.navigate("historial") {
                            val purificadoraId = MockData.purificadoraSeleccionada ?: 1
                            popUpTo("catalogo/$purificadoraId")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Ver mis pedidos", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        val purificadoraId = MockData.purificadoraSeleccionada ?: 1
                        navController.navigate("catalogo/$purificadoraId") {
                            popUpTo("catalogo/$purificadoraId") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Volver al catálogo", fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Text(text = label, fontWeight = FontWeight.Bold)
Text(text = value)
}
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.presentation.viewmodels.CancelacionResult
import myProyects.purificapp.presentation.viewmodels.DetallePedidoViewModel
import myProyects.purificapp.presentation.viewmodels.DetallePedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePedidoScreen(
navController: NavController,
pedidoId: Int,
viewModel: DetallePedidoViewModel = viewModel(),
authRepository: AuthRepository = AuthRepository()
) {
// Observar estados del ViewModel
val uiState by viewModel.uiState.collectAsState()
val pedido by viewModel.pedido.collectAsState()
val direccion by viewModel.direccion.collectAsState()
val detalles by viewModel.detalles.collectAsState()
val historial by viewModel.historial.collectAsState()

    // Estados para cancelación
    val cancelando by viewModel.cancelando.collectAsState()
    val resultadoCancelacion by viewModel.resultadoCancelacion.collectAsState()

    // Estados para el diálogo de cancelación
    var showCancelarDialog by remember { mutableStateOf(false) }
    var motivoCancelacion by remember { mutableStateOf("") }

    // Snackbar para mostrar mensajes
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Observar resultado de cancelación
    LaunchedEffect(resultadoCancelacion) {
        resultadoCancelacion?.let { resultado ->
            when (resultado) {
                is CancelacionResult.Success -> {
                    showCancelarDialog = false
                    snackbarHostState.showSnackbar(
                        message = resultado.mensaje,
                        duration = SnackbarDuration.Short
                    )
                    viewModel.resetResultadoCancelacion()
                }
                is CancelacionResult.Error -> {
                    snackbarHostState.showSnackbar(
                        message = resultado.mensaje,
                        duration = SnackbarDuration.Long
                    )
                    viewModel.resetResultadoCancelacion()
                }
            }
        }
    }

    // Obtener usuario actual
    val usuario = authRepository.getCurrentUser()

    // Cargar datos al iniciar
    LaunchedEffect(pedidoId) {
        viewModel.cargarPedido(pedidoId)
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Pedido") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is DetallePedidoUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DetallePedidoUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as DetallePedidoUiState.Error).message,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar(pedidoId) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is DetallePedidoUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Estado del pedido
                    pedido?.let { p ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when (p.estado) {
                                    "Pendiente" -> MaterialTheme.colorScheme.tertiaryContainer
                                    "En proceso" -> MaterialTheme.colorScheme.primaryContainer
                                    "Entregado" -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Pedido #${p.id}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        p.fechaPedido,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (p.estado) {
                                                "Pendiente" -> Icons.Default.Schedule
                                                "En proceso" -> Icons.Default.LocalShipping
                                                "Entregado" -> Icons.Default.CheckCircle
                                                else -> Icons.Default.Info
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            p.estado,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Información del cliente (usuario actual)
                    usuario?.let { u ->
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Person,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Información del Cliente",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                InfoRow1("Nombre", u.nombre)
                                Spacer(modifier = Modifier.height(8.dp))
                                InfoRow1("Teléfono", u.telefono)
                                Spacer(modifier = Modifier.height(8.dp))
                                InfoRow1("Email", u.email)
                            }
                        }
                    }

                    // Dirección de entrega
                    direccion?.let { dir ->
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Dirección de Entrega",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    dir.calleNumero,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text("Col. ${dir.colonia}")
                                Text("${dir.ciudad}, CP ${dir.codigoPostal}")

                                if (dir.referencia.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Referencias:",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        dir.referencia,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }

                                pedido?.let { p ->
                                    if (p.referenciasAdicionales.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Referencias adicionales:",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            p.referenciasAdicionales,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Productos del pedido
                    if (detalles.isNotEmpty()) {
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.WaterDrop,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Productos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                detalles.forEach { detalle ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                viewModel.obtenerNombreProducto(detalle.productoId),
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                "Cantidad: ${detalle.cantidad} x $${detalle.precioUnitario}",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                        Text(
                                            "$${"%.2f".format(detalle.subTotal)}",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (detalle != detalles.last()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(thickness = 2.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                pedido?.let { p ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "TOTAL",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "$${"%.2f".format(p.total)}",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Historial de cambios (si hay)
                    if (historial.isNotEmpty()) {
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.History,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Historial de Estados",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                historial.forEach { cambio ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = when (cambio.estadoNuevo) {
                                                "Pendiente" -> Icons.Default.Schedule
                                                "En proceso" -> Icons.Default.LocalShipping
                                                "Entregado" -> Icons.Default.CheckCircle
                                                "Cancelado" -> Icons.Default.Cancel
                                                else -> Icons.Default.Circle
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                cambio.estadoNuevo,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (cambio.observaciones.isNotEmpty()) {
                                                Text(
                                                    cambio.observaciones,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.7f
                                                    )
                                                )
                                            }
                                            Text(
                                                cambio.fechaCambio,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                    if (cambio != historial.last()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }

                    // ============================================
                    // BOTÓN DE CANCELAR PEDIDO
                    // ============================================
                    pedido?.let { p ->
                        // Solo mostrar si el pedido está en estado cancelable
                        if (p.estado in listOf("Pendiente", "En proceso")) {
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = { showCancelarDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.Cancel, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Cancelar Pedido")
                            }
                        }
                    }

                    // Tiempo estimado (solo si no está entregado)
                    pedido?.let { p ->
                        if (p.estado != "Entregado") {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Schedule, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Tiempo estimado: ${p.tiempoEspera} minutos",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ============================================
        // DIÁLOGO DE CANCELACIÓN
        // ============================================
        if (showCancelarDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!cancelando) {
                        showCancelarDialog = false
                    }
                },
                title = { Text("¿Cancelar pedido #${pedido?.id}?") },
                text = {
                    Column {
                        Text(
                            "Esta acción no se puede deshacer. El stock de los productos se restaurará automáticamente.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = motivoCancelacion,
                            onValueChange = { motivoCancelacion = it },
                            label = { Text("Motivo de cancelación") },
                            placeholder = { Text("Ej: Cambié de opinión, Error en el pedido, etc.") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !cancelando,
                            singleLine = false,
                            maxLines = 3,
                            minLines = 2
                        )

                        if (motivoCancelacion.isEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "El motivo es opcional pero recomendado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            pedido?.let { p ->
                                viewModel.cancelarPedido(
                                    pedidoId = p.id,
                                    motivo = motivoCancelacion.ifEmpty { "Sin motivo especificado" }
                                )
                            }
                        },
                        enabled = !cancelando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        if (cancelando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onError,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (cancelando) "Cancelando..." else "Confirmar Cancelación")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showCancelarDialog = false },
                        enabled = !cancelando
                    ) {
                        Text("Volver")
                    }
                }
            )
        }
    }
}

@Composable
fun InfoRow1(label: String, value: String) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Text(text = label, fontWeight = FontWeight.Bold)
Text(text = value)
}
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.DireccionViewModel
import myProyects.purificapp.presentation.viewmodels.DireccionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarDireccionScreen(
navController: NavController,
direccionId: Int,
viewModel: DireccionViewModel = viewModel()
) {
val uiState by viewModel.uiState.collectAsState()
val direccionActual by viewModel.direccionActual.collectAsState()

    var calleNumero by remember { mutableStateOf("") }
    var colonia by remember { mutableStateOf("") }
    var ciudad by remember { mutableStateOf("") }
    var codigoPostal by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var esPrincipal by remember { mutableStateOf(false) }

    // Cargar dirección al iniciar
    LaunchedEffect(direccionId) {
        viewModel.cargarDireccion(direccionId)
    }

    // Llenar campos cuando se cargue la dirección
    LaunchedEffect(direccionActual) {
        direccionActual?.let { dir ->
            calleNumero = dir.calleNumero
            colonia = dir.colonia
            ciudad = dir.ciudad
            codigoPostal = dir.codigoPostal
            referencia = dir.referencia
            esPrincipal = dir.esPrincipal
        }
    }

    // Navegar de regreso cuando se guarde
    LaunchedEffect(uiState) {
        if (uiState is DireccionUiState.Saved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Dirección") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        if (direccionActual == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                if (uiState is DireccionUiState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Dirección no encontrada", fontSize = 18.sp)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Edit,
                    null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = calleNumero,
                    onValueChange = {
                        calleNumero = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Calle y número") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Home, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && calleNumero.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = colonia,
                    onValueChange = {
                        colonia = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Colonia") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationCity, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && colonia.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = ciudad,
                    onValueChange = {
                        ciudad = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Ciudad") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && ciudad.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = codigoPostal,
                    onValueChange = {
                        if (it.length <= 5 && it.all { char -> char.isDigit() }) {
                            codigoPostal = it
                            viewModel.resetUiState()
                        }
                    },
                    label = { Text("Código Postal") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Pin, null) },
                    enabled = uiState !is DireccionUiState.Loading,
                    isError = uiState is DireccionUiState.Error && codigoPostal.length != 5
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = referencia,
                    onValueChange = {
                        referencia = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Referencias (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    leadingIcon = { Icon(Icons.Default.Description, null) },
                    enabled = uiState !is DireccionUiState.Loading
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = esPrincipal,
                            onCheckedChange = { esPrincipal = it },
                            enabled = uiState !is DireccionUiState.Loading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Establecer como dirección principal",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Esta será tu dirección predeterminada",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                if (uiState is DireccionUiState.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                (uiState as DireccionUiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        direccionActual?.let { dir ->
                            viewModel.actualizarDireccion(
                                direccion = dir,
                                calleNumero = calleNumero,
                                colonia = colonia,
                                ciudad = ciudad,
                                codigoPostal = codigoPostal,
                                referencia = referencia,
                                esPrincipal = esPrincipal
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState !is DireccionUiState.Loading
                ) {
                    if (uiState is DireccionUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Save, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Cambios", fontSize = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Cancelar", fontSize = 18.sp)
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.EditarProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarProductoScreen(
navController: NavController,
productoId: Int,
viewModel: EditarProductoViewModel = viewModel()
) {
val uiState by viewModel.uiState.collectAsState()
val producto by viewModel.producto.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }

    // Cargar producto
    LaunchedEffect(productoId) {
        viewModel.cargarProducto(productoId)
    }

    // Llenar campos
    LaunchedEffect(producto) {
        producto?.let {
            nombre = it.nombre
            descripcion = it.descripcion
            precio = it.precio.toString()
            stock = it.stock.toString()
        }
    }

    // Navegar de regreso
    LaunchedEffect(uiState) {
        if (uiState is ProductoUiState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        if (producto == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Edit,
                    null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Nombre del producto") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.WaterDrop, null) },
                    enabled = uiState !is ProductoUiState.Loading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        viewModel.resetUiState()
                    },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    leadingIcon = { Icon(Icons.Default.Description, null) },
                    enabled = uiState !is ProductoUiState.Loading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = precio,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                            precio = it
                            viewModel.resetUiState()
                        }
                    },
                    label = { Text("Precio") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    enabled = uiState !is ProductoUiState.Loading,
                    prefix = { Text("$") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = stock,
                    onValueChange = {
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            stock = it
                            viewModel.resetUiState()
                        }
                    },
                    label = { Text("Stock") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Inventory2, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = uiState !is ProductoUiState.Loading,
                    suffix = { Text("unidades") },
                    supportingText = {
                        Text("Stock actual: ${producto?.stock} unidades")
                    }
                )

                if (uiState is ProductoUiState.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                (uiState as ProductoUiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        producto?.let {
                            viewModel.actualizarProducto(
                                producto = it,
                                nombre = nombre,
                                descripcion = descripcion,
                                precio = precio,
                                stock = stock
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState !is ProductoUiState.Loading
                ) {
                    if (uiState is ProductoUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Save, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Cambios", fontSize = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Cancelar", fontSize = 18.sp)
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository
import myProyects.purificapp.presentation.viewmodels.EditarRepartidorViewModel
import myProyects.purificapp.presentation.viewmodels.EditarRepartidorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarRepartidorScreen(
navController: NavController,
repartidorId: Int,
usuarioId: Int,
viewModel: EditarRepartidorViewModel = viewModel()
) {
var nombre by remember { mutableStateOf("") }
var telefono by remember { mutableStateOf("") }
var zonaAsignada by remember { mutableStateOf("") }
var cargando by remember { mutableStateOf(true) }
var errorCarga by remember { mutableStateOf<String?>(null) }
var email by remember { mutableStateOf("") }
var password by remember { mutableStateOf("") }
var passwordVisible by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    val zonasDisponibles = listOf("Centro", "Norte", "Sur", "Este", "Oeste")
    var expanded by remember { mutableStateOf(false) }

    // Cargar datos del repartidor
    LaunchedEffect(repartidorId, usuarioId) {
        try {
            val usuario = UsuarioRepository().obtenerUsuario(usuarioId)
            val repartidor = RepartidorRepository().obtenerRepartidor(repartidorId)
            
            if (usuario != null && repartidor != null) {
                nombre = usuario.nombre
                telefono = usuario.telefono
                zonaAsignada = repartidor.zonaAsignada
                email = usuario.email
                cargando = false

            } else {
                errorCarga = "No se pudo cargar la información"
                cargando = false
            }
        } catch (e: Exception) {
            errorCarga = "Error: ${e.message}"
            cargando = false
        }
    }

    // Navegar de regreso cuando se actualice exitosamente
    LaunchedEffect(uiState) {
        if (uiState is EditarRepartidorUiState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Repartidor") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        if (cargando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (errorCarga != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Error,
                        null,
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(errorCarga!!, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Volver")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Edit,
                    null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Datos del Repartidor",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Actualiza la información del repartidor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Campo Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo Teléfono
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { if (it.length <= 10) telefono = it },
                    label = { Text("Teléfono (10 dígitos)") },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text("${telefono.length}/10")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
                // Campo Password (Opcional)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Nueva contraseña (opcional)") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Ocultar" else "Mostrar"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text("Deja vacío si no quieres cambiarla (mínimo 6 caracteres)")
                    }
                )


                Spacer(modifier = Modifier.height(16.dp))

                // Dropdown Zona
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = zonaAsignada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Zona asignada") },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        zonasDisponibles.forEach { zona ->
                            DropdownMenuItem(
                                text = { Text(zona) },
                                onClick = {
                                    zonaAsignada = zona
                                    expanded = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.LocationOn, contentDescription = null)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Mostrar error si existe
                if (uiState is EditarRepartidorUiState.Error) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                (uiState as EditarRepartidorUiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Botón Guardar
                Button(
                    onClick = {
                        viewModel.actualizarRepartidor(
                            repartidorId = repartidorId,
                            nombre = nombre,
                            telefono = telefono,
                            zonaAsignada = zonaAsignada,
                            email = email,
                            password = password
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState !is EditarRepartidorUiState.Loading
                ) {
                    if (uiState is EditarRepartidorUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Cambios", fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Botón Cancelar
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancelar")
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.EstadisticasViewModel
import myProyects.purificapp.presentation.viewmodels.EstadisticasUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
navController: NavController,
viewModel: EstadisticasViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()
val estadisticas by viewModel.estadisticas.collectAsState()
val rendimientoRepartidores by viewModel.rendimientoRepartidores.collectAsState()

    // Cargar estadísticas al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarEstadisticas(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estadísticas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        usuario?.let { viewModel.recargar(it.id) }
                    }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is EstadisticasUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EstadisticasUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as EstadisticasUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            usuario?.let { viewModel.recargar(it.id) }
                        }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is EstadisticasUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Título
                    item {
                        Text(
                            "Resumen General",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Tarjetas de métricas principales
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ventas totales
                            MetricCard(
                                icon = Icons.Default.AttachMoney,
                                label = "Ventas Totales",
                                value = "$${"%.2f".format(estadisticas?.ventasTotales ?: 0.0)}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.primaryContainer
                            )

                            // Pedidos entregados
                            MetricCard(
                                icon = Icons.Default.CheckCircle,
                                label = "Pedidos Entregados",
                                value = "${estadisticas?.pedidosEntregados ?: 0}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Clientes únicos
                            MetricCard(
                                icon = Icons.Default.People,
                                label = "Clientes Únicos",
                                value = "${estadisticas?.clientesUnicos ?: 0}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
                            )

                            // Promedio por pedido
                            MetricCard(
                                icon = Icons.Default.TrendingUp,
                                label = "Promedio/Pedido",
                                value = "$${"%.2f".format(viewModel.promedioVentasPorPedido())}",
                                modifier = Modifier.weight(1f),
                                backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    // Estado de pedidos
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Assignment,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Estado de Pedidos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.Schedule,
                                    label = "Pendientes",
                                    value = estadisticas?.pedidosPendientes ?: 0,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.LocalShipping,
                                    label = "En Proceso",
                                    value = estadisticas?.pedidosEnProceso ?: 0,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                EstadoPedidoRow(
                                    icon = Icons.Default.Cancel,
                                    label = "Cancelados",
                                    value = estadisticas?.pedidosCancelados ?: 0,
                                    color = MaterialTheme.colorScheme.error
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                // Tasa de conversión
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Tasa de Éxito:",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${"%.1f".format(viewModel.calcularTasaConversion())}%",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Productos más vendidos
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Productos Más Vendidos",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (estadisticas?.productosMasVendidos?.isEmpty() == true) {
                                    Text(
                                        "No hay datos de productos vendidos",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                                    )
                                } else {
                                    estadisticas?.productosMasVendidos?.forEach { producto ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.WaterDrop,
                                                    null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(producto.nombre)
                                            }
                                            Text(
                                                "${producto.cantidadVendida} unidades",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Rendimiento de repartidores
                    item {
                        Text(
                            "Rendimiento de Repartidores",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (rendimientoRepartidores.isEmpty()) {
                        item {
                            Card {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No hay repartidores registrados")
                                }
                            }
                        }
                    } else {
                        items(rendimientoRepartidores) { repartidor ->
                            RepartidorEstadisticaCard(repartidor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
icon: androidx.compose.ui.graphics.vector.ImageVector,
label: String,
value: String,
modifier: Modifier = Modifier,
backgroundColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant
) {
Card(
modifier = modifier,
colors = CardDefaults.cardColors(
containerColor = backgroundColor
)
) {
Column(
modifier = Modifier.padding(16.dp),
horizontalAlignment = Alignment.CenterHorizontally
) {
Icon(
icon,
null,
modifier = Modifier.size(32.dp),
tint = MaterialTheme.colorScheme.primary
)
Spacer(modifier = Modifier.height(8.dp))
Text(
value,
fontSize = 24.sp,
fontWeight = FontWeight.Bold
)
Text(
label,
fontSize = 12.sp,
color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
}
}
}

@Composable
fun EstadoPedidoRow(
icon: androidx.compose.ui.graphics.vector.ImageVector,
label: String,
value: Int,
color: androidx.compose.ui.graphics.Color
) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Row(verticalAlignment = Alignment.CenterVertically) {
Icon(
icon,
null,
modifier = Modifier.size(20.dp),
tint = color
)
Spacer(modifier = Modifier.width(8.dp))
Text(label)
}
Text(
"$value",
fontWeight = FontWeight.Bold,
color = color
)
}
}

@Composable
fun RepartidorEstadisticaCard(
repartidor: myProyects.purificapp.data.models.RepartidorRendimiento
) {
Card(
modifier = Modifier.fillMaxWidth(),
elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
) {
Row(
modifier = Modifier.padding(16.dp),
verticalAlignment = Alignment.CenterVertically
) {
Icon(
Icons.Default.DirectionsCar,
null,
modifier = Modifier.size(40.dp),
tint = if (repartidor.disponible)
MaterialTheme.colorScheme.primary
else
MaterialTheme.colorScheme.error
)
Spacer(modifier = Modifier.width(16.dp))
Column(modifier = Modifier.weight(1f)) {
Text(
repartidor.nombre,
fontWeight = FontWeight.Bold,
fontSize = 16.sp
)
Text(
"Zona: ${repartidor.zonaAsignada}",
fontSize = 12.sp,
color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
}
Column(horizontalAlignment = Alignment.End) {
Text(
"${repartidor.pedidosCompletados}",
fontSize = 24.sp,
fontWeight = FontWeight.Bold,
color = MaterialTheme.colorScheme.primary
)
Text(
"completados",
fontSize = 12.sp
)
Text(
"${repartidor.pedidosActivos} activos",
fontSize = 11.sp,
color = if (repartidor.pedidosActivos > 0)
MaterialTheme.colorScheme.tertiary
else
MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
)
}
}
}
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.presentation.viewmodels.GestionProductosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionProductosScreen(
navController: NavController,
viewModel: GestionProductosViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val productos by viewModel.productos.collectAsState()
val isLoading by viewModel.isLoading.collectAsState()
var showDeleteDialog by remember { mutableStateOf<Producto?>(null) }

    // Cargar productos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarProductos(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Productos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("agregar_producto") }
            ) {
                Icon(Icons.Default.Add, "Agregar producto")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (productos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Inventory,
                        null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No hay productos registrados", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { navController.navigate("agregar_producto") }) {
                        Icon(Icons.Default.Add, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agregar primer producto")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Total de productos",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${productos.size}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "Activos",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${productos.count { it.activo }}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                items(productos) { producto ->
                    ProductoGestionCard(
                        producto = producto,
                        onEdit = {
                            navController.navigate("editar_producto/${producto.id}")
                        },
                        onDelete = {
                            showDeleteDialog = producto
                        },
                        onToggleEstado = {
                            usuario?.let {
                                viewModel.cambiarEstado(producto.id, !producto.activo, it.id)
                            }
                        }
                    )
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    showDeleteDialog?.let { producto ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Eliminar Producto") },
            text = {
                Text("¿Estás seguro de eliminar '${producto.nombre}'? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        usuario?.let {
                            viewModel.eliminarProducto(producto.id, it.id)
                        }
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ProductoGestionCard(
producto: Producto,
onEdit: () -> Unit,
onDelete: () -> Unit,
onToggleEstado: () -> Unit
) {
Card(
modifier = Modifier.fillMaxWidth(),
elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
colors = if (!producto.activo) {
CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
)
} else CardDefaults.cardColors()
) {
Column(modifier = Modifier.padding(16.dp)) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Column(modifier = Modifier.weight(1f)) {
Text(
text = producto.nombre,
fontWeight = FontWeight.Bold,
fontSize = 18.sp
)
Text(
text = producto.descripcion,
fontSize = 14.sp,
color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
}

                Surface(
                    color = if (producto.activo)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (producto.activo) "Activo" else "Inactivo",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (producto.activo)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                Text(
                    text = "$${"%.2f".format(producto.precio)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Stock: ${producto.stock} unidades",
                    fontSize = 12.sp,
                    color = if (producto.stock < 10)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleEstado,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (producto.activo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (producto.activo) "Ocultar" else "Mostrar")
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar")
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.GestionRepartidoresViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionRepartidoresScreen(
navController: NavController,
viewModel: GestionRepartidoresViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val repartidores by viewModel.repartidores.collectAsState()
val isLoading by viewModel.isLoading.collectAsState()
var mostrarDialogoEliminar by remember { mutableStateOf(false) }
var repartidorAEliminar by remember { mutableStateOf<Repartidor?>(null) }
val usuariosMap by viewModel.usuariosMap.collectAsState()

    // Función para obtener usuario
    val obtenerUsuario: (Int) -> Usuario? = { usuarioId ->
        usuariosMap[usuarioId]
    }

    // Cargar repartidores
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarRepartidores(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Repartidores") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("agregar_repartidor") }
            ) {
                Icon(Icons.Default.Add, "Agregar repartidor")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (repartidores.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.DirectionsCar,
                        null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No hay repartidores registrados", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { navController.navigate("agregar_repartidor") }) {
                        Icon(Icons.Default.Add, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agregar repartidor")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Total de repartidores",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${repartidores.size}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "Disponibles",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    "${repartidores.count { it.disponible }}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                items(repartidores) { repartidor ->
                    RepartidorCard(
                        repartidor = repartidor,
                        obtenerUsuario = obtenerUsuario,
                        onEditar = { rep ->
                            navController.navigate(
                                "editar_repartidor/${rep.id}/${rep.usuarioId}"
                            )
                        },
                        onEliminar = { rep ->
                            repartidorAEliminar = rep
                            mostrarDialogoEliminar = true
                        }
                    )
                }
            }

            // Diálogo de confirmación
            if (mostrarDialogoEliminar && repartidorAEliminar != null) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoEliminar = false },
                    title = { Text("Eliminar Repartidor") },
                    text = {
                        Text("¿Estás seguro de eliminar a ${obtenerUsuario(repartidorAEliminar!!.usuarioId)?.nombre}?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.eliminarRepartidor(repartidorAEliminar!!.id)
                                mostrarDialogoEliminar = false
                                repartidorAEliminar = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            mostrarDialogoEliminar = false
                            repartidorAEliminar = null
                        }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RepartidorCard(
repartidor: Repartidor,
obtenerUsuario: (Int) -> Usuario?,
onEditar: (Repartidor) -> Unit,    // NUEVO
onEliminar: (Repartidor) -> Unit    // NUEVO
) {
// USAR FUNCIÓN EN LUGAR DE MockData
val usuario = obtenerUsuario(repartidor.usuarioId)

    // Esto es opcional - puedes comentarlo si no lo necesitas mostrar
    // Para obtener pedidos activos del repartidor, necesitarías cargarlos en el ViewModel
    // val pedidosActivos = viewModel.obtenerPedidosActivos(repartidor.usuarioId)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DirectionsCar,
                        null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            usuario?.nombre ?: "Repartidor ${repartidor.id}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            usuario?.telefono ?: "N/A",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Surface(
                    color = if (repartidor.disponible)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (repartidor.disponible) "Disponible" else "Ocupado",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (repartidor.disponible)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Zona asignada",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        repartidor.zonaAsignada,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Entregas completadas",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "${repartidor.pedidosCompletados}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Botones de acción
            Row {
                IconButton(onClick = { onEditar(repartidor) }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onEliminar(repartidor) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // OPCIONAL: Mostrar pedidos activos
            // Si quieres mostrar esto, necesitas agregarlo al ViewModel
            /*
            if (pedidosActivos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalShipping,
                            null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "${pedidosActivos.size} pedido${if (pedidosActivos.size != 1) "s" else ""} en proceso",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            */
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.presentation.viewmodels.HistorialViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
navController: NavController,
viewModel: HistorialViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val pedidos by viewModel.pedidos.collectAsState()
val isLoading by viewModel.isLoading.collectAsState(initial = false)
val error by viewModel.error.collectAsState(initial = null)

    // Cargar pedidos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            println("🔍 Cargando historial para usuario: ${it.id}")
            viewModel.cargarPedidos(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Pedidos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            error ?: "Error desconocido",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { usuario?.let { viewModel.recargar(it.id) } }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            pedidos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay pedidos aún",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Tus pedidos aparecerán aquí",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                val purificadoraId = MockData.purificadoraSeleccionada
                                if (purificadoraId != null) {
                                    navController.navigate("catalogo/$purificadoraId")
                                } else {
                                    navController.navigate("seleccionar_purificadora")
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hacer primer pedido")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Total de pedidos",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                    Text(
                                        text = "${pedidos.size}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Total gastado",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                    Text(
                                        text = "$${"%.2f".format(pedidos.sumOf { it.total })}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    items(pedidos) { pedido ->
                        HistorialCard(
                            pedido = pedido,
                            onClick = {
                                navController.navigate("detalle_pedido/${pedido.id}")
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val purificadoraId = MockData.purificadoraSeleccionada
                                if (purificadoraId != null) {
                                    navController.navigate("catalogo/$purificadoraId") {
                                        popUpTo("catalogo/$purificadoraId") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("seleccionar_purificadora")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hacer nuevo pedido", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialCard(
pedido: Pedido,
onClick: () -> Unit
) {
// El resto del código de HistorialCard se mantiene igual...

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pedido #${pedido.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val fecha = pedido.fechaPedido
                    Text(
                        text = fecha,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                val estado = pedido.estado

                Surface(
                    color = when (estado) {
                        "Pendiente" -> MaterialTheme.colorScheme.tertiaryContainer
                        "En proceso" -> MaterialTheme.colorScheme.primaryContainer
                        "Entregado" -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (estado) {
                                "Pendiente" -> Icons.Default.Schedule
                                "En proceso" -> Icons.Default.LocalShipping
                                "Entregado" -> Icons.Default.CheckCircle
                                else -> Icons.Default.Info
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = when (estado) {
                                "Pendiente" -> MaterialTheme.colorScheme.onTertiaryContainer
                                "En proceso" -> MaterialTheme.colorScheme.onPrimaryContainer
                                "Entregado" -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = estado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${"%.2f".format(pedido.total)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.AuthViewModel
import myProyects.purificapp.presentation.viewmodels.AuthUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
navController: NavController,
viewModel: AuthViewModel = viewModel() // Inyección de ViewModel
) {
var email by remember { mutableStateOf("") }
var password by remember { mutableStateOf("") }

    // Observar el estado del ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Manejar navegación cuando hay éxito
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            val usuario = (uiState as AuthUiState.Success).usuario

            when (usuario.tipoUsuario) {
                "cliente" -> {
                    navController.navigate("seleccionar_purificadora") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
                "proveedor" -> {
                    navController.navigate("proveedor") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
                "repartidor" -> {
                    navController.navigate("repartidor") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            }

            // Resetear estado después de navegar
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Iniciar Sesión") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Credenciales de prueba
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Usuarios de prueba:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cliente:", style = MaterialTheme.typography.labelMedium)
                    Text("juan@cliente.com / 123456", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Proveedor (Agua Cristal):", style = MaterialTheme.typography.labelMedium)
                    Text("maria@proveedor.com / 123456", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Proveedor (Agua Pura):", style = MaterialTheme.typography.labelMedium)
                    Text("ana@proveedor.com / 123456", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Repartidor:", style = MaterialTheme.typography.labelMedium)
                    Text("carlos@repartidor.com / 123456", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.resetUiState() // Limpiar error al escribir
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = uiState !is AuthUiState.Loading,
                isError = uiState is AuthUiState.Error
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.resetUiState()
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                enabled = uiState !is AuthUiState.Loading,
                isError = uiState is AuthUiState.Error
            )

            // ✨ Mostrar mensaje de error
            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (uiState as AuthUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // ✨ Llamar al ViewModel en lugar de MockData
                    viewModel.login(email, password)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is AuthUiState.Loading
            ) {
                if (uiState is AuthUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Entrar", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { navController.navigate("register") }) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.presentation.viewmodels.DireccionViewModel
import myProyects.purificapp.presentation.viewmodels.DireccionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisDireccionesScreen(
navController: NavController,
viewModel: DireccionViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()
val direcciones by viewModel.direcciones.collectAsState()
var showDeleteDialog by remember { mutableStateOf<Direccion?>(null) }

    // Cargar direcciones al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDirecciones(it.id)
        }
    }

    // Manejar eliminación exitosa
    LaunchedEffect(uiState) {
        if (uiState is DireccionUiState.Deleted) {
            delay(500)
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Direcciones") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("agregar_direccion") }
            ) {
                Icon(Icons.Default.Add, "Agregar dirección")
            }
        }
    ) { padding ->
        when {
            uiState is DireccionUiState.Loading && direcciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            direcciones.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.LocationOff,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No tienes direcciones guardadas", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { navController.navigate("agregar_direccion") }) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agregar dirección")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(direcciones) { direccion ->
                        DireccionCard(
                            direccion = direccion,
                            onEdit = {
                                navController.navigate("editar_direccion/${direccion.id}")
                            },
                            onDelete = {
                                showDeleteDialog = direccion
                            },
                            onSetPrincipal = {
                                usuario?.let {
                                    viewModel.marcarComoPrincipal(direccion.id, it.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    showDeleteDialog?.let { direccion ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Eliminar Dirección") },
            text = {
                Text("¿Estás seguro de eliminar esta dirección?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarDireccion(direccion)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun DireccionCard(
direccion: Direccion,
onEdit: () -> Unit,
onDelete: () -> Unit,
onSetPrincipal: () -> Unit
) {
Card(
modifier = Modifier.fillMaxWidth(),
elevation = CardDefaults.cardElevation(defaultElevation = if (direccion.esPrincipal) 6.dp else 2.dp),
colors = if (direccion.esPrincipal) {
CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.primaryContainer
)
} else CardDefaults.cardColors()
) {
Column(modifier = Modifier.padding(16.dp)) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Row(verticalAlignment = Alignment.CenterVertically) {
Icon(
if (direccion.esPrincipal) Icons.Default.Star else Icons.Default.LocationOn,
null,
tint = if (direccion.esPrincipal)
MaterialTheme.colorScheme.primary
else
MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
modifier = Modifier.size(24.dp)
)
Spacer(modifier = Modifier.width(8.dp))
Text(
if (direccion.esPrincipal) "Principal" else "Secundaria",
fontWeight = FontWeight.Bold,
fontSize = 14.sp,
color = if (direccion.esPrincipal)
MaterialTheme.colorScheme.primary
else
MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
}
}

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                direccion.calleNumero,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "Col. ${direccion.colonia}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                "${direccion.ciudad}, CP ${direccion.codigoPostal}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            if (direccion.referencia.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Ref: ${direccion.referencia}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    fontStyle = FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!direccion.esPrincipal) {
                    OutlinedButton(
                        onClick = onSetPrincipal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Star, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Principal", fontSize = 12.sp)
                    }
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar", fontSize = 12.sp)
                }
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.presentation.viewmodels.PedidoViewModel
import myProyects.purificapp.presentation.viewmodels.PedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(
navController: NavController,
purificadoraId: Int,
viewModel: PedidoViewModel = viewModel()
) {
val usuario = MockData.usuarioActual  // Mantener (sesión local)
val purificadora by viewModel.purificadora.collectAsState()

    val uiState by viewModel.uiState.collectAsState()
    val direcciones by viewModel.direcciones.collectAsState()
    val direccionSeleccionada by viewModel.direccionSeleccionada.collectAsState()
    val producto by viewModel.producto.collectAsState()

    var cantidad by remember { mutableStateOf("1") }
    var referencias by remember { mutableStateOf("") }
    var showDireccionDialog by remember { mutableStateOf(false) }
    var showNuevaDireccionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(purificadoraId, usuario) {
        usuario?.let {
            viewModel.cargarDirecciones(it.id)
            // Cargar el primer producto disponible de la purificadora
            viewModel.cargarPrimerProducto(purificadoraId)
        }
    }

    // Navegar cuando se crea el pedido exitosamente
    LaunchedEffect(uiState) {
        if (uiState is PedidoUiState.Success) {
            val pedidoId = (uiState as PedidoUiState.Success).pedidoId
            navController.navigate("confirmacion/$pedidoId") {
                popUpTo("catalogo/$purificadoraId")
            }
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Nuevo Pedido")
                        purificadora?.let {
                            Text(
                                it.nombre,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Producto seleccionado
            producto?.let { prod ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.WaterDrop,
                            null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                prod.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Precio: $${"%.2f".format(prod.precio)}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Stock disponible: ${prod.stock}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Selección de dirección
            Text(
                "Dirección de entrega",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (direcciones.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.LocationOff,
                            null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No tienes direcciones guardadas",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Agrega una dirección para continuar",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showNuevaDireccionDialog = true }
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar dirección")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDireccionDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                direccionSeleccionada?.calleNumero ?: "Seleccionar dirección",
                                fontWeight = FontWeight.Bold
                            )
                            direccionSeleccionada?.let {
                                Text(
                                    "Col. ${it.colonia}, ${it.ciudad}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cantidad
            OutlinedTextField(
                value = cantidad,
                onValueChange = {
                    if (it.isEmpty() || (it.all { char -> char.isDigit() } && it.toIntOrNull() != null)) {
                        cantidad = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.ShoppingCart, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    if (producto != null && cantidadInt > producto!!.stock) {
                        Text(
                            "Stock disponible: ${producto!!.stock}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Referencias adicionales
            OutlinedTextField(
                value = referencias,
                onValueChange = { referencias = it },
                label = { Text("Referencias adicionales (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Color de casa, entre qué calles, etc.") },
                leadingIcon = {
                    Icon(Icons.Default.Description, null)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Resumen del pedido
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Resumen del pedido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    val total = viewModel.calcularTotal(cantidadInt)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cantidad:")
                        Text(
                            "$cantidadInt unidad${if (cantidadInt != 1) "es" else ""}",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Precio unitario:")
                        Text(
                            "$${"%.2f".format(producto?.precio ?: 0.0)}",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "TOTAL:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            "$${"%.2f".format(total)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Mensaje de error
            if (uiState is PedidoUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            (uiState as PedidoUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón confirmar pedido
            Button(
                onClick = {
                    val cantidadInt = cantidad.toIntOrNull() ?: 0
                    usuario?.let { user ->
                        producto?.let { prod ->
                            viewModel.crearPedido(
                                clienteId = user.id,
                                purificadoraId = purificadoraId,
                                productoId = prod.id,
                                cantidad = cantidadInt,
                                referenciasAdicionales = referencias
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is PedidoUiState.Loading && direcciones.isNotEmpty()
            ) {
                if (uiState is PedidoUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Pedido", fontSize = 18.sp)
                }
            }
        }
    }

    // Diálogo para seleccionar dirección
    if (showDireccionDialog) {
        AlertDialog(
            onDismissRequest = { showDireccionDialog = false },
            title = { Text("Seleccionar dirección") },
            text = {
                Column {
                    direcciones.forEach { direccion ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.seleccionarDireccion(direccion)
                                    showDireccionDialog = false
                                },
                            colors = if (direccion.id == direccionSeleccionada?.id) {
                                CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            } else {
                                CardDefaults.cardColors()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (direccion.esPrincipal) Icons.Default.Star else Icons.Default.LocationOn,
                                    null,
                                    tint = if (direccion.esPrincipal)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        direccion.calleNumero,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "Col. ${direccion.colonia}, ${direccion.ciudad}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDireccionDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Diálogo para agregar nueva dirección
    if (showNuevaDireccionDialog) {
        var nuevaCalle by remember { mutableStateOf("") }
        var nuevaColonia by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNuevaDireccionDialog = false },
            title = { Text("Agregar dirección rápida") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nuevaCalle,
                        onValueChange = { nuevaCalle = it },
                        label = { Text("Calle y número") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nuevaColonia,
                        onValueChange = { nuevaColonia = it },
                        label = { Text("Colonia") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nuevaCalle.isNotEmpty() && nuevaColonia.isNotEmpty()) {
                            usuario?.let {
                                viewModel.agregarDireccionRapida(
                                    it.id,
                                    nuevaCalle,
                                    nuevaColonia
                                )
                            }
                            showNuevaDireccionDialog = false
                        }
                    },
                    enabled = nuevaCalle.isNotEmpty() && nuevaColonia.isNotEmpty()
                ) {
                    Text("Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNuevaDireccionDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.PerfilViewModel
import myProyects.purificapp.presentation.viewmodels.PerfilUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
navController: NavController,
viewModel: PerfilViewModel = viewModel()
) {
val usuario by viewModel.usuario.collectAsState()
val uiState by viewModel.uiState.collectAsState()

    var isEditing by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordActual by remember { mutableStateOf("") }
    var passwordNuevo by remember { mutableStateOf("") }
    var passwordConfirmar by remember { mutableStateOf("") }

    // Actualizar campos cuando cambie el usuario
    LaunchedEffect(usuario) {
        usuario?.let {
            nombre = it.nombre
            telefono = it.telefono
        }
    }

    // Manejar éxito en actualización
    LaunchedEffect(uiState) {
        when (uiState) {
            is PerfilUiState.UpdateSuccess -> {
                isEditing = false
                viewModel.resetUiState()
            }
            is PerfilUiState.PasswordChanged -> {
                showPasswordDialog = false
                passwordActual = ""
                passwordNuevo = ""
                passwordConfirmar = ""
                viewModel.resetUiState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, "Editar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (usuario == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Error,
                        null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No hay sesión activa", fontSize = 18.sp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (usuario!!.tipoUsuario) {
                                "cliente" -> Icons.Default.Person
                                "proveedor" -> Icons.Default.Store
                                "repartidor" -> Icons.Default.DirectionsCar
                                else -> Icons.Default.Person
                            },
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    usuario!!.nombre,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    usuario!!.tipoUsuario.replaceFirstChar { it.uppercase() },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Información del usuario
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Información Personal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isEditing) {
                            OutlinedTextField(
                                value = nombre,
                                onValueChange = {
                                    nombre = it
                                    viewModel.resetUiState()
                                },
                                label = { Text("Nombre") },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                enabled = uiState !is PerfilUiState.Loading,
                                isError = uiState is PerfilUiState.Error && nombre.isEmpty()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = telefono,
                                onValueChange = {
                                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                        telefono = it
                                        viewModel.resetUiState()
                                    }
                                },
                                label = { Text("Teléfono") },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                enabled = uiState !is PerfilUiState.Loading,
                                isError = uiState is PerfilUiState.Error && telefono.length != 10
                            )
                        } else {
                            InfoRow("Nombre", usuario!!.nombre)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Email", usuario!!.email)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Teléfono", usuario!!.telefono)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Tipo de cuenta", usuario!!.tipoUsuario.replaceFirstChar { it.uppercase() })
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Fecha de registro", usuario!!.fechaRegistro)
                        }
                    }
                }

                // Mensajes de éxito
                if (uiState is PerfilUiState.UpdateSuccess) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                (uiState as PerfilUiState.UpdateSuccess).message,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Mensajes de error
                if (uiState is PerfilUiState.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                (uiState as PerfilUiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isEditing) {
                    Button(
                        onClick = {
                            viewModel.actualizarPerfil(nombre, telefono)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = uiState !is PerfilUiState.Loading
                    ) {
                        if (uiState is PerfilUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.Save, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Cambios", fontSize = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            nombre = usuario!!.nombre
                            telefono = usuario!!.telefono
                            viewModel.resetUiState()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("Cancelar", fontSize = 18.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showPasswordDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Lock, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cambiar Contraseña", fontSize = 18.sp)
                    }
                }
            }
        }
    }

    // Diálogo para cambiar contraseña
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                passwordActual = ""
                passwordNuevo = ""
                passwordConfirmar = ""
                viewModel.resetUiState()
            },
            icon = {
                Icon(Icons.Default.Lock, null, modifier = Modifier.size(48.dp))
            },
            title = { Text("Cambiar Contraseña") },
            text = {
                Column {
                    OutlinedTextField(
                        value = passwordActual,
                        onValueChange = {
                            passwordActual = it
                            viewModel.resetUiState()
                        },
                        label = { Text("Contraseña actual") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordNuevo,
                        onValueChange = {
                            passwordNuevo = it
                            viewModel.resetUiState()
                        },
                        label = { Text("Nueva contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordConfirmar,
                        onValueChange = {
                            passwordConfirmar = it
                            viewModel.resetUiState()
                        },
                        label = { Text("Confirmar contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState is PerfilUiState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            (uiState as PerfilUiState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cambiarPassword(
                            passwordActual,
                            passwordNuevo,
                            passwordConfirmar
                        )
                    },
                    enabled = uiState !is PerfilUiState.Loading
                ) {
                    if (uiState is PerfilUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Cambiar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordDialog = false
                        passwordActual = ""
                        passwordNuevo = ""
                        passwordConfirmar = ""
                        viewModel.resetUiState()
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.ProveedorViewModel
import myProyects.purificapp.presentation.viewmodels.ProveedorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedorScreen(
navController: NavController,
viewModel: ProveedorViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()
val purificadora by viewModel.purificadora.collectAsState()
val pedidosPendientes by viewModel.pedidosPendientes.collectAsState()
val repartidoresDisponibles by viewModel.repartidoresDisponibles.collectAsState()

    // Cargar datos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDatos(it.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel del Proveedor") },
                actions = {
                    IconButton(onClick = { navController.navigate("gestion_productos") }) {
                        Icon(Icons.Default.Inventory, "Productos")
                    }

                    IconButton(onClick = { navController.navigate("estadisticas") }) {
                        Icon(Icons.Default.BarChart, "Estadísticas")
                    }

                    IconButton(onClick = { navController.navigate("gestion_repartidores") }) {
                        Icon(Icons.Default.DirectionsCar, "Repartidores")
                    }
                    IconButton(onClick = { navController.navigate("perfil") }) {
                        Icon(Icons.Default.Person, "Perfil")
                    }
                    IconButton(onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Salir")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is ProveedorUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ProveedorUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as ProveedorUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is ProveedorUiState.Success -> {
                if (pedidosPendientes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No hay pedidos pendientes",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Los nuevos pedidos aparecerán aquí",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tarjeta de estadísticas
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "Pedidos pendientes",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "${pedidosPendientes.size} pedido${if (pedidosPendientes.size != 1) "s" else ""} esperando asignación",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                            )
                                        }
                                        Icon(
                                            Icons.Default.Assignment,
                                            null,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "Repartidores disponibles:",
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            "${repartidoresDisponibles.size}",
                                            fontWeight = FontWeight.Bold,
                                            color = if (repartidoresDisponibles.isEmpty())
                                                MaterialTheme.colorScheme.error
                                            else
                                                MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        items(pedidosPendientes) { pedido ->
                            PedidoProveedorCard(
                                pedido = pedido,
                                onAsignar = { repartidorId ->
                                    viewModel.asignarRepartidor(pedido.id, repartidorId)
                                },
                                onVerDetalle = {
                                    navController.navigate("detalle_pedido/${pedido.id}")
                                },
                                repartidoresDisponibles = repartidoresDisponibles,
                                obtenerUsuario = { id -> viewModel.obtenerUsuario(id) },
                                obtenerDireccion = { id -> viewModel.obtenerDireccion(id) },
                                obtenerDetalles = { id -> viewModel.obtenerDetalles(id) },
                                contarPedidosActivos = { repartidorId -> viewModel.contarPedidosActivosRepartidor(repartidorId) } // ✅ AGREGAR
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PedidoProveedorCard(
pedido: Pedido,
onAsignar: (Int) -> Unit,
onVerDetalle: () -> Unit,
repartidoresDisponibles: List<Repartidor>,
obtenerUsuario: (Int) -> Usuario?,
obtenerDireccion: (Int) -> Direccion?,
obtenerDetalles: (Int) -> List<DetallePedido>,
contarPedidosActivos: (Int) -> Int
) {

    val cliente = obtenerUsuario(pedido.clienteId)
    val direccion = obtenerDireccion(pedido.direccionId)
    val detalles = obtenerDetalles(pedido.id)
    val cantidadTotal = detalles.sumOf { it.cantidad }

    var showAsignarDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pedido #${pedido.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Chip(text = pedido.estado)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Cliente: ${cliente?.nombre ?: "Cargando..."}",
                fontSize = 14.sp
            )

            Text(
                "$cantidadTotal garrafón${if (cantidadTotal != 1) "es" else ""} - $${"%.2f".format(pedido.total)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            direccion?.let {
                Text(
                    text = "Entrega: ${it.colonia}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Text(
                text = pedido.fechaPedido,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAsignarDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Asignar")
                }
                OutlinedButton(
                    onClick = onVerDetalle,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Detalles")
                }
            }
        }
    }

    // Diálogo para asignar repartidor
    if (showAsignarDialog) {
        AlertDialog(
            onDismissRequest = { showAsignarDialog = false },
            icon = {
                Icon(
                    Icons.Default.LocalShipping,
                    null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Asignar Repartidor") },
            text = {
                Column {
                    Text(
                        "Pedido #${pedido.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (repartidoresDisponibles.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "No hay repartidores disponibles",
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    } else {
                        Text(
                            "Selecciona un repartidor:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        repartidoresDisponibles.forEach { repartidor ->
                            val usuario = obtenerUsuario(repartidor.usuarioId)

                            val pedidosActivos = contarPedidosActivos(repartidor.usuarioId)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    onAsignar(repartidor.usuarioId)
                                    showAsignarDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.DirectionsCar,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            usuario?.nombre ?: "Repartidor ${repartidor.id}",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Zona: ${repartidor.zonaAsignada}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                        Text(
                                            "${repartidor.pedidosCompletados} entregas completadas",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        Icons.Default.ArrowForward,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAsignarDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun Chip(text: String) {
Surface(
color = when (text) {
"Pendiente" -> MaterialTheme.colorScheme.tertiaryContainer
"En proceso" -> MaterialTheme.colorScheme.primaryContainer
"Entregado" -> MaterialTheme.colorScheme.secondaryContainer
else -> MaterialTheme.colorScheme.surfaceVariant
},
shape = MaterialTheme.shapes.small
) {
Text(
text = text,
modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
fontSize = 12.sp,
color = when (text) {
"Pendiente" -> MaterialTheme.colorScheme.onTertiaryContainer
"En proceso" -> MaterialTheme.colorScheme.onPrimaryContainer
"Entregado" -> MaterialTheme.colorScheme.onSecondaryContainer
else -> MaterialTheme.colorScheme.onSurfaceVariant
}
)
}
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.presentation.viewmodels.AuthViewModel
import myProyects.purificapp.presentation.viewmodels.AuthUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
navController: NavController,
viewModel: AuthViewModel = viewModel() // ✅ Usar ViewModel
) {
var nombre by remember { mutableStateOf("") }
var email by remember { mutableStateOf("") }
var telefono by remember { mutableStateOf("") }
var password by remember { mutableStateOf("") }
var confirmPassword by remember { mutableStateOf("") }

    // ✅ Observar el estado del ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // ✅ Manejar navegación cuando hay éxito
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            val usuario = (uiState as AuthUiState.Success).usuario

            when (usuario.tipoUsuario) {
                "cliente" -> {
                    navController.navigate("seleccionar_purificadora") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
                "proveedor" -> {
                    navController.navigate("proveedor") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
                "repartidor" -> {
                    navController.navigate("repartidor") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            }

            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Icono de cliente
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Registro de Cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Crea tu cuenta para ordenar agua",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Información sobre registro de repartidores
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "¿Eres repartidor o tienes una purificadora? Contacta al administrador",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    viewModel.resetUiState()
                },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is AuthUiState.Loading,
                leadingIcon = { Icon(Icons.Default.Person, null) },
                isError = uiState is AuthUiState.Error && nombre.isEmpty()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.resetUiState()
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is AuthUiState.Loading,
                leadingIcon = { Icon(Icons.Default.Email, null) },
                isError = uiState is AuthUiState.Error && email.isEmpty()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        telefono = it
                        viewModel.resetUiState()
                    }
                },
                label = { Text("Teléfono") },
                placeholder = { Text("10 dígitos") },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is AuthUiState.Loading,
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                isError = uiState is AuthUiState.Error && telefono.length != 10
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.resetUiState()
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = uiState !is AuthUiState.Loading,
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                supportingText = { Text("Mínimo 6 caracteres") },
                isError = uiState is AuthUiState.Error && password.length < 6
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    viewModel.resetUiState()
                },
                label = { Text("Confirmar contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = uiState !is AuthUiState.Loading,
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                isError = uiState is AuthUiState.Error && password != confirmPassword
            )

            // ✅ Mostrar mensaje de error
            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (uiState as AuthUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // ✅ Usar ViewModel en lugar de MockData
                    viewModel.register(nombre, email, telefono, password, confirmPassword)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState !is AuthUiState.Loading
            ) {
                if (uiState is AuthUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrarse", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { navController.navigate("login") }) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.presentation.viewmodels.RepartidorViewModel
import myProyects.purificapp.presentation.viewmodels.RepartidorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepartidorScreen(
navController: NavController,
viewModel: RepartidorViewModel = viewModel()
) {
val usuario = MockData.usuarioActual
val uiState by viewModel.uiState.collectAsState()
val pedidosAsignados by viewModel.pedidosAsignados.collectAsState()
val repartidor by viewModel.repartidor.collectAsState()

    // Cargar datos al iniciar
    LaunchedEffect(usuario) {
        usuario?.let {
            viewModel.cargarDatos(it.id)
        }
    }

    // Manejar entrega exitosa
    LaunchedEffect(uiState) {
        if (uiState is RepartidorUiState.PedidoEntregado) {
            delay(1000)
            viewModel.resetUiState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Entregas") },
                actions = {
                    IconButton(onClick = {
                        AuthRepository().logout()
                        navController.navigate("welcome") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Salir")
                    }
                }
            )
        }
    ) { padding ->
        when (uiState) {
            is RepartidorUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is RepartidorUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            (uiState as RepartidorUiState.Error).message,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.recargar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is RepartidorUiState.Success,
            is RepartidorUiState.PedidoEntregado -> {

                if (pedidosAsignados.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.LocalShipping,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No tienes entregas pendientes",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Las nuevas entregas aparecerán aquí",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tarjeta de estadísticas
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Cola de entregas",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "${pedidosAsignados.size} pedido${if (pedidosAsignados.size != 1) "s" else ""} pendiente${if (pedidosAsignados.size != 1) "s" else ""}",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Completadas: ${repartidor?.pedidosCompletados ?: 0}",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        // Lista de pedidos
                        items(pedidosAsignados) { pedido ->
                            PedidoEntregaCard(
                                pedido = pedido,
                                onMarcarEntregado = {
                                    viewModel.marcarComoEntregado(
                                        pedido.id,
                                        "Entregado por ${usuario?.nombre}"
                                    )
                                },
                                onVerDetalle = {
                                    navController.navigate("detalle_pedido/${pedido.id}")
                                },
                                obtenerUsuario = { id -> viewModel.obtenerUsuario(id) },
                                obtenerDireccion = { id -> viewModel.obtenerDireccion(id) },
                                obtenerDetalles = { id -> viewModel.obtenerDetalles(id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PedidoEntregaCard(
pedido: Pedido,
onMarcarEntregado: () -> Unit,
onVerDetalle: () -> Unit,
obtenerUsuario: (Int) -> Usuario?,
obtenerDireccion: (Int) -> Direccion?,
obtenerDetalles: (Int) -> List<DetallePedido>
) {

    val cliente = obtenerUsuario(pedido.clienteId)
    val direccion = obtenerDireccion(pedido.direccionId)
    val detalles = obtenerDetalles(pedido.id)
    val cantidadTotal = detalles.sumOf { it.cantidad }

    var showConfirmDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedido #${pedido.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = pedido.estado,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Cliente
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        cliente?.nombre ?: "Cliente desconocido",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        cliente?.telefono ?: "",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dirección
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        direccion?.calleNumero ?: "Dirección no disponible",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Col. ${direccion?.colonia ?: "N/A"}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    if (!direccion?.referencia.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Ref: ${direccion?.referencia}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontStyle = FontStyle.Italic
                        )
                    }
                    if (pedido.referenciasAdicionales.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            pedido.referenciasAdicionales,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Productos
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "$cantidadTotal garrafón${if (cantidadTotal != 1) "es" else ""}",
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "$${"%.2f".format(pedido.total)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onVerDetalle,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Detalles")
                }
                Button(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Entregar")
                }
            }
        }
    }

    // Diálogo de confirmación
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Confirmar entrega") },
            text = {
                Text("¿Confirmas que el pedido #${pedido.id} ha sido entregado exitosamente al cliente?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarcarEntregado()
                        showConfirmDialog = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Storefront
import androidx.lifecycle.viewmodel.compose.viewModel
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.presentation.viewmodels.SeleccionarPurificadoraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeleccionarPurificadoraScreen(
navController: NavController,
viewModel: SeleccionarPurificadoraViewModel = viewModel()
) {
// Observar estados del ViewModel
val isLoading by viewModel.isLoading.collectAsState()
val purificadoras by viewModel.purificadoras.collectAsState()
val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Selecciona tu Purificadora") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Store,
                        null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "¿De dónde quieres ordenar?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Selecciona la purificadora de tu preferencia",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Manejar estados
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Error,
                                null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                error ?: "Error desconocido",
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.cargarPurificadoras() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                purificadoras.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Storefront,
                                null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No hay purificadoras disponibles", fontSize = 18.sp)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(purificadoras) { purificadora ->
                            PurificadoraCard(
                                purificadora = purificadora,
                                onClick = {
                                    // ✅ Usar ViewModel en lugar de MockData
                                    viewModel.seleccionarPurificadora(purificadora.id)

                                    // Navegar al catálogo
                                    navController.navigate("catalogo/${purificadora.id}") {
                                        popUpTo("seleccionar_purificadora") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurificadoraCard(
purificadora: Purificadora,
onClick: () -> Unit
) {
Card(
modifier = Modifier
.fillMaxWidth()
.clickable { onClick() },
elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
) {
Column(modifier = Modifier.padding(16.dp)) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Row(
verticalAlignment = Alignment.CenterVertically,
modifier = Modifier.weight(1f)
) {
Surface(
shape = MaterialTheme.shapes.medium,
color = MaterialTheme.colorScheme.primaryContainer,
modifier = Modifier.size(60.dp)
) {
Box(contentAlignment = Alignment.Center) {
Icon(
Icons.Default.Store,
null,
modifier = Modifier.size(30.dp),
tint = MaterialTheme.colorScheme.primary
)
}
}
Spacer(modifier = Modifier.width(16.dp))
Column(modifier = Modifier.weight(1f)) {
Text(
purificadora.nombre,
fontWeight = FontWeight.Bold,
fontSize = 18.sp
)
Text(
purificadora.descripcion,
fontSize = 14.sp,
color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
maxLines = 2
)
}
}

                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Información adicional
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Calificación
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${purificadora.calificacion}",
                        fontWeight = FontWeight.Medium
                    )
                }

                // Pedidos
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ShoppingBag,
                        null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${purificadora.totalPedidos} pedidos",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Horario
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Schedule,
                    null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    purificadora.horarioAtencion,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Zona de cobertura
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Cobertura: ${purificadora.zonaCobertura}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

package myProyects.purificapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

/**
* WelcomeScreen - Pantalla de bienvenida
* navController: Controlador para navegar entre pantallas
*
* Esta pantalla muestra:
* - Logo de la aplicación
* - Nombre de la app
* - Botones para iniciar sesión o registrarse
    */

// Usuario: Todos

// Preview
@Preview(showBackground = true)
@Composable
fun WelcomeScreePreview() {
val navController = rememberNavController()
WelcomeScreen(navController)
}

@Composable
fun WelcomeScreen(navController: NavController) {
// Column organiza los elementos verticalmente (uno debajo del otro)
Column(
modifier = Modifier
.fillMaxSize() // Ocupa toda la pantalla
.padding(32.dp), // Espacio interno de 32dp en todos los lados
horizontalAlignment = Alignment.CenterHorizontally, // Centra horizontalmente
verticalArrangement = Arrangement.Center // Centra verticalmente
) {
// Icon - Icono de gota de agua como logo
Icon(
imageVector = Icons.Default.WaterDrop, // Icono predeterminado de Material
contentDescription = "Logo", // Descripción para accesibilidad
modifier = Modifier.size(120.dp), // Tamaño del icono
tint = MaterialTheme.colorScheme.primary // Color del tema
)

        // Spacer crea un espacio vertical de 24dp
        Spacer(modifier = Modifier.height(24.dp))

        // Text - Título de la aplicación
        Text(
            text = "PurificApp",
            fontSize = 36.sp, // sp = scale-independent pixels (para texto)
            fontWeight = FontWeight.Bold, // Texto en negrita
            color = MaterialTheme.colorScheme.primary // Color primario del tema
        )

        // Text - Subtítulo/eslogan
        Text(
            text = "Agua purificada a tu puerta",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) // 60% de opacidad
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Button - Botón principal para iniciar sesión
        Button(
            onClick = {
                // navController.navigate() cambia a otra pantalla
                navController.navigate("login")
            },
            modifier = Modifier
                .fillMaxWidth() // Ocupa todo el ancho disponible
                .height(56.dp) // Altura fija
        ) {
            Text("Iniciar Sesión", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OutlinedButton - Botón con solo borde (menos énfasis)
        OutlinedButton(
            onClick = { navController.navigate("register") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Registrarse", fontSize = 18.sp)
        }
    }
}

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.presentation.screens.ProductoUiState

class AgregarProductoViewModel(
private val productoRepository: ProductoRepository = ProductoRepository(),
private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductoUiState>(ProductoUiState.Idle)
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    fun agregarProducto(
        proveedorId: Int,
        nombre: String,
        descripcion: String,
        precio: String,
        stock: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el nombre del producto")
                    return@launch
                }
                descripcion.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa una descripción")
                    return@launch
                }
                precio.isEmpty() || precio.toDoubleOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa un precio válido")
                    return@launch
                }
                precio.toDouble() <= 0 -> {
                    _uiState.value = ProductoUiState.Error("El precio debe ser mayor a 0")
                    return@launch
                }
                stock.isEmpty() || stock.toIntOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el stock inicial")
                    return@launch
                }
                stock.toInt() < 0 -> {
                    _uiState.value = ProductoUiState.Error("El stock no puede ser negativo")
                    return@launch
                }
            }

            _uiState.value = ProductoUiState.Loading

            try {
                delay(300)

                val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

                if (purificadora == null) {
                    _uiState.value = ProductoUiState.Error("Error: No se encontró la purificadora")
                    return@launch
                }

                val nuevoProducto = Producto(
                    purificadoraId = purificadora.id,
                    nombre = nombre,
                    descripcion = descripcion,
                    precio = precio.toDouble(),
                    stock = stock.toInt(),
                    activo = true
                )

                productoRepository.crearProducto(nuevoProducto)
                _uiState.value = ProductoUiState.Success

            } catch (e: Exception) {
                _uiState.value = ProductoUiState.Error("Error al guardar: ${e.message}")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = ProductoUiState.Idle
    }
}

package myProyects.purificapp.presentation.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import java.text.SimpleDateFormat
import java.util.Date

class AgregarRepartidorViewModel(
private val authRepository: AuthRepository = AuthRepository(),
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

                // ✅ El backend (AuthService.register) ya creó el repartidor automáticamente
                // cuando detectó tipoUsuario = "repartidor"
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

// presentation/viewmodels/AuthViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Usuario

/**
* ViewModel para manejo de autenticación
* Maneja el estado de login/registro y comunica con el Repository
  */
  class AuthViewModel(
  private val authRepository: AuthRepository = AuthRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  // Usuario actual
  private val _currentUser = MutableStateFlow<Usuario?>(null)
  val currentUser: StateFlow<Usuario?> = _currentUser.asStateFlow()

  init {
  // Cargar usuario actual si existe
  _currentUser.value = authRepository.getCurrentUser()
  }

  /**
    * Intenta hacer login
      */
      fun login(email: String, password: String) {
      viewModelScope.launch {
      // Validar campos
      if (email.isEmpty() || password.isEmpty()) {
      _uiState.value = AuthUiState.Error("Por favor completa todos los campos")
      return@launch
      }

           _uiState.value = AuthUiState.Loading

           // Simular delay de red (remover cuando uses API real)
           kotlinx.coroutines.delay(500)

           val usuario = authRepository.login(email, password)

           if (usuario != null) {
               authRepository.setCurrentUser(usuario)
               _currentUser.value = usuario
               _uiState.value = AuthUiState.Success(usuario)
           } else {
               _uiState.value = AuthUiState.Error("Correo o contraseña incorrectos")
           }
      }
      }

  /**
    * Registra un nuevo usuario
      */
      fun register(
      nombre: String,
      email: String,
      telefono: String,
      password: String,
      confirmPassword: String
      ) {
      viewModelScope.launch {
      // Validaciones
      when {
      nombre.isEmpty() || email.isEmpty() || telefono.isEmpty() ||
      password.isEmpty() || confirmPassword.isEmpty() -> {
      _uiState.value = AuthUiState.Error("Por favor completa todos los campos")
      return@launch
      }
      telefono.length != 10 -> {
      _uiState.value = AuthUiState.Error("El teléfono debe tener 10 dígitos")
      return@launch
      }
      password.length < 6 -> {
      _uiState.value = AuthUiState.Error("La contraseña debe tener al menos 6 caracteres")
      return@launch
      }
      password != confirmPassword -> {
      _uiState.value = AuthUiState.Error("Las contraseñas no coinciden")
      return@launch
      }
      !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
      _uiState.value = AuthUiState.Error("Correo electrónico inválido")
      return@launch
      }
      }

           _uiState.value = AuthUiState.Loading

           // Simular delay de red
           kotlinx.coroutines.delay(500)

           val nuevoUsuario = Usuario(
               nombre = nombre,
               email = email,
               telefono = telefono,
               password = password,
               tipoUsuario = "cliente",
               fechaRegistro = java.text.SimpleDateFormat("yyyy-MM-dd")
                   .format(java.util.Date())
           )

           val registroExitoso = authRepository.register(nuevoUsuario)

           if (registroExitoso) {
               // Auto-login después de registro
               login(email, password)
           } else {
               _uiState.value = AuthUiState.Error("El correo ya está registrado")
           }
      }
      }

  /**
    * Cierra la sesión
      */
      fun logout() {
      authRepository.logout()
      _currentUser.value = null
      _uiState.value = AuthUiState.Idle
      }

  /**
    * Actualiza el usuario actual
      */
      fun updateUser(usuario: Usuario) {
      viewModelScope.launch {
      _uiState.value = AuthUiState.Loading

           val success = authRepository.updateUser(usuario)

           if (success) {
               _currentUser.value = usuario
               _uiState.value = AuthUiState.UpdateSuccess
           } else {
               _uiState.value = AuthUiState.Error("Error al actualizar perfil")
           }
      }
      }

  /**
    * Resetea el estado de UI
      */
      fun resetUiState() {
      _uiState.value = AuthUiState.Idle
      }
      }

/**
* Estados posibles de la UI de autenticación
  */
  sealed class AuthUiState {
  object Idle : AuthUiState()
  object Loading : AuthUiState()
  data class Success(val usuario: Usuario) : AuthUiState()
  object UpdateSuccess : AuthUiState()
  data class Error(val message: String) : AuthUiState()
  }

// presentation/viewmodels/CatalogoViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.models.Purificadora

/**
* ViewModel para la pantalla de catálogo de productos
  */
  class CatalogoViewModel(
  private val productoRepository: ProductoRepository = ProductoRepository(),
  private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<CatalogoUiState>(CatalogoUiState.Loading)
  val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

  // Purificadora actual
  private val _purificadora = MutableStateFlow<Purificadora?>(null)
  val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

  // Productos
  private val _productos = MutableStateFlow<List<Producto>>(emptyList())
  val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

  /**
    * Carga los productos de una purificadora
      */
      fun cargarProductos(purificadoraId: Int) {
      viewModelScope.launch {
      _uiState.value = CatalogoUiState.Loading

           try {
               // Guardar selección de purificadora
               purificadoraRepository.seleccionarPurificadora(purificadoraId)

               // Cargar purificadora
               val purif = purificadoraRepository.obtenerPurificadora(purificadoraId)
               _purificadora.value = purif

               if (purif == null) {
                   _uiState.value = CatalogoUiState.Error("Purificadora no encontrada")
                   return@launch
               }

               // Simular delay de carga (remover con API real)
               kotlinx.coroutines.delay(300)

               // Cargar productos
               val prods = productoRepository.obtenerProductosPorPurificadora(purificadoraId)
               _productos.value = prods

               _uiState.value = if (prods.isEmpty()) {
                   CatalogoUiState.Empty
               } else {
                   CatalogoUiState.Success
               }

           } catch (e: Exception) {
               _uiState.value = CatalogoUiState.Error("Error al cargar productos: ${e.message}")
           }
      }
      }

  /**
    * Recarga los productos
      */
      fun recargar() {
      _purificadora.value?.let { purif ->
      cargarProductos(purif.id)
      }
      }

  /**
    * Verifica si un producto tiene stock disponible
      */
      fun tieneStock(productoId: Int): Boolean {
      return _productos.value.find { it.id == productoId }?.stock ?: 0 > 0
      }

  /**
    * Obtiene un producto específico
      */
      fun obtenerProducto(productoId: Int): Producto? {
      return _productos.value.find { it.id == productoId }
      }
      }

/**
* Estados posibles de la UI de catálogo
  */
  sealed class CatalogoUiState {
  object Loading : CatalogoUiState()
  object Success : CatalogoUiState()
  object Empty : CatalogoUiState()
  data class Error(val message: String) : CatalogoUiState()
  }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.repository.PedidoRepository

/**
* ViewModel para la pantalla de confirmación de pedido
  */
  class ConfirmacionViewModel(
  private val pedidoRepository: PedidoRepository = PedidoRepository(),
  private val direccionRepository: DireccionRepository = DireccionRepository()
  ) : ViewModel() {

  // Estado de carga
  private val _isLoading = MutableStateFlow(true)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  // Pedido
  private val _pedido = MutableStateFlow<Pedido?>(null)
  val pedido: StateFlow<Pedido?> = _pedido.asStateFlow()

  // Dirección de entrega
  private val _direccion = MutableStateFlow<Direccion?>(null)
  val direccion: StateFlow<Direccion?> = _direccion.asStateFlow()

  // Detalles del pedido
  private val _detalles = MutableStateFlow<List<DetallePedido>>(emptyList())
  val detalles: StateFlow<List<DetallePedido>> = _detalles.asStateFlow()

  /**
    * Carga toda la información del pedido
      */
      fun cargarPedido(pedidoId: Int) {
      viewModelScope.launch {
      _isLoading.value = true

           try {
               // Cargar pedido
               val pedido = pedidoRepository.obtenerPedido(pedidoId)
               _pedido.value = pedido

               if (pedido != null) {
                   // Cargar dirección
                   val direccion = direccionRepository.obtenerDireccion(pedido.direccionId)
                   _direccion.value = direccion

                   // Cargar detalles
                   val detalles = pedidoRepository.obtenerDetallesPedido(pedidoId)
                   _detalles.value = detalles
               }

           } catch (e: Exception) {
               e.printStackTrace()
           } finally {
               _isLoading.value = false
           }
      }
      }

  /**
    * Calcula la cantidad total de productos
      */
      fun getCantidadTotal(): Int {
      return _detalles.value.sumOf { it.cantidad }
      }
      }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.*
import myProyects.purificapp.data.repository.*

/**
* ViewModel para DetallePedidoScreen
* Carga toda la información de un pedido desde la API
  */
  class DetallePedidoViewModel(
  private val pedidoRepository: PedidoRepository = PedidoRepository(),
  private val direccionRepository: DireccionRepository = DireccionRepository(),
  private val productoRepository: ProductoRepository = ProductoRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<DetallePedidoUiState>(DetallePedidoUiState.Loading)
  val uiState: StateFlow<DetallePedidoUiState> = _uiState.asStateFlow()

  // Pedido
  private val _pedido = MutableStateFlow<Pedido?>(null)
  val pedido: StateFlow<Pedido?> = _pedido.asStateFlow()

  // Dirección de entrega
  private val _direccion = MutableStateFlow<Direccion?>(null)
  val direccion: StateFlow<Direccion?> = _direccion.asStateFlow()

  // Detalles del pedido (productos)
  private val _detalles = MutableStateFlow<List<DetallePedido>>(emptyList())
  val detalles: StateFlow<List<DetallePedido>> = _detalles.asStateFlow()

  // Productos (para nombres)
  private val _productos = MutableStateFlow<Map<Int, Producto>>(emptyMap())
  val productos: StateFlow<Map<Int, Producto>> = _productos.asStateFlow()

  // Historial (si el backend lo soporta)
  private val _historial = MutableStateFlow<List<PedidoHistorial>>(emptyList())
  val historial: StateFlow<List<PedidoHistorial>> = _historial.asStateFlow()

  // Estado de cancelación
  private val _cancelando = MutableStateFlow(false)
  val cancelando: StateFlow<Boolean> = _cancelando.asStateFlow()

  private val _resultadoCancelacion = MutableStateFlow<CancelacionResult?>(null)
  val resultadoCancelacion: StateFlow<CancelacionResult?> = _resultadoCancelacion.asStateFlow()

  /**
    * Carga todos los datos del pedido
      */
      fun cargarPedido(pedidoId: Int) {
      viewModelScope.launch {
      _uiState.value = DetallePedidoUiState.Loading

           try {
               // 1. Cargar pedido
               val pedido = pedidoRepository.obtenerPedido(pedidoId)

               if (pedido == null) {
                   _uiState.value = DetallePedidoUiState.Error("Pedido no encontrado")
                   return@launch
               }

               _pedido.value = pedido

               // 2. Cargar dirección
               val direccion = direccionRepository.obtenerDireccion(pedido.direccionId)
               _direccion.value = direccion

               // 3. Cargar detalles del pedido
               val detalles = pedidoRepository.obtenerDetallesPedido(pedidoId)
               _detalles.value = detalles

               // 4. Cargar productos (para mostrar nombres)
               val productosMap = mutableMapOf<Int, Producto>()
               detalles.forEach { detalle ->
                   val producto = productoRepository.obtenerProducto(detalle.productoId)
                   if (producto != null) {
                       productosMap[producto.id] = producto
                   }
               }
               _productos.value = productosMap

               // 5. Cargar historial (si está disponible)
               val historial = pedidoRepository.obtenerHistorialPedido(pedidoId)
               _historial.value = historial

               _uiState.value = DetallePedidoUiState.Success

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = DetallePedidoUiState.Error("Error al cargar pedido: ${e.message}")
           }
      }
      }

  /**
    * Recarga los datos del pedido
      */
      fun recargar(pedidoId: Int) {
      cargarPedido(pedidoId)
      }

  /**
    * Obtiene el nombre de un producto por su ID
      */
      fun obtenerNombreProducto(productoId: Int): String {
      return _productos.value[productoId]?.nombre ?: "Producto $productoId"
      }

  /**
    * Cancela el pedido con un motivo
      */
      fun cancelarPedido(pedidoId: Int, motivo: String) {
      viewModelScope.launch {
      _cancelando.value = true
      _resultadoCancelacion.value = null

           try {
               val result = pedidoRepository.cancelarPedido(pedidoId, motivo)

               if (result.isSuccess) {
                   _resultadoCancelacion.value = CancelacionResult.Success(
                       result.getOrNull() ?: "Pedido cancelado exitosamente"
                   )
                   // Recargar datos del pedido
                   cargarPedido(pedidoId)
               } else {
                   _resultadoCancelacion.value = CancelacionResult.Error(
                       result.exceptionOrNull()?.message ?: "Error desconocido"
                   )
               }
           } catch (e: Exception) {
               e.printStackTrace()
               _resultadoCancelacion.value = CancelacionResult.Error(
                   e.message ?: "Error al cancelar pedido"
               )
           } finally {
               _cancelando.value = false
           }
      }
      }

  /**
    * Resetea el resultado de cancelación
      */
      fun resetResultadoCancelacion() {
      _resultadoCancelacion.value = null
      }
      }

/**
* Estados de UI para detalle de pedido
  */
  sealed class DetallePedidoUiState {
  object Loading : DetallePedidoUiState()
  object Success : DetallePedidoUiState()
  data class Error(val message: String) : DetallePedidoUiState()
  }

/**
* Resultado de la cancelación de un pedido
  */
  sealed class CancelacionResult {
  data class Success(val mensaje: String) : CancelacionResult()
  data class Error(val mensaje: String) : CancelacionResult()
  }

// presentation/viewmodels/DireccionViewModel.kt
package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.Direccion

/**
* ViewModel para gestión de direcciones
  */
  class DireccionViewModel(
  private val direccionRepository: DireccionRepository = DireccionRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<DireccionUiState>(DireccionUiState.Idle)
  val uiState: StateFlow<DireccionUiState> = _uiState.asStateFlow()

  // Lista de direcciones
  private val _direcciones = MutableStateFlow<List<Direccion>>(emptyList())
  val direcciones: StateFlow<List<Direccion>> = _direcciones.asStateFlow()

  // Dirección actual (para editar)
  private val _direccionActual = MutableStateFlow<Direccion?>(null)
  val direccionActual: StateFlow<Direccion?> = _direccionActual.asStateFlow()

  /**
    * Carga las direcciones de un usuario
      */
      fun cargarDirecciones(usuarioId: Int) {
      viewModelScope.launch {
      _uiState.value = DireccionUiState.Loading

           try {
               kotlinx.coroutines.delay(200)
               val dirs = direccionRepository.obtenerDireccionesUsuario(usuarioId)
               _direcciones.value = dirs
               _uiState.value = DireccionUiState.Success
           } catch (e: Exception) {
               _uiState.value = DireccionUiState.Error("Error al cargar direcciones")
           }
      }
      }

  /**
    * Carga una dirección específica para editar
      */
      fun cargarDireccion(direccionId: Int) {
      viewModelScope.launch {
      val direccion = direccionRepository.obtenerDireccion(direccionId)
      _direccionActual.value = direccion
      }
      }

  /**
    * Crea una nueva dirección
      */
      fun crearDireccion(
      usuarioId: Int,
      calleNumero: String,
      colonia: String,
      ciudad: String,
      codigoPostal: String,
      referencia: String,
      esPrincipal: Boolean
      ) {
      viewModelScope.launch {
      // Validaciones
      when {
      calleNumero.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la calle y número")
      return@launch
      }
      colonia.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la colonia")
      return@launch
      }
      ciudad.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la ciudad")
      return@launch
      }
      codigoPostal.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa el código postal")
      return@launch
      }
      codigoPostal.length != 5 -> {
      _uiState.value = DireccionUiState.Error("El código postal debe tener 5 dígitos")
      return@launch
      }
      }

           _uiState.value = DireccionUiState.Loading

           try {
               kotlinx.coroutines.delay(300)

               val nuevaDireccion = Direccion(
                   usuarioId = usuarioId,
                   calleNumero = calleNumero,
                   colonia = colonia,
                   ciudad = ciudad,
                   codigoPostal = codigoPostal,
                   referencia = referencia,
                   esPrincipal = esPrincipal
               )

               direccionRepository.crearDireccion(nuevaDireccion)

               // Recargar direcciones
               cargarDirecciones(usuarioId)

               _uiState.value = DireccionUiState.Saved

           } catch (e: Exception) {
               _uiState.value = DireccionUiState.Error("Error al guardar dirección")
           }
      }
      }

  /**
    * Actualiza una dirección existente
      */
      fun actualizarDireccion(
      direccion: Direccion,
      calleNumero: String,
      colonia: String,
      ciudad: String,
      codigoPostal: String,
      referencia: String,
      esPrincipal: Boolean
      ) {
      viewModelScope.launch {
      // Validaciones (mismas que crear)
      when {
      calleNumero.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la calle y número")
      return@launch
      }
      colonia.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la colonia")
      return@launch
      }
      ciudad.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa la ciudad")
      return@launch
      }
      codigoPostal.isEmpty() -> {
      _uiState.value = DireccionUiState.Error("Ingresa el código postal")
      return@launch
      }
      codigoPostal.length != 5 -> {
      _uiState.value = DireccionUiState.Error("El código postal debe tener 5 dígitos")
      return@launch
      }
      }

           _uiState.value = DireccionUiState.Loading

           try {
               kotlinx.coroutines.delay(300)

               val direccionActualizada = direccion.copy(
                   calleNumero = calleNumero,
                   colonia = colonia,
                   ciudad = ciudad,
                   codigoPostal = codigoPostal,
                   referencia = referencia,
                   esPrincipal = esPrincipal
               )

               direccionRepository.actualizarDireccion(direccionActualizada)

               // Si se marcó como principal, actualizar
               if (esPrincipal && !direccion.esPrincipal) {
                   direccionRepository.marcarComoPrincipal(direccion.id, direccion.usuarioId)
               }

               // Recargar
               cargarDirecciones(direccion.usuarioId)

               _uiState.value = DireccionUiState.Saved

           } catch (e: Exception) {
               _uiState.value = DireccionUiState.Error("Error al actualizar dirección")
           }
      }
      }

  /**
    * Elimina una dirección
      */
      fun eliminarDireccion(direccion: Direccion) {
      viewModelScope.launch {
      try {
      direccionRepository.eliminarDireccion(direccion.id)

               // Recargar
               cargarDirecciones(direccion.usuarioId)

               _uiState.value = DireccionUiState.Deleted

           } catch (e: Exception) {
               _uiState.value = DireccionUiState.Error("Error al eliminar dirección")
           }
      }
      }

  /**
    * Marca una dirección como principal
      */
      fun marcarComoPrincipal(direccionId: Int, usuarioId: Int) {
      viewModelScope.launch {
      try {
      direccionRepository.marcarComoPrincipal(direccionId, usuarioId)
      cargarDirecciones(usuarioId)
      } catch (e: Exception) {
      _uiState.value = DireccionUiState.Error("Error al actualizar")
      }
      }
      }

  /**
    * Resetea el estado
      */
      fun resetUiState() {
      _uiState.value = DireccionUiState.Idle
      }
      }

/**
* Estados de UI de direcciones
  */
  sealed class DireccionUiState {
  object Idle : DireccionUiState()
  object Loading : DireccionUiState()
  object Success : DireccionUiState()
  object Saved : DireccionUiState()
  object Deleted : DireccionUiState()
  data class Error(val message: String) : DireccionUiState()
  }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.presentation.screens.ProductoUiState

class EditarProductoViewModel(
private val productoRepository: ProductoRepository = ProductoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductoUiState>(ProductoUiState.Idle)
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    private val _producto = MutableStateFlow<Producto?>(null)
    val producto: StateFlow<Producto?> = _producto.asStateFlow()

    fun cargarProducto(productoId: Int) {
        viewModelScope.launch {
            _producto.value = productoRepository.obtenerProducto(productoId)
        }
    }

    fun actualizarProducto(
        producto: Producto,
        nombre: String,
        descripcion: String,
        precio: String,
        stock: String
    ) {
        viewModelScope.launch {
            // Validaciones
            when {
                nombre.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el nombre del producto")
                    return@launch
                }
                descripcion.isEmpty() -> {
                    _uiState.value = ProductoUiState.Error("Ingresa una descripción")
                    return@launch
                }
                precio.isEmpty() || precio.toDoubleOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa un precio válido")
                    return@launch
                }
                precio.toDouble() <= 0 -> {
                    _uiState.value = ProductoUiState.Error("El precio debe ser mayor a 0")
                    return@launch
                }
                stock.isEmpty() || stock.toIntOrNull() == null -> {
                    _uiState.value = ProductoUiState.Error("Ingresa el stock")
                    return@launch
                }
                stock.toInt() < 0 -> {
                    _uiState.value = ProductoUiState.Error("El stock no puede ser negativo")
                    return@launch
                }
            }

            _uiState.value = ProductoUiState.Loading

            try {
                delay(300)

                val productoActualizado = producto.copy(
                    nombre = nombre,
                    descripcion = descripcion,
                    precio = precio.toDouble(),
                    stock = stock.toInt()
                )

                productoRepository.actualizarProducto(productoActualizado)
                _uiState.value = ProductoUiState.Success

            } catch (e: Exception) {
                _uiState.value = ProductoUiState.Error("Error al actualizar: ${e.message}")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = ProductoUiState.Idle
    }
}

package myProyects.purificapp.presentation.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.RepartidorRepository

class EditarRepartidorViewModel(
private val repartidorRepository: RepartidorRepository = RepartidorRepository()
) : ViewModel() {
private val _uiState = MutableStateFlow<EditarRepartidorUiState>(EditarRepartidorUiState.Idle)
val uiState: StateFlow<EditarRepartidorUiState> = _uiState.asStateFlow()
fun actualizarRepartidor(
repartidorId: Int,
nombre: String,
telefono: String,
zonaAsignada: String,
email: String,
password: String
) {
viewModelScope.launch {
// Validaciones
when {
nombre.isEmpty() -> {
_uiState.value = EditarRepartidorUiState.Error("Ingresa el nombre completo")
return@launch
}
email.isEmpty() -> {
_uiState.value = EditarRepartidorUiState.Error("Ingresa el email")
return@launch
}
!Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
_uiState.value = EditarRepartidorUiState.Error("Email no válido")
return@launch
}
telefono.isEmpty() -> {
_uiState.value = EditarRepartidorUiState.Error("Ingresa el teléfono")
return@launch
}
telefono.length != 10 -> {
_uiState.value = EditarRepartidorUiState.Error("El teléfono debe tener 10 dígitos")
return@launch
}
zonaAsignada.isEmpty() -> {
_uiState.value = EditarRepartidorUiState.Error("Selecciona una zona")
return@launch
}
password.isNotEmpty() && password.length < 6 -> {
_uiState.value = EditarRepartidorUiState.Error("La contraseña debe tener al menos 6 caracteres")
return@launch
}
}
_uiState.value = EditarRepartidorUiState.Loading
try {
delay(300)

                val result = repartidorRepository.actualizarRepartidor(
                    repartidorId, nombre, telefono, zonaAsignada, email,
                    if (password.isEmpty()) null else password
                )

                result.onSuccess {
                    _uiState.value = EditarRepartidorUiState.Success
                }.onFailure { error ->
                    _uiState.value = EditarRepartidorUiState.Error(
                        error.message ?: "Error al actualizar"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = EditarRepartidorUiState.Error(e.message ?: "Error")
            }
        }
    }
    fun resetUiState() {
        _uiState.value = EditarRepartidorUiState.Idle
    }
}
sealed class EditarRepartidorUiState {
object Idle : EditarRepartidorUiState()
object Loading : EditarRepartidorUiState()
object Success : EditarRepartidorUiState()
data class Error(val message: String) : EditarRepartidorUiState()
}

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.EstadisticasProveedor
import myProyects.purificapp.data.models.RepartidorRendimiento
import myProyects.purificapp.data.repository.EstadisticasRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
* ViewModel para estadísticas del proveedor
  */
  class EstadisticasViewModel(
  private val estadisticasRepository: EstadisticasRepository = EstadisticasRepository(),
  private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<EstadisticasUiState>(EstadisticasUiState.Loading)
  val uiState: StateFlow<EstadisticasUiState> = _uiState.asStateFlow()

  // Estadísticas generales
  private val _estadisticas = MutableStateFlow<EstadisticasProveedor?>(null)
  val estadisticas: StateFlow<EstadisticasProveedor?> = _estadisticas.asStateFlow()

  // Rendimiento de repartidores
  private val _rendimientoRepartidores = MutableStateFlow<List<RepartidorRendimiento>>(emptyList())
  val rendimientoRepartidores: StateFlow<List<RepartidorRendimiento>> = _rendimientoRepartidores.asStateFlow()

  /**
    * Cargar todas las estadísticas
      */
      fun cargarEstadisticas(proveedorId: Int) {
      viewModelScope.launch {
      _uiState.value = EstadisticasUiState.Loading

           try {
               // Obtener purificadora del proveedor
               val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

               if (purificadora == null) {
                   _uiState.value = EstadisticasUiState.Error("No se encontró la purificadora")
                   return@launch
               }

               kotlinx.coroutines.delay(300)

               // Cargar estadísticas generales
               val stats = estadisticasRepository.obtenerEstadisticasPurificadora(purificadora.id)
               _estadisticas.value = stats

               // Cargar rendimiento de repartidores
               val rendimiento = estadisticasRepository.obtenerRendimientoRepartidores(purificadora.id)
               _rendimientoRepartidores.value = rendimiento

               if (stats != null) {
                   _uiState.value = EstadisticasUiState.Success
               } else {
                   _uiState.value = EstadisticasUiState.Error("No se pudieron cargar las estadísticas")
               }

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = EstadisticasUiState.Error("Error al cargar estadísticas: ${e.message}")
           }
      }
      }

  /**
    * Recargar estadísticas
      */
      fun recargar(proveedorId: Int) {
      cargarEstadisticas(proveedorId)
      }

  /**
    * Calcular tasa de conversión
      */
      fun calcularTasaConversion(): Double {
      val stats = _estadisticas.value ?: return 0.0
      val totalPedidos = stats.pedidosEntregados + stats.pedidosCancelados

      return if (totalPedidos > 0) {
      (stats.pedidosEntregados.toDouble() / totalPedidos) * 100
      } else {
      0.0
      }
      }

  /**
    * Obtener promedio de ventas por pedido
      */
      fun promedioVentasPorPedido(): Double {
      val stats = _estadisticas.value ?: return 0.0

      return if (stats.pedidosEntregados > 0) {
      stats.ventasTotales / stats.pedidosEntregados
      } else {
      0.0
      }
      }
      }

/**
* Estados de UI para estadísticas
  */
  sealed class EstadisticasUiState {
  object Loading : EstadisticasUiState()
  object Success : EstadisticasUiState()
  data class Error(val message: String) : EstadisticasUiState()
  }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository

class GestionProductosViewModel(
private val productoRepository: ProductoRepository = ProductoRepository(),
private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
) : ViewModel() {

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun cargarProductos(proveedorId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val purificadora = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)

            if (purificadora != null) {
                val prods = productoRepository.obtenerTodosLosProductosPorPurificadora(purificadora.id)
                _productos.value = prods
            }

            _isLoading.value = false
        }
    }

    fun eliminarProducto(productoId: Int, proveedorId: Int) {
        viewModelScope.launch {
            productoRepository.eliminarProducto(productoId)
            cargarProductos(proveedorId)
        }
    }

    fun cambiarEstado(productoId: Int, activo: Boolean, proveedorId: Int) {
        viewModelScope.launch {
            productoRepository.cambiarEstadoProducto(productoId, activo)
            cargarProductos(proveedorId)
        }
    }
}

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

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.local.MockData
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Usuario
import myProyects.purificapp.data.repository.PedidoRepository

class HistorialViewModel(
private val pedidoRepository: PedidoRepository = PedidoRepository()
) : ViewModel() {

    // Estado del usuario actual (obtenerlo de MockData por ahora)
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Lista de pedidos
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    // Estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensajes de error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Purificadora seleccionada (para navegación)
    val purificadoraSeleccionada: Int?
        get() = MockData.purificadoraSeleccionada

    init {
        // Cargar usuario actual desde MockData al inicializar
        _usuarioActual.value = MockData.usuarioActual
    }

    /**
     * Establece el usuario actual manualmente
     */
    fun setUsuarioActual(usuario: Usuario?) {
        _usuarioActual.value = usuario
    }

    /**
     * Carga los pedidos del cliente desde la API
     */
    fun cargarPedidos(clienteId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                println("🔍 Cargando pedidos para cliente: $clienteId")
                val pedidos = pedidoRepository.obtenerPedidosCliente(clienteId)
                println("Recibidos ${pedidos.size} pedidos")

                _pedidos.value = pedidos.sortedByDescending { it.fechaPedido }
            } catch (e: Exception) {
                println("Error cargando pedidos: ${e.message}")
                e.printStackTrace()
                _error.value = "Error al cargar pedidos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Recarga los pedidos
     */
    fun recargar(clienteId: Int) {
        cargarPedidos(clienteId)
    }
}

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.ProductoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository // ✅ AGREGAR
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.models.Purificadora // ✅ AGREGAR
import java.text.SimpleDateFormat
import java.util.Date

/**
* ViewModel para crear pedidos
  */
  class PedidoViewModel(
  private val pedidoRepository: PedidoRepository = PedidoRepository(),
  private val productoRepository: ProductoRepository = ProductoRepository(),
  private val direccionRepository: DireccionRepository = DireccionRepository(),
  private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository() // ✅ AGREGAR
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<PedidoUiState>(PedidoUiState.Idle)
  val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

  // Direcciones del usuario
  private val _direcciones = MutableStateFlow<List<Direccion>>(emptyList())
  val direcciones: StateFlow<List<Direccion>> = _direcciones.asStateFlow()

  // Dirección seleccionada
  private val _direccionSeleccionada = MutableStateFlow<Direccion?>(null)
  val direccionSeleccionada: StateFlow<Direccion?> = _direccionSeleccionada.asStateFlow()

  // Producto actual
  private val _producto = MutableStateFlow<Producto?>(null)
  val producto: StateFlow<Producto?> = _producto.asStateFlow()

  // ✅ NUEVO: Purificadora actual
  private val _purificadora = MutableStateFlow<Purificadora?>(null)
  val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

  /**
    * Carga las direcciones del usuario
      */
      fun cargarDirecciones(usuarioId: Int) {
      viewModelScope.launch {
      val dirs = direccionRepository.obtenerDireccionesUsuario(usuarioId)
      _direcciones.value = dirs

           // Seleccionar la principal por defecto
           _direccionSeleccionada.value = dirs.firstOrNull { it.esPrincipal }
               ?: dirs.firstOrNull()
      }
      }

  /**
    * Carga información del producto
      */
      fun cargarProducto(productoId: Int) {
      viewModelScope.launch {
      _producto.value = productoRepository.obtenerProducto(productoId)
      }
      }

  /**
    * ✅ NUEVO: Carga el primer producto activo de una purificadora
      */
      fun cargarPrimerProducto(purificadoraId: Int) {
      viewModelScope.launch {
      try {
      // Cargar purificadora
      _purificadora.value = purificadoraRepository.obtenerPurificadora(purificadoraId)

               // Cargar productos
               val productos = productoRepository.obtenerProductosPorPurificadora(purificadoraId)
               val primerProducto = productos.firstOrNull { it.activo && it.stock > 0 }

               if (primerProducto != null) {
                   _producto.value = primerProducto
               } else {
                   _uiState.value = PedidoUiState.Error("No hay productos disponibles en este momento")
               }
           } catch (e: Exception) {
               _uiState.value = PedidoUiState.Error("Error al cargar productos: ${e.message}")
           }
      }
      }

  /**
    * Selecciona una dirección de entrega
      */
      fun seleccionarDireccion(direccion: Direccion) {
      _direccionSeleccionada.value = direccion
      }

  /**
    * Crea un nuevo pedido
      */
      fun crearPedido(
      clienteId: Int,
      purificadoraId: Int,
      productoId: Int,
      cantidad: Int,
      referenciasAdicionales: String
      ) {
      viewModelScope.launch {
      // Validaciones
      val direccion = _direccionSeleccionada.value
      if (direccion == null) {
      _uiState.value = PedidoUiState.Error("Selecciona una dirección de entrega")
      return@launch
      }

           val producto = _producto.value
           if (producto == null) {
               _uiState.value = PedidoUiState.Error("Producto no encontrado")
               return@launch
           }

           if (cantidad <= 0) {
               _uiState.value = PedidoUiState.Error("La cantidad debe ser mayor a 0")
               return@launch
           }

           if (cantidad > producto.stock) {
               _uiState.value = PedidoUiState.Error("No hay suficiente stock disponible")
               return@launch
           }

           _uiState.value = PedidoUiState.Loading

           try {
               // Simular delay
               kotlinx.coroutines.delay(500)

               // Crear pedido
               val total = cantidad * producto.precio

               val nuevoPedido = Pedido(
                   clienteId = clienteId,
                   purificadoraId = purificadoraId,
                   direccionId = direccion.id,
                   total = total,
                   estado = "Pendiente",
                   fechaPedido = SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date()),
                   tiempoEspera = 30,
                   referenciasAdicionales = referenciasAdicionales
               )

               val detalle = DetallePedido(
                   pedidoId = 0,
                   productoId = producto.id,
                   cantidad = cantidad,
                   precioUnitario = producto.precio,
                   subTotal = total
               )

               val pedidoId = pedidoRepository.crearPedido(nuevoPedido, listOf(detalle))

               // Reducir stock
               productoRepository.reducirStock(producto.id, cantidad)

               _uiState.value = PedidoUiState.Success(pedidoId)

           } catch (e: Exception) {
               _uiState.value = PedidoUiState.Error("Error al crear pedido: ${e.message}")
           }
      }
      }

  /**
    * Agrega una nueva dirección rápida
      */
      fun agregarDireccionRapida(
      usuarioId: Int,
      calleNumero: String,
      colonia: String
      ) {
      viewModelScope.launch {
      val nuevaDireccion = Direccion(
      usuarioId = usuarioId,
      calleNumero = calleNumero,
      colonia = colonia,
      ciudad = "Dolores Hidalgo", // ✅ Ajustado
      codigoPostal = "37800",
      esPrincipal = _direcciones.value.isEmpty()
      )

           direccionRepository.crearDireccion(nuevaDireccion)

           // Recargar direcciones
           cargarDirecciones(usuarioId)
      }
      }

  /**
    * Calcula el total del pedido
      */
      fun calcularTotal(cantidad: Int): Double {
      return (_producto.value?.precio ?: 0.0) * cantidad
      }

  /**
    * Resetea el estado
      */
      fun resetUiState() {
      _uiState.value = PedidoUiState.Idle
      }
      }

/**
* Estados de UI para crear pedido
  */
  sealed class PedidoUiState {
  object Idle : PedidoUiState()
  object Loading : PedidoUiState()
  data class Success(val pedidoId: Int) : PedidoUiState()
  data class Error(val message: String) : PedidoUiState()
  }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.AuthRepository
import myProyects.purificapp.data.models.Usuario

/**
* ViewModel para gestión de perfil de usuario
  */
  class PerfilViewModel(
  private val authRepository: AuthRepository = AuthRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<PerfilUiState>(PerfilUiState.Idle)
  val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

  // Usuario actual
  private val _usuario = MutableStateFlow<Usuario?>(null)
  val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

  init {
  cargarUsuarioActual()
  }

  /**
    * Carga el usuario actual
      */
      fun cargarUsuarioActual() {
      viewModelScope.launch {
      _usuario.value = authRepository.getCurrentUser()
      }
      }

  /**
    * Actualiza información del perfil
      */
      fun actualizarPerfil(
      nombre: String,
      telefono: String
      ) {
      viewModelScope.launch {
      val usuarioActual = _usuario.value

           if (usuarioActual == null) {
               _uiState.value = PerfilUiState.Error("No hay sesión activa")
               return@launch
           }

           // Validaciones
           when {
               nombre.isEmpty() -> {
                   _uiState.value = PerfilUiState.Error("Ingresa tu nombre")
                   return@launch
               }
               telefono.isEmpty() -> {
                   _uiState.value = PerfilUiState.Error("Ingresa tu teléfono")
                   return@launch
               }
               telefono.length != 10 -> {
                   _uiState.value = PerfilUiState.Error("El teléfono debe tener 10 dígitos")
                   return@launch
               }
           }

           _uiState.value = PerfilUiState.Loading

           try {
               kotlinx.coroutines.delay(300)

               val usuarioActualizado = usuarioActual.copy(
                   nombre = nombre,
                   telefono = telefono
               )

               val success = authRepository.updateUser(usuarioActualizado)

               if (success) {
                   _usuario.value = usuarioActualizado
                   _uiState.value = PerfilUiState.UpdateSuccess("Perfil actualizado correctamente")
               } else {
                   _uiState.value = PerfilUiState.Error("Error al actualizar perfil")
               }

           } catch (e: Exception) {
               _uiState.value = PerfilUiState.Error("Error al actualizar: ${e.message}")
           }
      }
      }

  /**
    * Cambia la contraseña del usuario
      */
      fun cambiarPassword(
      passwordActual: String,
      passwordNuevo: String,
      passwordConfirmar: String
      ) {
      viewModelScope.launch {
      val usuarioActual = _usuario.value

           if (usuarioActual == null) {
               _uiState.value = PerfilUiState.Error("No hay sesión activa")
               return@launch
           }

           // Validaciones
           when {
               passwordActual.isEmpty() -> {
                   _uiState.value = PerfilUiState.Error("Ingresa la contraseña actual")
                   return@launch
               }
               passwordNuevo.length < 6 -> {
                   _uiState.value = PerfilUiState.Error("La contraseña debe tener al menos 6 caracteres")
                   return@launch
               }
               passwordNuevo != passwordConfirmar -> {
                   _uiState.value = PerfilUiState.Error("Las contraseñas no coinciden")
                   return@launch
               }
           }

           _uiState.value = PerfilUiState.Loading

           try {
               kotlinx.coroutines.delay(300)

               // Usar la API en lugar de comparar localmente
               val success = authRepository.cambiarPassword(
                   usuarioActual.id,
                   passwordActual,
                   passwordNuevo
               )

               if (success) {
                   _uiState.value = PerfilUiState.PasswordChanged("Contraseña actualizada correctamente")
               } else {
                   _uiState.value = PerfilUiState.Error("Contraseña actual incorrecta")
               }

           } catch (e: Exception) {
               _uiState.value = PerfilUiState.Error("Error: ${e.message}")
           }
      }
      }

  /**
    * Resetea el estado
      */
      fun resetUiState() {
      _uiState.value = PerfilUiState.Idle
      }
      }

/**
* Estados de UI del perfil
  */
  sealed class PerfilUiState {
  object Idle : PerfilUiState()
  object Loading : PerfilUiState()
  data class UpdateSuccess(val message: String) : PerfilUiState()
  data class PasswordChanged(val message: String) : PerfilUiState()
  data class Error(val message: String) : PerfilUiState()
  }

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.PurificadoraRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.*

/**
* ViewModel para el panel de proveedor
  */
  class ProveedorViewModel(
  private val pedidoRepository: PedidoRepository = PedidoRepository(),
  private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository(),
  private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
  private val usuarioRepository: UsuarioRepository = UsuarioRepository(),
  private val direccionRepository: DireccionRepository = DireccionRepository()
  ) : ViewModel() {

  // Estado de UI
  private val _uiState = MutableStateFlow<ProveedorUiState>(ProveedorUiState.Loading)
  val uiState: StateFlow<ProveedorUiState> = _uiState.asStateFlow()

  // Purificadora del proveedor
  private val _purificadora = MutableStateFlow<Purificadora?>(null)
  val purificadora: StateFlow<Purificadora?> = _purificadora.asStateFlow()

  // Pedidos pendientes
  private val _pedidosPendientes = MutableStateFlow<List<Pedido>>(emptyList())
  val pedidosPendientes: StateFlow<List<Pedido>> = _pedidosPendientes.asStateFlow()

  // Repartidores disponibles
  private val _repartidoresDisponibles = MutableStateFlow<List<Repartidor>>(emptyList())
  val repartidoresDisponibles: StateFlow<List<Repartidor>> = _repartidoresDisponibles.asStateFlow()

  // CACHES
  private val _usuariosCache = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
  val usuariosCache: StateFlow<Map<Int, Usuario>> = _usuariosCache.asStateFlow()

  private val _direccionesCache = MutableStateFlow<Map<Int, Direccion>>(emptyMap())
  val direccionesCache: StateFlow<Map<Int, Direccion>> = _direccionesCache.asStateFlow()

  private val _detallesCache = MutableStateFlow<Map<Int, List<DetallePedido>>>(emptyMap())
  val detallesCache: StateFlow<Map<Int, List<DetallePedido>>> = _detallesCache.asStateFlow()

  /**
    * Carga los datos del proveedor
      */
      fun cargarDatos(proveedorId: Int) {
      viewModelScope.launch {
      _uiState.value = ProveedorUiState.Loading

           try {
               // Cargar purificadora
               val purif = purificadoraRepository.obtenerPurificadoraDeProveedor(proveedorId)
               _purificadora.value = purif

               if (purif == null) {
                   _uiState.value = ProveedorUiState.Error("No se encontró la purificadora")
                   return@launch
               }

               kotlinx.coroutines.delay(300)

               // Cargar pedidos pendientes
               val pedidos = pedidoRepository.obtenerPedidosPendientes(purif.id)
               _pedidosPendientes.value = pedidos

               // Cargar repartidores disponibles
               val repartidores = repartidorRepository.obtenerRepartidoresDisponibles(purif.id)
               _repartidoresDisponibles.value = repartidores

               // Cargar TODOS los datos relacionados
               cargarDatosRelacionados(pedidos, repartidores)

               _uiState.value = ProveedorUiState.Success

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = ProveedorUiState.Error("Error al cargar datos: ${e.message}")
           }
      }
      }

  /**
    * Carga todos los datos relacionados en paralelo
      */
      private suspend fun cargarDatosRelacionados(pedidos: List<Pedido>, repartidores: List<Repartidor>) {
      // IDs que necesitamos cargar
      val usuariosIds = mutableSetOf<Int>()
      val direccionesIds = mutableSetOf<Int>()

      // Recolectar IDs de pedidos
      pedidos.forEach { pedido ->
      usuariosIds.add(pedido.clienteId)
      direccionesIds.add(pedido.direccionId)
      }

      // Recolectar IDs de repartidores
      repartidores.forEach { repartidor ->
      usuariosIds.add(repartidor.usuarioId)
      }

      // Cargar usuarios
      val usuariosMap = usuarioRepository.obtenerUsuarios(usuariosIds.toList())
      _usuariosCache.value = usuariosMap

      // Cargar direcciones
      val direccionesMap = mutableMapOf<Int, Direccion>()
      direccionesIds.forEach { id ->
      direccionRepository.obtenerDireccion(id)?.let { dir ->
      direccionesMap[id] = dir
      }
      }
      _direccionesCache.value = direccionesMap

      // Cargar detalles de pedidos
      val detallesMap = mutableMapOf<Int, List<DetallePedido>>()
      pedidos.forEach { pedido ->
      val detalles = pedidoRepository.obtenerDetallesPedido(pedido.id)
      detallesMap[pedido.id] = detalles
      }
      _detallesCache.value = detallesMap
      }

  /**
    * Asigna un repartidor a un pedido
      */
      fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
      viewModelScope.launch {
      try {
      pedidoRepository.asignarRepartidor(pedidoId, repartidorId)

               // Recargar datos
               _purificadora.value?.let { purif ->
                   cargarDatos(purif.proveedorPrincipalId)
               }

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = ProveedorUiState.Error("Error al asignar repartidor: ${e.message}")
           }
      }
      }

  /**
    * Recarga los datos
      */
      fun recargar() {
      _purificadora.value?.let { purif ->
      cargarDatos(purif.proveedorPrincipalId)
      }
      }

  /**
    * Obtiene estadísticas del proveedor
      */
      fun obtenerEstadisticas(): ProveedorEstadisticas {
      return ProveedorEstadisticas(
      pedidosPendientes = _pedidosPendientes.value.size,
      repartidoresDisponibles = _repartidoresDisponibles.value.size
      )
      }

  // FUNCIONES DE ACCESO A CACHES
  fun obtenerUsuario(usuarioId: Int): Usuario? {
  return _usuariosCache.value[usuarioId]
  }

  fun obtenerDireccion(direccionId: Int): Direccion? {
  return _direccionesCache.value[direccionId]
  }

  fun obtenerDetalles(pedidoId: Int): List<DetallePedido> {
  return _detallesCache.value[pedidoId] ?: emptyList()
  }

  fun contarPedidosActivosRepartidor(repartidorId: Int): Int {
  return _pedidosPendientes.value.count { it.repartidorId == repartidorId }
  }
  }

/**
* Estados de UI del proveedor
  */
  sealed class ProveedorUiState {
  object Loading : ProveedorUiState()
  object Success : ProveedorUiState()
  data class Error(val message: String) : ProveedorUiState()
  }

/**
* Estadísticas del proveedor
  */
  data class ProveedorEstadisticas(
  val pedidosPendientes: Int,
  val repartidoresDisponibles: Int
  )

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.repository.PedidoRepository
import myProyects.purificapp.data.repository.RepartidorRepository
import myProyects.purificapp.data.repository.UsuarioRepository
import myProyects.purificapp.data.repository.DireccionRepository
import myProyects.purificapp.data.models.*

/**
* ViewModel para el panel de repartidor
* ✅ COMPLETO con todos los caches
  */
  class RepartidorViewModel(
  private val pedidoRepository: PedidoRepository = PedidoRepository(),
  private val repartidorRepository: RepartidorRepository = RepartidorRepository(),
  private val usuarioRepository: UsuarioRepository = UsuarioRepository(),
  private val direccionRepository: DireccionRepository = DireccionRepository()
  ) : ViewModel() {

  private val _uiState = MutableStateFlow<RepartidorUiState>(RepartidorUiState.Loading)
  val uiState: StateFlow<RepartidorUiState> = _uiState.asStateFlow()

  private val _repartidor = MutableStateFlow<Repartidor?>(null)
  val repartidor: StateFlow<Repartidor?> = _repartidor.asStateFlow()

  private val _pedidosAsignados = MutableStateFlow<List<Pedido>>(emptyList())
  val pedidosAsignados: StateFlow<List<Pedido>> = _pedidosAsignados.asStateFlow()

  // ✅ CACHES
  private val _usuariosCache = MutableStateFlow<Map<Int, Usuario>>(emptyMap())
  val usuariosCache: StateFlow<Map<Int, Usuario>> = _usuariosCache.asStateFlow()

  private val _direccionesCache = MutableStateFlow<Map<Int, Direccion>>(emptyMap())
  val direccionesCache: StateFlow<Map<Int, Direccion>> = _direccionesCache.asStateFlow()

  private val _detallesCache = MutableStateFlow<Map<Int, List<DetallePedido>>>(emptyMap())
  val detallesCache: StateFlow<Map<Int, List<DetallePedido>>> = _detallesCache.asStateFlow()

  fun cargarDatos(usuarioId: Int) {
  viewModelScope.launch {
  _uiState.value = RepartidorUiState.Loading

           try {
               val rep = repartidorRepository.obtenerRepartidorPorUsuario(usuarioId)
               _repartidor.value = rep

               if (rep == null) {
                   _uiState.value = RepartidorUiState.Error("No se encontró información del repartidor")
                   return@launch
               }

               kotlinx.coroutines.delay(300)

               val pedidos = pedidoRepository.obtenerPedidosActivosRepartidor(usuarioId)
               _pedidosAsignados.value = pedidos

               // ✅ Cargar todos los datos relacionados
               cargarDatosRelacionados(pedidos)

               _uiState.value = RepartidorUiState.Success

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = RepartidorUiState.Error("Error al cargar datos: ${e.message}")
           }
       }
  }

  /**
    * ✅ NUEVO: Carga todos los datos relacionados
      */
      private suspend fun cargarDatosRelacionados(pedidos: List<Pedido>) {
      val usuariosIds = pedidos.map { it.clienteId }.distinct()
      val direccionesIds = pedidos.map { it.direccionId }.distinct()

      // Cargar usuarios
      val usuariosMap = usuarioRepository.obtenerUsuarios(usuariosIds)
      _usuariosCache.value = usuariosMap

      // Cargar direcciones
      val direccionesMap = mutableMapOf<Int, Direccion>()
      direccionesIds.forEach { id ->
      direccionRepository.obtenerDireccion(id)?.let { dir ->
      direccionesMap[id] = dir
      }
      }
      _direccionesCache.value = direccionesMap

      // Cargar detalles
      val detallesMap = mutableMapOf<Int, List<DetallePedido>>()
      pedidos.forEach { pedido ->
      val detalles = pedidoRepository.obtenerDetallesPedido(pedido.id)
      detallesMap[pedido.id] = detalles
      }
      _detallesCache.value = detallesMap
      }

  fun marcarComoEntregado(pedidoId: Int, observaciones: String = "") {
  viewModelScope.launch {
  try {
  val obs = observaciones.ifEmpty { "Entregado exitosamente" }
  pedidoRepository.marcarComoEntregado(pedidoId, obs)

               _repartidor.value?.let { rep ->
                   cargarDatos(rep.usuarioId)
               }

               _uiState.value = RepartidorUiState.PedidoEntregado

           } catch (e: Exception) {
               e.printStackTrace()
               _uiState.value = RepartidorUiState.Error("Error al marcar como entregado: ${e.message}")
           }
       }
  }

  fun recargar() {
  _repartidor.value?.let { rep ->
  cargarDatos(rep.usuarioId)
  }
  }

  fun obtenerEstadisticas(): RepartidorEstadisticas? {
  val rep = _repartidor.value ?: return null

       return RepartidorEstadisticas(
           pedidosCompletados = rep.pedidosCompletados,
           pedidosPendientes = _pedidosAsignados.value.size,
           zonaAsignada = rep.zonaAsignada,
           disponible = rep.disponible
       )
  }

  fun resetUiState() {
  _uiState.value = RepartidorUiState.Success
  }

  // ✅ FUNCIONES DE ACCESO
  fun obtenerUsuario(usuarioId: Int): Usuario? {
  return _usuariosCache.value[usuarioId]
  }

  fun obtenerDireccion(direccionId: Int): Direccion? {
  return _direccionesCache.value[direccionId]
  }

  fun obtenerDetalles(pedidoId: Int): List<DetallePedido> {
  return _detallesCache.value[pedidoId] ?: emptyList()
  }
  }

sealed class RepartidorUiState {
object Loading : RepartidorUiState()
object Success : RepartidorUiState()
object PedidoEntregado : RepartidorUiState()
data class Error(val message: String) : RepartidorUiState()
}

data class RepartidorEstadisticas(
val pedidosCompletados: Int,
val pedidosPendientes: Int,
val zonaAsignada: String,
val disponible: Boolean
)

package myProyects.purificapp.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.data.repository.PurificadoraRepository

/**
* ViewModel para seleccionar purificadora
  */
  class SeleccionarPurificadoraViewModel(
  private val purificadoraRepository: PurificadoraRepository = PurificadoraRepository()
  ) : ViewModel() {

  // Estado de carga
  private val _isLoading = MutableStateFlow(true)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  // Lista de purificadoras
  private val _purificadoras = MutableStateFlow<List<Purificadora>>(emptyList())
  val purificadoras: StateFlow<List<Purificadora>> = _purificadoras.asStateFlow()

  // Error
  private val _error = MutableStateFlow<String?>(null)
  val error: StateFlow<String?> = _error.asStateFlow()

  init {
  cargarPurificadoras()
  }

  /**
    * Carga las purificadoras activas
      */
      fun cargarPurificadoras() {
      viewModelScope.launch {
      _isLoading.value = true
      _error.value = null

           try {
               val purifs = purificadoraRepository.obtenerPurificadorasActivas()
               _purificadoras.value = purifs
           } catch (e: Exception) {
               e.printStackTrace()
               _error.value = "Error al cargar purificadoras: ${e.message}"
           } finally {
               _isLoading.value = false
           }
      }
      }

  /**
    * Selecciona una purificadora y guarda la preferencia
      */
      fun seleccionarPurificadora(purificadoraId: Int) {
      purificadoraRepository.seleccionarPurificadora(purificadoraId)
      }
      }

package myProyects.purificapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import myProyects.purificapp.presentation.navigation.RequireAuth
import myProyects.purificapp.presentation.navigation.RequireCliente
import myProyects.purificapp.presentation.navigation.RequireProveedor
import myProyects.purificapp.presentation.navigation.RequireRepartidor
import myProyects.purificapp.presentation.screens.*
import myProyects.purificapp.ui.theme.PurificAppTheme

/**
* Actividad principal de la aplicación PurificApp.
* Configura el tema y el host de navegación.
  */
  class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent {
  PurificAppTheme {
  PurificAppNavigation()
  }
  }
  }
  }

/**
* Define el grafo de navegación de la aplicación.
* Gestiona las rutas públicas, de cliente, proveedor y repartidor.
  */
  @Preview
  @Composable
  fun PurificAppNavigation() {
  val navController = rememberNavController()

  NavHost(navController = navController, startDestination = "welcome") {

       // ========== RUTAS PÚBLICAS (Sin protección) ==========
       composable("welcome") {
           WelcomeScreen(navController)
       }

       composable("login") {
           LoginScreen(navController)
       }

       composable("register") {
           RegisterScreen(navController)
       }

       // ========== RUTAS DE CLIENTE (Protegidas) ==========
       composable("seleccionar_purificadora") {
           RequireCliente(navController) {
               SeleccionarPurificadoraScreen(navController)
           }
       }

       composable(
           route = "catalogo/{purificadoraId}",
           arguments = listOf(navArgument("purificadoraId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireCliente(navController) {
               val purificadoraId = backStackEntry.arguments?.getInt("purificadoraId") ?: 1
               CatalogoScreen(navController, purificadoraId)
           }
       }

       composable(
           route = "pedido/{purificadoraId}",
           arguments = listOf(navArgument("purificadoraId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireCliente(navController) {
               val purificadoraId = backStackEntry.arguments?.getInt("purificadoraId") ?: 1
               PedidoScreen(navController, purificadoraId)
           }
       }

       composable(
           route = "confirmacion/{pedidoId}",
           arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireCliente(navController) {
               val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
               ConfirmacionScreen(navController, pedidoId)
           }
       }

       composable(
           route = "detalle_pedido/{pedidoId}",
           arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireAuth(navController) {
               val pedidoId = backStackEntry.arguments?.getInt("pedidoId") ?: 0
               DetallePedidoScreen(navController, pedidoId)
           }
       }

       composable("historial") {
           RequireCliente(navController) {
               HistorialScreen(navController)
           }
       }

       composable("mis_direcciones") {
           RequireCliente(navController) {
               MisDireccionesScreen(navController)
           }
       }

       composable("agregar_direccion") {
           RequireCliente(navController) {
               AgregarDireccionScreen(navController)
           }
       }

       composable(
           route = "editar_direccion/{direccionId}",
           arguments = listOf(navArgument("direccionId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireCliente(navController) {
               val direccionId = backStackEntry.arguments?.getInt("direccionId") ?: 0
               EditarDireccionScreen(navController, direccionId)
           }
       }

       // ========== RUTAS DE PROVEEDOR (Protegidas) ==========

       composable("proveedor") {
           RequireProveedor(navController) {
               ProveedorScreen(navController)
           }
       }

       composable("estadisticas") {
           RequireProveedor(navController) {
               EstadisticasScreen(navController)
           }
       }

       composable("gestion_productos") {
           RequireProveedor(navController) {
               GestionProductosScreen(navController)
           }
       }

       composable("agregar_producto") {
           RequireProveedor(navController) {
               AgregarProductoScreen(navController)
           }
       }

       composable(
           route = "editar_producto/{productoId}",
           arguments = listOf(navArgument("productoId") { type = NavType.IntType })
       ) { backStackEntry ->
           RequireProveedor(navController) {
               val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
               EditarProductoScreen(navController, productoId)
           }
       }

       composable("gestion_repartidores") {
           RequireProveedor(navController) {
               GestionRepartidoresScreen(navController)
           }
       }

       composable("agregar_repartidor") {
           RequireProveedor(navController) {
               AgregarRepartidorScreen(navController)
           }
       }

       // ========== RUTAS DE REPARTIDOR (Protegidas) ==========

       composable("repartidor") {
           RequireRepartidor(navController) {
               RepartidorScreen(navController)
           }
       }

       composable(
           route = "editar_repartidor/{repartidorId}/{usuarioId}",
           arguments = listOf(
               navArgument("repartidorId") { type = NavType.IntType },
               navArgument("usuarioId") { type = NavType.IntType }
           )
       ) { backStackEntry ->
           val repartidorId = backStackEntry.arguments?.getInt("repartidorId") ?: 0
           val usuarioId = backStackEntry.arguments?.getInt("usuarioId") ?: 0
           EditarRepartidorScreen(navController, repartidorId, usuarioId)
       }

       // ========== RUTAS COMPARTIDAS (Requieren autenticación) ==========

       composable("perfil") {
           RequireAuth(navController) {
               PerfilScreen(navController)
           }
       }
  }
  }
