package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

enum class TipoCatalogo(val ruta: String, val titulo: String) {
    CATEGORIA("categorias", "Categorías"),
    UNIDAD("unidades", "Unidades"),
    BODEGA("bodegas", "Bodegas"),
}

data class RegistroCatalogo(
    val id: Int,
    val nombre: String,
    val activo: Boolean,
    val abreviatura: String?,
    val ubicacion: String?,
)

data class DatosCatalogo(
    val nombre: String,
    val activo: Boolean?,
    val abreviatura: String?,
    val ubicacion: String?,
)

data class ExistenciaBodega(
    val productoId: Int,
    val sku: String,
    val nombre: String,
    val cantidad: BigDecimal,
)
