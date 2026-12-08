package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

data class Usuario(val id: Int, val nombre: String, val correo: String, val rol: String)
data class Producto(
    val id: Int,
    val sku: String,
    val nombre: String,
    val descripcion: String?,
    val stockTotal: BigDecimal,
    val stockMinimo: BigDecimal,
    val costoPromedio: BigDecimal,
    val precioVenta: BigDecimal,
    val activo: Boolean,
    val categoriaId: Int,
    val unidadId: Int,
)

data class OpcionCatalogo(val id: Int, val nombre: String, val activo: Boolean)
data class CatalogosProducto(
    val categorias: List<OpcionCatalogo>,
    val unidades: List<OpcionCatalogo>
)

data class DatosProducto(
    val sku: String,
    val nombre: String,
    val descripcion: String,
    val categoriaId: Int,
    val unidadId: Int,
    val precioVenta: BigDecimal,
    val stockMinimo: BigDecimal,
    val activo: Boolean?,
)

data class Existencia(val bodegaId: Int, val bodegaNombre: String, val cantidad: BigDecimal)
data class DetalleProducto(val producto: Producto, val existencias: List<Existencia>)
data class Movimiento(val id: Int, val tipo: String, val cantidad: BigDecimal, val fecha: String)
data class Alerta(
    val productoId: Int,
    val nombre: String,
    val stockTotal: BigDecimal,
    val stockMinimo: BigDecimal
)

data class Panel(
    val productosActivos: Int,
    val valorInventario: BigDecimal,
    val productosBajoMinimo: Int,
    val movimientosHoy: Int,
    val ultimosMovimientos: List<Movimiento>,
    val alertas: List<Alerta>,
)
