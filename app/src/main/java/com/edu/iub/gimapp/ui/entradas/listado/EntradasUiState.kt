package com.edu.iub.gimapp.ui.entradas.listado

import com.edu.iub.gimapp.domain.model.Entrada
import com.edu.iub.gimapp.domain.model.FiltrosEntrada
import com.edu.iub.gimapp.domain.model.ReferenciasEntrada

data class EntradasUiState(
    val filtros: FiltrosEntrada = FiltrosEntrada(),
    val referencias: ReferenciasEntrada = ReferenciasEntrada(),
    val registros: List<Entrada> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
    val errorReferencias: String? = null,
    val errorFiltros: String? = null,
)
