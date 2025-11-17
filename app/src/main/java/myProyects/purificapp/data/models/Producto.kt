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