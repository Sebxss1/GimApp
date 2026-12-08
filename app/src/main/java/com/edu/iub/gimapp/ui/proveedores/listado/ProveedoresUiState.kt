package com.edu.iub.gimapp.ui.proveedores.listado

import com.edu.iub.gimapp.domain.model.Proveedor

data class ProveedoresUiState(
    val buscar: String = "",
    val registros: List<Proveedor> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
)
