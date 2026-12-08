package com.edu.iub.gimapp.ui.catalogos.existencias

import com.edu.iub.gimapp.domain.model.ExistenciaBodega

data class ExistenciasUiState(
    val cargando: Boolean = true,
    val registros: List<ExistenciaBodega> = emptyList(),
    val error: String? = null,
)
