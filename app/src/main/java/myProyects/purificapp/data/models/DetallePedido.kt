package myProyects.purificapp.data.models

data class DetallePedido(
    val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val cantidad: Int,
    val precioUnitario: Double,
    val subTotal: Double
)