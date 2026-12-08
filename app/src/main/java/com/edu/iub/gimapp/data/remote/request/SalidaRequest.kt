package com.edu.iub.gimapp.data.remote.request

import com.edu.iub.gimapp.domain.model.DatosSalida
import java.math.BigDecimal

data class SalidaRequest(
    val bodegaId: Int,
    val motivo: String,
    val documento: String?,
    val lineas: List<LineaSalidaRequest>,
) {
    constructor(datos: DatosSalida) : this(
        datos.bodegaId, datos.motivo.codigo, datos.documento,
        datos.lineas.map { LineaSalidaRequest(it.productoId, it.cantidad) },
    )
}

data class LineaSalidaRequest(val productoId: Int, val cantidad: BigDecimal)
