package com.edu.iub.gimapp.ui.productos.detalle

import com.edu.iub.gimapp.domain.model.DetalleProducto

data class ProductoDetalleUiState(
    val cargando: Boolean = true,
    val detalle: DetalleProducto? = null,
    val error: String? = null,
)
