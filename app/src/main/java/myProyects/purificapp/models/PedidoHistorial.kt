package myProyects.purificapp.models

data class PedidoHistorial(
    val id: Int = 0,
    val pedidoId: Int,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val fechaCambio: String,
    val observaciones: String = ""
)