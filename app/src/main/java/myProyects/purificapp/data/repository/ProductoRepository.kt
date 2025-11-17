package myProyects.purificapp.data.repository

import myProyects.purificapp.data.models.Producto
import myProyects.purificapp.data.remote.ProductoRequest
import myProyects.purificapp.data.remote.RetrofitClient

class ProductoRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun obtenerProductosPorPurificadora(purificadoraId: Int): List<Producto> {
        return try {
            val response = apiService.getProductosPorPurificadora(purificadoraId)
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

    suspend fun obtenerTodosLosProductosPorPurificadora(purificadoraId: Int): List<Producto> {
        return try {
            val response = apiService.getTodosLosProductos(purificadoraId)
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

    suspend fun obtenerProducto(productoId: Int): Producto? {
        return try {
            val response = apiService.getProducto(productoId)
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

    suspend fun crearProducto(producto: Producto): Int {
        return try {
            val request = ProductoRequest(
                purificadoraId = producto.purificadoraId,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                precio = producto.precio,
                stock = producto.stock
            )

            val response = apiService.createProducto(request)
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

    suspend fun actualizarProducto(producto: Producto): Boolean {
        return try {
            val request = ProductoRequest(
                purificadoraId = producto.purificadoraId,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                precio = producto.precio,
                stock = producto.stock
            )

            val response = apiService.updateProducto(producto.id, request)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun eliminarProducto(productoId: Int): Boolean {
        return try {
            val response = apiService.deleteProducto(productoId)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun cambiarEstadoProducto(productoId: Int, activo: Boolean): Boolean {
        return try {
            val body = mapOf("activo" to activo)
            val response = apiService.cambiarEstadoProducto(productoId, body)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun reducirStock(productoId: Int, cantidad: Int): Boolean {
        // Esto se maneja automáticamente en el backend al crear pedido
        return true
    }
}