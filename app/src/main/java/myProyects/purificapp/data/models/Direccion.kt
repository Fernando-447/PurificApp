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