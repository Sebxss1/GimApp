package com.edu.iub.gimapp.ui.productos.listado

import com.edu.iub.gimapp.domain.model.Producto

enum class FiltroProductos(val etiqueta: String, val activo: Boolean?, val bajoMinimo: Boolean) {
    TODOS("Todos", null, false),
    ACTIVOS("Activos", true, false),
    BAJO_MINIMO("Bajo mínimo", true, true),
}

data class ProductosUiState(
    val buscar: String = "",
    val filtro: FiltroProductos = FiltroProductos.TODOS,
    val productos: List<Producto> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
)
