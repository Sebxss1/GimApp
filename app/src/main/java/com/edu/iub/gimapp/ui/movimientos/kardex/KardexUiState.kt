package com.edu.iub.gimapp.ui.movimientos.kardex

import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.Kardex
import com.edu.iub.gimapp.domain.model.RegistroCatalogo

data class KardexUiState(
    val filtros: FiltrosMovimientos = FiltrosMovimientos(),
    val kardex: Kardex? = null,
    val bodegas: List<RegistroCatalogo> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val errorFiltros: String? = null,
    val errorBodegas: String? = null,
)
