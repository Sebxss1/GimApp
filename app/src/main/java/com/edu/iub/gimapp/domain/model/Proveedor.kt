package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

data class Proveedor(
    val id: Int,
    val nombre: String,
    val nit: String,
    val contacto: String?,
    val telefono: String?,
    val correo: String?,
    val activo: Boolean,
)

data class ProductoProveedor(
    val productoId: Int,
    val productoSku: String,
    val productoNombre: String,
    val costoReferencia: BigDecimal,
)

data class DetalleProveedor(val proveedor: Proveedor, val productos: List<ProductoProveedor>)

data class CompraProveedor(
    val id: Int,
    val fecha: String,
    val documento: String?,
    val estado: String,
    val total: BigDecimal,
)

data class DatosProveedor(
    val nombre: String,
    val nit: String,
    val contacto: String,
    val telefono: String,
    val correo: String,
    val activo: Boolean?,
)
