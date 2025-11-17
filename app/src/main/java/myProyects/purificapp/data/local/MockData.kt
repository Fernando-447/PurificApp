package myProyects.purificapp.data.local

import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.Direccion
import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.PedidoHistorial
import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.models.Purificadora
import myProyects.purificapp.data.models.Repartidor
import myProyects.purificapp.data.models.Usuario
import java.text.SimpleDateFormat
import java.util.Date

object MockData {

    var usuarioActual: Usuario? = null
    var purificadoraSeleccionada: Int? = null

    // ===== PURIFICADORAS =====
    val purificadoras = mutableListOf(
        Purificadora(
            id = 1,
            nombre = "Purificadora Agua Cristal",
            descripcion = "Agua purificada de la mejor calidad",
            direccion = "Av. Principal #100, Centro",
            telefono = "4771234560",
            email = "contacto@aguacristal.com",
            horarioAtencion = "Lun-Dom 8:00-20:00",
            zonaCobertura = "Centro, Norte",
            proveedorPrincipalId = 2,
            activo = true,
            calificacion = 4.5,
            totalPedidos = 150,
            fechaRegistro = "2025-01-01"
        ),
        Purificadora(
            id = 2,
            nombre = "Purificadora Agua Pura",
            descripcion = "Servicio rapido y confiable",
            direccion = "Blvd. Sur #200",
            telefono = "4771234561",
            email = "info@aguapura.com",
            horarioAtencion = "Lun-Sab 9:00-19:00",
            zonaCobertura = "Sur, Este",
            proveedorPrincipalId = 5,
            activo = true,
            calificacion = 4.8,
            totalPedidos = 200,
            fechaRegistro = "2024-12-01"
        )
    )

    // ===== USUARIOS =====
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
        ),
        Usuario(
            id = 5,
            nombre = "Ana Garcia",
            email = "ana@proveedor.com",
            telefono = "4771234571",
            password = "123456",
            tipoUsuario = "proveedor",
            fechaRegistro = "2024-12-01"
        )
    )

    // ===== DIRECCIONES =====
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

    // ===== PRODUCTOS =====
    val productos = mutableListOf(
        // Productos de Agua Cristal (purificadoraId = 1)
        Producto(
            id = 1,
            purificadoraId = 1,
            nombre = "Garrafon 20L",
            descripcion = "Agua purificada de calidad premium",
            precio = 25.0,
            stock = 100,
            activo = true,
            fechaCreacion = "2025-01-01"
        ),
        Producto(
            id = 2,
            purificadoraId = 1,
            nombre = "Paquete 2 Garrafones",
            descripcion = "Ahorra con el paquete",
            precio = 48.0,
            stock = 50,
            activo = true,
            fechaCreacion = "2025-01-01"
        ),
        // Productos de Agua Pura (purificadoraId = 2)
        Producto(
            id = 3,
            purificadoraId = 2,
            nombre = "Garrafon 20L Premium",
            descripcion = "Agua purificada con minerales",
            precio = 30.0,
            stock = 80,
            activo = true,
            fechaCreacion = "2024-12-01"
        ),
        Producto(
            id = 4,
            purificadoraId = 2,
            nombre = "Paquete 3 Garrafones",
            descripcion = "Oferta especial",
            precio = 85.0,
            stock = 40,
            activo = true,
            fechaCreacion = "2024-12-01"
        )
    )

    // ===== REPARTIDORES =====
    val repartidores = mutableListOf(
        Repartidor(
            id = 1,
            usuarioId = 3,
            purificadoraId = 1,
            zonaAsignada = "Centro",
            disponible = true,
            pedidosCompletados = 25
        ),
        Repartidor(
            id = 2,
            usuarioId = 4,
            purificadoraId = 2,
            zonaAsignada = "Sur",
            disponible = true,
            pedidosCompletados = 18
        )
    )

    // ===== PEDIDOS =====
    val pedidos = mutableListOf(
        Pedido(
            id = 1,
            clienteId = 1,
            purificadoraId = 1,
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
            purificadoraId = 1,
            repartidorId = 1,
            direccionId = 1,
            total = 25.0,
            estado = "En proceso",
            fechaPedido = "2025-11-05 09:00",
            tiempoEspera = 45,
            referenciasAdicionales = ""
        )
    )

    // ===== DETALLES DE PEDIDOS =====
    val detallesPedidos = mutableListOf(
        DetallePedido(1, 1, 1, 2, 25.0, 50.0),
        DetallePedido(2, 2, 1, 1, 25.0, 25.0)
    )

    // ===== HISTORIAL DE PEDIDOS =====
    val historialPedidos = mutableListOf(
        PedidoHistorial(
            id = 1,
            pedidoId = 2,
            estadoAnterior = "Pendiente",
            estadoNuevo = "En proceso",
            fechaCambio = "2025-11-05 09:15",
            observaciones = "Asignado a Carlos Ruiz"
        )
    )

    // ===== FUNCIONES AUXILIARES =====

    private fun obtenerFechaActual(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date())
    }

    private fun obtenerNuevoId(lista: List<Any>): Int {
        return when {
            lista.isEmpty() -> 1
            else -> {
                val maxId = when (lista.first()) {
                    is Usuario -> (lista as List<Usuario>).maxOfOrNull { it.id } ?: 0
                    is Direccion -> (lista as List<Direccion>).maxOfOrNull { it.id } ?: 0
                    is Producto -> (lista as List<Producto>).maxOfOrNull { it.id } ?: 0
                    is Pedido -> (lista as List<Pedido>).maxOfOrNull { it.id } ?: 0
                    is DetallePedido -> (lista as List<DetallePedido>).maxOfOrNull { it.id } ?: 0
                    is Repartidor -> (lista as List<Repartidor>).maxOfOrNull { it.id } ?: 0
                    is PedidoHistorial -> (lista as List<PedidoHistorial>).maxOfOrNull { it.id } ?: 0
                    else -> 0
                }
                maxId + 1
            }
        }
    }

    // ===== AUTENTICACIÓN =====

    fun login(email: String, password: String): Usuario? {
        return usuarios.find { it.email == email && it.password == password }
    }

    fun registrarUsuario(usuario: Usuario): Boolean {
        if (usuarios.any { it.email == usuario.email }) {
            return false
        }
        val nuevoUsuario = usuario.copy(id = obtenerNuevoId(usuarios))
        usuarios.add(nuevoUsuario)
        return true
    }

    // ===== PURIFICADORAS =====

    fun obtenerPurificadorasActivas(): List<Purificadora> {
        return purificadoras.filter { it.activo }
    }

    fun obtenerPurificadora(id: Int): Purificadora? {
        return purificadoras.find { it.id == id }
    }

    fun obtenerPurificadoraDeProveedor(proveedorId: Int): Purificadora? {
        return purificadoras.find { it.proveedorPrincipalId == proveedorId }
    }

    // ===== PRODUCTOS =====

    fun obtenerProductosDePurificadora(purificadoraId: Int): List<Producto> {
        return productos.filter { it.purificadoraId == purificadoraId && it.activo }
    }

    fun obtenerProducto(productoId: Int): Producto? {
        return productos.find { it.id == productoId }
    }

    fun agregarProducto(producto: Producto): Int {
        val nuevoProducto = producto.copy(
            id = obtenerNuevoId(productos),
            fechaCreacion = SimpleDateFormat("yyyy-MM-dd").format(Date())
        )
        productos.add(nuevoProducto)
        return nuevoProducto.id
    }

    fun actualizarProducto(producto: Producto): Boolean {
        val index = productos.indexOfFirst { it.id == producto.id }
        return if (index != -1) {
            productos[index] = producto
            true
        } else false
    }

    fun eliminarProducto(productoId: Int): Boolean {
        val index = productos.indexOfFirst { it.id == productoId }
        return if (index != -1) {
            productos.removeAt(index)
            true
        } else false
    }

    fun cambiarEstadoProducto(productoId: Int, activo: Boolean): Boolean {
        val index = productos.indexOfFirst { it.id == productoId }
        return if (index != -1) {
            productos[index] = productos[index].copy(activo = activo)
            true
        } else false
    }

    // ===== REPARTIDORES =====

    fun obtenerRepartidoresDePurificadora(purificadoraId: Int): List<Repartidor> {
        return repartidores.filter { it.purificadoraId == purificadoraId }
    }

    fun obtenerRepartidoresDisponibles(purificadoraId: Int): List<Repartidor> {
        return repartidores.filter {
            it.purificadoraId == purificadoraId && it.disponible
        }
    }

    fun agregarRepartidor(repartidor: Repartidor): Int {
        val nuevoRepartidor = repartidor.copy(id = obtenerNuevoId(repartidores))
        repartidores.add(nuevoRepartidor)
        return nuevoRepartidor.id
    }

    fun obtenerRepartidor(repartidorId: Int): Repartidor? {
        return repartidores.find { it.id == repartidorId }
    }

    fun obtenerRepartidorPorUsuario(usuarioId: Int): Repartidor? {
        return repartidores.find { it.usuarioId == usuarioId }
    }

    // ✨ NUEVA FUNCIÓN AGREGADA
    fun obtenerPedidosActivosRepartidor(usuarioId: Int): List<Pedido> {
        return pedidos.filter {
            it.repartidorId == usuarioId && it.estado != "Entregado" && it.estado != "Cancelado"
        }
    }

    // ===== PEDIDOS =====

    fun obtenerPedidosPendientes(purificadoraId: Int): List<Pedido> {
        return pedidos.filter {
            it.purificadoraId == purificadoraId && it.estado == "Pendiente"
        }
    }

    fun obtenerPedidosRepartidor(repartidorId: Int): List<Pedido> {
        return pedidos.filter {
            it.repartidorId == repartidorId &&
                    it.estado != "Entregado" &&
                    it.estado != "Cancelado"
        }
    }

    fun obtenerPedidosCliente(clienteId: Int): List<Pedido> {
        return pedidos.filter { it.clienteId == clienteId }
    }

    fun crearPedido(pedido: Pedido, detalles: List<DetallePedido>): Int {
        val nuevoPedidoId = obtenerNuevoId(pedidos)
        val nuevoPedido = pedido.copy(
            id = nuevoPedidoId,
            fechaPedido = obtenerFechaActual()
        )
        pedidos.add(nuevoPedido)

        detalles.forEach { detalle ->
            val nuevoDetalle = detalle.copy(
                id = obtenerNuevoId(detallesPedidos),
                pedidoId = nuevoPedidoId
            )
            detallesPedidos.add(nuevoDetalle)
        }

        registrarHistorial(
            pedidoId = nuevoPedidoId,
            estadoAnterior = "",
            estadoNuevo = "Pendiente",
            observaciones = "Pedido creado"
        )

        return nuevoPedidoId
    }

    fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        val index = pedidos.indexOfFirst { it.id == pedidoId }
        if (index != -1) {
            val pedido = pedidos[index]
            val repartidor = repartidores.find { it.id == repartidorId }
            val usuario = repartidor?.let { usuarios.find { u -> u.id == it.usuarioId } }

            pedidos[index] = pedido.copy(
                repartidorId = repartidorId,
                estado = "En proceso"
            )

            val repartidorIndex = repartidores.indexOfFirst { it.id == repartidorId }
            if (repartidorIndex != -1) {
                val r = repartidores[repartidorIndex]
                repartidores[repartidorIndex] = r.copy(disponible = false)
            }

            registrarHistorial(
                pedidoId = pedidoId,
                estadoAnterior = pedido.estado,
                estadoNuevo = "En proceso",
                observaciones = "Asignado a ${usuario?.nombre ?: "repartidor"}"
            )
        }
    }

    fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: String, observaciones: String = "") {
        val index = pedidos.indexOfFirst { it.id == pedidoId }
        if (index != -1) {
            val pedido = pedidos[index]
            val estadoAnterior = pedido.estado

            pedidos[index] = pedido.copy(
                estado = nuevoEstado,
                fechaEntrega = if (nuevoEstado == "Entregado")
                    obtenerFechaActual()
                else pedido.fechaEntrega
            )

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

            if (nuevoEstado == "Entregado" && pedido.repartidorId != null) {
                val repartidorIndex = repartidores.indexOfFirst {
                    it.id == pedido.repartidorId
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

    private fun registrarHistorial(
        pedidoId: Int,
        estadoAnterior: String,
        estadoNuevo: String,
        observaciones: String
    ) {
        val nuevoHistorial = PedidoHistorial(
            id = obtenerNuevoId(historialPedidos),
            pedidoId = pedidoId,
            estadoAnterior = estadoAnterior,
            estadoNuevo = estadoNuevo,
            fechaCambio = obtenerFechaActual(),
            observaciones = observaciones
        )
        historialPedidos.add(nuevoHistorial)
    }

    fun obtenerDetallesPedido(pedidoId: Int): List<DetallePedido> {
        return detallesPedidos.filter { it.pedidoId == pedidoId }
    }

    fun obtenerHistorialPedido(pedidoId: Int): List<PedidoHistorial> {
        return historialPedidos.filter { it.pedidoId == pedidoId }
            .sortedBy { it.fechaCambio }
    }

    // ===== DIRECCIONES =====

    fun obtenerDireccionesUsuario(usuarioId: Int): List<Direccion> {
        return direcciones.filter { it.usuarioId == usuarioId }
    }

    fun obtenerDireccion(direccionId: Int): Direccion? {
        return direcciones.find { it.id == direccionId }
    }

    fun agregarDireccion(direccion: Direccion) {
        // Si es la primera dirección, marcarla como principal
        val esPrimera = direcciones.none { it.usuarioId == direccion.usuarioId }

        val nuevaDireccion = direccion.copy(
            id = obtenerNuevoId(direcciones),
            esPrincipal = if (esPrimera) true else direccion.esPrincipal
        )

        // Si se marca como principal, desmarcar las demás
        if (nuevaDireccion.esPrincipal) {
            direcciones.forEachIndexed { index, d ->
                if (d.usuarioId == nuevaDireccion.usuarioId && d.esPrincipal) {
                    direcciones[index] = d.copy(esPrincipal = false)
                }
            }
        }

        direcciones.add(nuevaDireccion)
    }

    fun actualizarDireccion(direccion: Direccion): Boolean {
        val index = direcciones.indexOfFirst { it.id == direccion.id }
        return if (index != -1) {
            // Si se marca como principal, desmarcar las demás
            if (direccion.esPrincipal) {
                direcciones.forEachIndexed { i, d ->
                    if (d.usuarioId == direccion.usuarioId && d.id != direccion.id && d.esPrincipal) {
                        direcciones[i] = d.copy(esPrincipal = false)
                    }
                }
            }
            direcciones[index] = direccion
            true
        } else false
    }

    fun eliminarDireccion(direccionId: Int): Boolean {
        val index = direcciones.indexOfFirst { it.id == direccionId }
        return if (index != -1) {
            val direccion = direcciones[index]
            direcciones.removeAt(index)

            // Si era principal, marcar otra como principal
            if (direccion.esPrincipal) {
                val primera = direcciones.firstOrNull { it.usuarioId == direccion.usuarioId }
                primera?.let {
                    val idx = direcciones.indexOf(it)
                    if (idx != -1) {
                        direcciones[idx] = it.copy(esPrincipal = true)
                    }
                }
            }
            true
        } else false
    }

    fun marcarDireccionPrincipal(direccionId: Int, usuarioId: Int): Boolean {
        // Desmarcar todas las direcciones del usuario
        direcciones.forEachIndexed { index, direccion ->
            if (direccion.usuarioId == usuarioId && direccion.esPrincipal) {
                direcciones[index] = direccion.copy(esPrincipal = false)
            }
        }

        // Marcar la seleccionada como principal
        val index = direcciones.indexOfFirst { it.id == direccionId }
        return if (index != -1) {
            direcciones[index] = direcciones[index].copy(esPrincipal = true)
            true
        } else false
    }

    // ===== USUARIOS =====

    fun actualizarUsuario(usuario: Usuario): Boolean {
        val index = usuarios.indexOfFirst { it.id == usuario.id }
        return if (index != -1) {
            usuarios[index] = usuario
            if (usuarioActual?.id == usuario.id) {
                usuarioActual = usuario
            }
            true
        } else false
    }

    fun obtenerNombreRepartidor(usuarioId: Int): String {
        return usuarios.find { it.id == usuarioId }?.nombre ?: "Desconocido"
    }
}