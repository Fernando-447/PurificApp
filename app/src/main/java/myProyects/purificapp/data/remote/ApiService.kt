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