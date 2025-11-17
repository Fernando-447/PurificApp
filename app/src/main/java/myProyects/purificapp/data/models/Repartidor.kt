package myProyects.purificapp.data.models

data class Repartidor(
    val id: Int = 0,
    val usuarioId: Int,
    val purificadoraId: Int,
    val zonaAsignada: String,
    val disponible: Boolean = true,
    val pedidosCompletados: Int = 0
)