package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

data class Entrada(
    val id: Int,
    val proveedorId: Int,
    val bodegaId: Int,
    val fecha: String,
    val documento: String?,
    val estado: String,
    val total: BigDecimal,
    val motivoAnulacion: String?,
) {
    val titulo: String get() = documento?.takeIf { it.isNotBlank() } ?: "Entrada #$id"
}

data class LineaEntrada(
    val id: Int,
    val productoId: Int,
    val productoNombre: String,
    val cantidad: BigDecimal,
    val costoUnitario: BigDecimal,
)

data class DetalleEntrada(val entrada: Entrada, val lineas: List<LineaEntrada>)

data class DatosLineaEntrada(
    val productoId: Int,
    val cantidad: BigDecimal,
    val costoUnitario: BigDecimal
)

data class DatosEntrada(
    val proveedorId: Int,
    val bodegaId: Int,
    val documento: String?,
    val lineas: List<DatosLineaEntrada>,
    val confirmar: Boolean,
)

data class FiltrosEntrada(
    val desde: String = "",
    val hasta: String = "",
    val proveedorId: Int? = null,
    val bodegaId: Int? = null,
    val estado: String? = null,
)

data class ReferenciasEntrada(
    val proveedores: List<Proveedor> = emptyList(),
    val bodegas: List<RegistroCatalogo> = emptyList(),
)
