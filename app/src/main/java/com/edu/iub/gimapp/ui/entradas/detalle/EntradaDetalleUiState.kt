package com.edu.iub.gimapp.ui.entradas.detalle

import com.edu.iub.gimapp.domain.model.DetalleEntrada
import com.edu.iub.gimapp.domain.model.ReferenciasEntrada

data class EntradaDetalleUiState(
    val detalle: DetalleEntrada? = null,
    val referencias: ReferenciasEntrada = ReferenciasEntrada(),
    val cargando: Boolean = true,
    val operando: Boolean = false,
    val cambioPendiente: Boolean = false,
    val error: String? = null,
)
