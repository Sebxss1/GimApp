package com.edu.iub.gimapp.data.remote.dtos

import com.edu.iub.gimapp.domain.model.CompraProveedor
import com.edu.iub.gimapp.domain.model.DetalleProveedor
import com.edu.iub.gimapp.domain.model.ProductoProveedor
import com.edu.iub.gimapp.domain.model.Proveedor
import java.math.BigDecimal

data class ProveedorDto(
    val id: Int,
    val nombre: String,
    val nit: String,
    val contacto: String?,
    val telefono: String?,
    val correo: String?,
    val activo: Boolean,
    val productos: List<ProductoProveedorDto>?,
) {
    fun modelo() = Proveedor(id, nombre, nit, contacto, telefono, correo, activo)
    fun detalle() = DetalleProveedor(modelo(), productos.orEmpty().map { it.modelo() })
}

data class ProductoProveedorDto(
    val productoId: Int,
    val productoSku: String,
    val productoNombre: String,
    val costoReferencia: BigDecimal,
) {
    fun modelo() = ProductoProveedor(productoId, productoSku, productoNombre, costoReferencia)
}

data class CompraProveedorDto(
    val id: Int,
    val fecha: String,
    val documento: String?,
    val estado: String,
    val total: BigDecimal,
) {
    fun modelo() = CompraProveedor(id, fecha, documento, estado, total)
}
