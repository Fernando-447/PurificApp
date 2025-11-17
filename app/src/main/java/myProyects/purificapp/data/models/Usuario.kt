package myProyects.purificapp.data.models

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val telefono: String,
    val password: String,
    val tipoUsuario: String,
    val fechaRegistro: String = ""
)