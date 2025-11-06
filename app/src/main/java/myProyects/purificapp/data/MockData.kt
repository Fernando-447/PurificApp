package myProyects.purificapp.data

import myProyects.purificapp.models.*
import java.text.SimpleDateFormat
import java.util.Date

object MockData {

    // Usuario actual logueado (simulado)
    var usuarioActual: Usuario? = null

    // Usuarios de prueba - CORREGIDO: caracteres especiales
    val usuarios = mutableListOf(
        Usuario(
            id = 1,
            nombre = "Juan Perez",
            email = "juan@cliente.com",
            telefono = "4771234567",
            password = "123456",
            tipoUsuario = "cliente",
            fechaRegistro = "2025-01-15"
        ),
        Usuario(
            id = 2,
            nombre = "Maria Lopez",
            email = "maria@proveedor.com",
            telefono = "4771234568",
            password = "123456",
            tipoUsuario = "proveedor",
            fechaRegistro = "2025-01-10"
        ),
        Usuario(
            id = 3,
            nombre = "Carlos Ruiz",
            email = "carlos@repartidor.com",
            telefono = "4771234569",
            password = "123456",
            tipoUsuario = "repartidor",
            fechaRegistro = "2025-01-12"
        ),
        Usuario(
            id = 4,
            nombre = "Pedro Sanchez",
            email = "pedro@repartidor.com",
            telefono = "4771234570",
            password = "123456",
            tipoUsuario = "repartidor",
            fechaRegistro = "2025-01-12"
        )
    )

    // Direcciones de prueba
    val direcciones = mutableListOf(
        Direccion(
            id = 1,
            usuarioId = 1,
            calleNumero = "Av. Juarez #123",
            colonia = "Centro",
            ciudad = "Leon",
            codigoPostal = "37000",
            referencia = "Casa azul, entre Madero e Hidalgo",
            esPrincipal = true
        ),
        Direccion(
            id = 2,
            usuarioId = 1,
            calleNumero = "Calle Morelos #45",
            colonia = "San Juan",
            ciudad = "Leon",
            codigoPostal = "37150",
            referencia = "Porton negro",
            esPrincipal = false
        )
    )

    // Productos de prueba
    val productos = mutableListOf(
        Producto(
            id = 1,
            nombre = "Garrafon 20L",
            descripcion = "Agua purificada de calidad premium",
            precio = 25.0,
            stock = 100,
            activo = true,
            fechaCreacion = "2025-01-01"
        ),
        Producto(
            id = 2,
            nombre = "Paquete 2 Garrafones",
            descripcion = "Ahorra con el paquete",
            precio = 48.0,
            stock = 50,
            activo = true,
            fechaCreacion = "2025-01-01"
        ),
        Producto(
            id = 3,
            nombre = "Paquete 4 Garrafones",
            descripcion = "Mejor precio por unidad",
            precio = 92.0,
            stock = 30,
            activo = true,
            fechaCreacion = "2025-01-01"
        ),
        Producto(
            id = 4,
            nombre = "Garrafon + Botellon 10L",
            descripcion = "Combo especial",
            precio = 40.0,
            stock = 40,
            activo = true,
            fechaCreacion = "2025-01-01"
        )
    )

    // Repartidores
    val repartidores = mutableListOf(
        Repartidor(
            id = 1,
            usuarioId = 3,
            zonaAsignada = "Centro",
            disponible = true,
            pedidosCompletados = 25
        ),
        Repartidor(
            id = 2,
            usuarioId = 4,
            zonaAsignada = "Norte",
            disponible = true,
            pedidosCompletados = 18
        )
    )

    // Pedidos de prueba
    val pedidos = mutableListOf(
        Pedido(
            id = 1,
            clienteId = 1,
            repartidorId = null,
            direccionId = 1,
            total = 50.0,
            estado = "Pendiente",
            fechaPedido = "2025-11-05 10:30",
            tiempoEspera = 30,
            referenciasAdicionales = "Tocar el timbre 2 veces"
        ),
        Pedido(
            id = 2,
            clienteId = 1,
            repartidorId = 1,
            direccionId = 1,
            total = 25.0,
            estado = "En proceso",
            fechaPedido = "2025-11-05 09:00",
            tiempoEspera = 45,
            referenciasAdicionales = ""
        ),
        Pedido(
            id = 3,
            clienteId = 1,
            repartidorId = 1,
            direccionId = 1,
            total = 75.0,
            estado = "Entregado",
            fechaPedido = "2025-11-04 15:00",
            fechaEntrega = "2025-11-04 15:45",
            tiempoEspera = 30,
            referenciasAdicionales = ""
        )
    )

    // Detalles de pedidos
    val detallesPedidos = mutableListOf(
        DetallePedido(1, 1, 1, 2, 25.0, 50.0),
        DetallePedido(2, 2, 1, 1, 25.0, 25.0),
        DetallePedido(3, 3, 1, 3, 25.0, 75.0)
    )

    // Historial de pedidos
    val historialPedidos = mutableListOf(
        PedidoHistorial(
            id = 1,
            pedidoId = 2,
            estadoAnterior = "Pendiente",
            estadoNuevo = "En proceso",
            fechaCambio = "2025-11-05 09:15",
            observaciones = "Asignado a Carlos Ruiz"
        ),
        PedidoHistorial(
            id = 2,
            pedidoId = 3,
            estadoAnterior = "Pendiente",
            estadoNuevo = "En proceso",
            fechaCambio = "2025-11-04 15:05",
            observaciones = "Asignado a Carlos Ruiz"
        ),
        PedidoHistorial(
            id = 3,
            pedidoId = 3,
            estadoAnterior = "En proceso",
            estadoNuevo = "Entregado",
            fechaCambio = "2025-11-04 15:45",
            observaciones = "Entregado exitosamente"
        )
    )

    // Helper para formato de fecha
    private fun obtenerFechaActual(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date())
    }

    // Funciones helper
    fun login(email: String, password: String): Usuario? {
        return usuarios.find { it.email == email && it.password == password }
    }

    fun registrarUsuario(usuario: Usuario): Boolean {
        if (usuarios.any { it.email == usuario.email }) {
            return false
        }
        val nuevoUsuario = usuario.copy(id = usuarios.size + 1)
        usuarios.add(nuevoUsuario)
        return true
    }

    fun obtenerDireccionesUsuario(usuarioId: Int): List<Direccion> {
        return direcciones.filter { it.usuarioId == usuarioId }
    }

    fun agregarDireccion(direccion: Direccion) {
        val nuevaDireccion = direccion.copy(id = direcciones.size + 1)
        direcciones.add(nuevaDireccion)
    }

    fun crearPedido(pedido: Pedido, detalles: List<DetallePedido>): Int {
        val nuevoPedidoId = pedidos.size + 1
        val nuevoPedido = pedido.copy(id = nuevoPedidoId)
        pedidos.add(nuevoPedido)

        detalles.forEach { detalle ->
            val nuevoDetalle = detalle.copy(
                id = detallesPedidos.size + 1,
                pedidoId = nuevoPedidoId
            )
            detallesPedidos.add(nuevoDetalle)
        }

        // Registrar en historial
        registrarHistorial(
            pedidoId = nuevoPedidoId,
            estadoAnterior = "",
            estadoNuevo = "Pendiente",
            observaciones = "Pedido creado"
        )

        return nuevoPedidoId
    }

    fun obtenerPedidosCliente(clienteId: Int): List<Pedido> {
        return pedidos.filter { it.clienteId == clienteId }
    }

    fun obtenerPedidosPendientes(): List<Pedido> {
        return pedidos.filter { it.estado == "Pendiente" }
    }

    fun obtenerPedidosRepartidor(repartidorId: Int): List<Pedido> {
        return pedidos.filter { it.repartidorId == repartidorId && it.estado != "Entregado" }
    }

    fun obtenerDetallesPedido(pedidoId: Int): List<DetallePedido> {
        return detallesPedidos.filter { it.pedidoId == pedidoId }
    }

    // Obtener historial de un pedido
    fun obtenerHistorialPedido(pedidoId: Int): List<PedidoHistorial> {
        return historialPedidos.filter { it.pedidoId == pedidoId }
            .sortedBy { it.fechaCambio }
    }

    // Actualizar estado con historial
    fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: String, observaciones: String = "") {
        val index = pedidos.indexOfFirst { it.id == pedidoId }
        if (index != -1) {
            val pedido = pedidos[index]
            val estadoAnterior = pedido.estado

            pedidos[index] = pedido.copy(
                estado = nuevoEstado,
                fechaEntrega = if (nuevoEstado == "Entregado")
                    obtenerFechaActual()
                else null
            )

            // Registrar en historial
            registrarHistorial(
                pedidoId = pedidoId,
                estadoAnterior = estadoAnterior,
                estadoNuevo = nuevoEstado,
                observaciones = observaciones.ifEmpty {
                    when (nuevoEstado) {
                        "En proceso" -> "Pedido en camino"
                        "Entregado" -> "Pedido entregado exitosamente"
                        "Cancelado" -> "Pedido cancelado"
                        else -> "Estado actualizado"
                    }
                }
            )

            // Si se entrego, incrementar contador del repartidor
            if (nuevoEstado == "Entregado" && pedido.repartidorId != null) {
                val repartidorIndex = repartidores.indexOfFirst {
                    it.usuarioId == pedido.repartidorId
                }
                if (repartidorIndex != -1) {
                    val repartidor = repartidores[repartidorIndex]
                    repartidores[repartidorIndex] = repartidor.copy(
                        pedidosCompletados = repartidor.pedidosCompletados + 1,
                        disponible = true
                    )
                }
            }
        }
    }

    // Asignar repartidor con historial
    fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        val index = pedidos.indexOfFirst { it.id == pedidoId }
        if (index != -1) {
            val pedido = pedidos[index]
            val usuario = usuarios.find { it.id == repartidorId }

            pedidos[index] = pedido.copy(
                repartidorId = repartidorId,
                estado = "En proceso"
            )

            // Marcar repartidor como no disponible
            val repartidorIndex = repartidores.indexOfFirst { it.usuarioId == repartidorId }
            if (repartidorIndex != -1) {
                val r = repartidores[repartidorIndex]
                repartidores[repartidorIndex] = r.copy(disponible = false)
            }

            // Registrar en historial
            registrarHistorial(
                pedidoId = pedidoId,
                estadoAnterior = pedido.estado,
                estadoNuevo = "En proceso",
                observaciones = "Asignado a ${usuario?.nombre ?: "repartidor"}"
            )
        }
    }

    // Registrar cambio en historial
    private fun registrarHistorial(
        pedidoId: Int,
        estadoAnterior: String,
        estadoNuevo: String,
        observaciones: String
    ) {
        val nuevoHistorial = PedidoHistorial(
            id = historialPedidos.size + 1,
            pedidoId = pedidoId,
            estadoAnterior = estadoAnterior,
            estadoNuevo = estadoNuevo,
            fechaCambio = obtenerFechaActual(),
            observaciones = observaciones
        )
        historialPedidos.add(nuevoHistorial)
    }

    // Obtener repartidores disponibles
    fun obtenerRepartidoresDisponibles(): List<Repartidor> {
        return repartidores.filter { it.disponible }
    }

    // Obtener nombre de repartidor
    fun obtenerNombreRepartidor(usuarioId: Int): String {
        return usuarios.find { it.id == usuarioId }?.nombre ?: "Desconocido"
    }

    // Obtener producto por ID
    fun obtenerProducto(productoId: Int): Producto? {
        return productos.find { it.id == productoId }
    }
}