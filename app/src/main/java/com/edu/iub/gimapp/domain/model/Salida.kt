package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

enum class MotivoSalida(val codigo: String, val titulo: String) {
    VENTA("venta", "Venta"),
    CONSUMO("consumo", "Consumo"),
    MERMA("merma", "Merma"),
    DEVOLUCION("devolucion_proveedor", "Devolución al proveedor");

    companion object {
        fun titulo(codigo: String): String =
            entries.firstOrNull { it.codigo == codigo }?.titulo ?: codigo
    }
}

data class Salida(
    val id: Int, val bodegaId: Int, val fecha: String, val motivo: String,
    val documento: String?, val estado: String, val total: BigDecimal, val motivoAnulacion: String?,
) {
    val titulo: String get() = documento?.takeIf { it.isNotBlank() } ?: "Salida #$id"
}

data class LineaSalida(
    val id: Int, val productoId: Int, val productoNombre: String, val cantidad: BigDecimal,
    val costoUnitario: BigDecimal,
)

data class DetalleSalida(val salida: Salida, val lineas: List<LineaSalida>)

data class DatosLineaSalida(val productoId: Int, val cantidad: BigDecimal)

data class DatosSalida(
    val bodegaId: Int,
    val motivo: MotivoSalida,
    val documento: String?,
    val lineas: List<DatosLineaSalida>,
)

data class FiltrosSalida(
    val desde: String = "", val hasta: String = "", val bodegaId: Int? = null,
    val motivo: MotivoSalida? = null, val estado: String? = null,
)
