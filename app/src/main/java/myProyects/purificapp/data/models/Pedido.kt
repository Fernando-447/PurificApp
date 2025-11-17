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