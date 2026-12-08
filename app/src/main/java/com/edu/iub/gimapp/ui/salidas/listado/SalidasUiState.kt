package com.edu.iub.gimapp.ui.salidas.listado

import com.edu.iub.gimapp.domain.model.FiltrosSalida
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.Salida

data class SalidasUiState(
    val filtros: FiltrosSalida = FiltrosSalida(),
    val bodegas: List<RegistroCatalogo> = emptyList(),
    val registros: List<Salida> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
    val errorBodegas: String? = null,
    val errorFiltros: String? = null,
)
