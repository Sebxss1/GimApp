package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

enum class AgrupacionExistencias(val codigo: String, val etiqueta: String) {
    CATEGORIA("categoria", "Categoría"), BODEGA("bodega", "Bodega"),
}

data class PeriodoReporte(val desde: String = "", val hasta: String = "")

data class ReporteExistencias(val grupos: List<GrupoExistencias>, val totalGeneral: BigDecimal)
data class GrupoExistencias(
    val id: Int, val nombre: String, val valor: BigDecimal, val productos: List<ItemExistencia>,
)

data class ItemExistencia(
    val productoId: Int, val sku: String, val nombre: String,
    val cantidad: BigDecimal, val costoPromedio: BigDecimal, val valor: BigDecimal,
)

data class TotalesMovimiento(
    val movimientos: Int,
    val cantidadTotal: BigDecimal,
    val valorTotal: BigDecimal
)

data class ReporteMovimientos(
    val entradas: TotalesMovimiento, val salidas: TotalesMovimiento,
    val traslados: TotalesMovimiento, val ajustes: TotalesMovimiento,
)

data class ReporteRotacion(
    val mayorRotacion: List<ItemRotacion>,
    val menorRotacion: List<ItemRotacion>
)

data class ItemRotacion(
    val productoId: Int,
    val sku: String,
    val nombre: String,
    val cantidadDespachada: BigDecimal
)
