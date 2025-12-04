package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Pedido
import myProyects.purificapp.data.models.DetallePedido
import myProyects.purificapp.data.models.PedidoHistorial
import myProyects.purificapp.data.remote.CrearPedidoRequest
import myProyects.purificapp.data.remote.RetrofitClient

class PedidoRepository {

    private val apiService = RetrofitClient.apiService

    // ========== CREAR PEDIDOS ==========

    suspend fun crearPedido(pedido: Pedido, detalles: List<DetallePedido>): Int {
        return try {
            // Convertir al formato que espera la API
            val detalle = detalles.firstOrNull() ?: return 0

            val request = CrearPedidoRequest(
                clienteId = pedido.clienteId,
                purificadoraId = pedido.purificadoraId,
                direccionId = pedido.direccionId,
                productoId = detalle.productoId,
                cantidad = detalle.cantidad,
                referenciasAdicionales = pedido.referenciasAdicionales
            )

            val response = apiService.createPedido(request)
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.id
            } else {
                0
            }
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    // ========== CONSULTAR PEDIDOS ==========

    suspend fun obtenerPedidosCliente(clienteId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosCliente(clienteId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obtenerPedidosPendientes(purificadoraId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosPendientes(purificadoraId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obtenerPedidosRepartidor(repartidorId: Int): List<Pedido> {
        return try {
            val response = apiService.getPedidosRepartidor(repartidorId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obtenerPedidosActivosRepartidor(usuarioId: Int): List<Pedido> {
        // Usa el mismo endpoint que obtenerPedidosRepartidor
        return obtenerPedidosRepartidor(usuarioId)
    }

    suspend fun obtenerPedido(pedidoId: Int): Pedido? {
        return try {
            val response = apiService.getPedido(pedidoId)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ========== DETALLES DE PEDIDO ==========

    suspend fun obtenerDetallesPedido(pedidoId: Int): List<DetallePedido> {
        return try {
            val response = apiService.getDetallesPedido(pedidoId)
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // ========== HISTORIAL ==========

    suspend fun obtenerHistorialPedido(pedidoId: Int): List<PedidoHistorial> {
        // El backend no tiene endpoint de historial todavía
        // Por ahora devuelve lista vacía
        // TODO: Agregar endpoint en backend si es necesario
        return emptyList()
    }

    // ========== ACTUALIZAR ESTADO ==========

    suspend fun asignarRepartidor(pedidoId: Int, repartidorId: Int) {
        try {
            val body = mapOf("repartidorId" to repartidorId)
            apiService.asignarRepartidor(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun actualizarEstadoPedido(
        pedidoId: Int,
        nuevoEstado: String,
        observaciones: String = ""
    ) {
        try {
            val body = mapOf(
                "estado" to nuevoEstado,
                "observaciones" to observaciones
            )
            apiService.actualizarEstadoPedido(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun marcarComoEntregado(pedidoId: Int, observaciones: String = "") {
        try {
            val body = mapOf("observaciones" to observaciones)
            apiService.marcarComoEntregado(pedidoId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun cancelarPedido(pedidoId: Int, motivo: String): Result<String> {
        return try {
            val body = mapOf("motivo" to motivo)
            val response = apiService.cancelarPedido(pedidoId, body)

            if (response.isSuccessful) {
                val result = response.body()
                if (result?.get("success") == "true") {  // Cambio aquí
                    Result.success(result["message"] as? String ?: "Pedido cancelado exitosamente")
                } else {
                    Result.failure(Exception(result?.get("error") as? String ?: "Error al cancelar"))
                }
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ========== ESTADÍSTICAS ==========

    suspend fun obtenerTotalGastado(clienteId: Int): Double {
        return try {
            val pedidos = obtenerPedidosCliente(clienteId)
            pedidos.filter { it.estado == "Entregado" }.sumOf { it.total }
        } catch (e: Exception) {
            0.0
        }
    }

    suspend fun obtenerTotalPedidos(clienteId: Int): Int {
        return try {
            val pedidos = obtenerPedidosCliente(clienteId)
            pedidos.size
        } catch (e: Exception) {
            0
        }
    }
}