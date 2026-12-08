package com.edu.iub.gimapp.ui.movimientos.conteo

import com.edu.iub.gimapp.domain.model.Conteo

data class ConteoUiState(
    val conteo: Conteo? = null, val bodega: String? = null, val cargando: Boolean = true,
    val operando: Boolean = false, val cambio: Boolean = false, val error: String? = null,
)
