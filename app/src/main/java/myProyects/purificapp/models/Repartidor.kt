package myProyects.purificapp.models

data class Repartidor(
    val id: Int = 0,
    val usuarioId: Int,
    val zonaAsignada: String,
    val disponible: Boolean = true,
    val pedidosCompletados: Int = 0
)