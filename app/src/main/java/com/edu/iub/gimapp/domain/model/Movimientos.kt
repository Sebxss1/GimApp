package com.edu.iub.gimapp.domain.model

import java.math.BigDecimal

data class FiltrosMovimientos(
    val tipo: String? = null,
    val productoId: Int? = null,
    val bodegaId: Int? = null,
    val desde: String = "",
    val hasta: String = "",
)

data class RegistroMovimiento(
    val id: Int, val productoId: Int, val bodegaId: Int, val tipo: String,
    val cantidad: BigDecimal, val saldoBodega: BigDecimal, val saldoTotal: BigDecimal,
    val fecha: String, val usuarioId: Int, val documentoTipo: String?, val documentoId: Int?,
    val observacion: String?,
)

data class Kardex(
    val productoId: Int,
    val sku: String,
    val nombre: String,
    val bodegaId: Int?,
    val saldoInicial: BigDecimal,
    val movimientos: List<RegistroMovimiento>,
    val saldoFinal: BigDecimal,
)

data class Traslado(
    val id: Int, val productoId: Int, val bodegaOrigenId: Int, val bodegaDestinoId: Int,
    val cantidad: BigDecimal, val fecha: String, val observacion: String?,
)

data class Conteo(
    val id: Int, val bodegaId: Int, val usuarioId: Int, val fecha: String, val estado: String,
    val aprobadoPor: Int?, val aprobadoEn: String?, val motivoAjuste: String?,
    val lineas: List<LineaConteo>?,
)

data class LineaConteo(
    val id: Int, val productoId: Int, val productoNombre: String,
    val cantidadSistema: BigDecimal, val cantidadContada: BigDecimal, val diferencia: BigDecimal,
)

data class RegistroAuditoria(
    val id: Int, val usuarioId: Int?, val accion: String, val detalle: String, val fecha: String,
)

data class DatosTraslado(
    val productoId: Int, val bodegaOrigenId: Int, val bodegaDestinoId: Int,
    val cantidad: BigDecimal, val observacion: String?,
)

data class DatosConteo(val bodegaId: Int, val lineas: List<DatosLineaConteo>)
data class DatosLineaConteo(val productoId: Int, val cantidadContada: BigDecimal)
