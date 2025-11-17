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