package com.edu.iub.gimapp.data.remote.request

import com.edu.iub.gimapp.domain.model.DatosProveedor
import java.math.BigDecimal

data class ProveedorRequest(
    val nombre: String,
    val nit: String,
    val contacto: String,
    val telefono: String,
    val correo: String,
    val activo: Boolean?,
) {
    constructor(datos: DatosProveedor) : this(
        datos.nombre, datos.nit, datos.contacto, datos.telefono, datos.correo, datos.activo,
    )
}

data class AsociarProductoRequest(val productoId: Int, val costoReferencia: BigDecimal)
