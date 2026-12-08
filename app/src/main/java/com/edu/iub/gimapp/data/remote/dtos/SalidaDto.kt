package com.edu.iub.gimapp.data.remote.dtos

import com.edu.iub.gimapp.domain.model.DetalleSalida
import com.edu.iub.gimapp.domain.model.LineaSalida
import com.edu.iub.gimapp.domain.model.Salida
import java.math.BigDecimal

data class SalidaDto(
    val id: Int, val bodegaId: Int, val fecha: String, val motivo: String,
    val documento: String?, val estado: String, val total: BigDecimal,
    val motivoAnulacion: String?, val lineas: List<LineaSalidaDto>?,
) {
    fun modelo() = Salida(id, bodegaId, fecha, motivo, documento, estado, total, motivoAnulacion)
    fun detalle() = DetalleSalida(modelo(), lineas.orEmpty().map { it.modelo() })
}

data class LineaSalidaDto(
    val id: Int, val productoId: Int, val productoNombre: String,
    val cantidad: BigDecimal, val costoUnitario: BigDecimal,
) {
    fun modelo() = LineaSalida(id, productoId, productoNombre, cantidad, costoUnitario)
}
