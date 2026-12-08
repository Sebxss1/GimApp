package com.edu.iub.gimapp.data.remote.request

import com.edu.iub.gimapp.domain.model.DatosEntrada
import java.math.BigDecimal

data class EntradaRequest(
    val proveedorId: Int, val bodegaId: Int, val documento: String?,
    val lineas: List<LineaEntradaRequest>, val confirmar: Boolean,
) {
    constructor(datos: DatosEntrada) : this(
        datos.proveedorId, datos.bodegaId, datos.documento,
        datos.lineas.map { LineaEntradaRequest(it.productoId, it.cantidad, it.costoUnitario) },
        datos.confirmar,
    )
}

data class LineaEntradaRequest(
    val productoId: Int,
    val cantidad: BigDecimal,
    val costoUnitario: BigDecimal
)

data class MotivoRequest(val motivo: String)
