package com.edu.iub.gimapp.data.remote.request

import com.edu.iub.gimapp.domain.model.DatosProducto
import java.math.BigDecimal

data class ProductoRequest(
    val sku: String,
    val nombre: String,
    val descripcion: String,
    val categoriaId: Int,
    val unidadId: Int,
    val precioVenta: BigDecimal,
    val stockMinimo: BigDecimal,
    val activo: Boolean?,
) {
    constructor(datos: DatosProducto) : this(
        datos.sku, datos.nombre, datos.descripcion, datos.categoriaId, datos.unidadId,
        datos.precioVenta, datos.stockMinimo, datos.activo,
    )
}
