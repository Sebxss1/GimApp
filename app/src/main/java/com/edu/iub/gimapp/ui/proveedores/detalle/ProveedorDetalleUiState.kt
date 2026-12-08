package com.edu.iub.gimapp.ui.proveedores.detalle

import com.edu.iub.gimapp.domain.model.CompraProveedor
import com.edu.iub.gimapp.domain.model.DetalleProveedor
import com.edu.iub.gimapp.domain.model.Producto

data class AsociacionUiState(
    val buscar: String = "",
    val opciones: List<Producto> = emptyList(),
    val productoId: Int? = null,
    val productoNombre: String = "",
    val costo: String = "0",
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val hayMas: Boolean = false,
    val errorBusqueda: String? = null,
    val error: String? = null,
)

data class ProveedorDetalleUiState(
    val detalle: DetalleProveedor? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val compras: List<CompraProveedor> = emptyList(),
    val cargandoCompras: Boolean = true,
    val hayMasCompras: Boolean = false,
    val errorCompras: String? = null,
    val asociacion: AsociacionUiState? = null,
)
