package com.edu.iub.gimapp.data.remote.dtos

import com.edu.iub.gimapp.domain.model.DetalleEntrada
import com.edu.iub.gimapp.domain.model.Entrada
import com.edu.iub.gimapp.domain.model.LineaEntrada
import java.math.BigDecimal

data class EntradaDto(
    val id: Int, val proveedorId: Int, val bodegaId: Int, val fecha: String,
    val documento: String?, val estado: String, val total: BigDecimal,
    val motivoAnulacion: String?, val lineas: List<LineaEntradaDto>?,
) {
    fun modelo() =
        Entrada(id, proveedorId, bodegaId, fecha, documento, estado, total, motivoAnulacion)

    fun detalle() = DetalleEntrada(modelo(), lineas.orEmpty().map { it.modelo() })
}

data class LineaEntradaDto(
    val id: Int, val productoId: Int, val productoNombre: String,
    val cantidad: BigDecimal, val costoUnitario: BigDecimal,
) {
    fun modelo() = LineaEntrada(id, productoId, productoNombre, cantidad, costoUnitario)
}
