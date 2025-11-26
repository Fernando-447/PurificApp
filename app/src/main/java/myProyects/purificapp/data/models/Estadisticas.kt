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