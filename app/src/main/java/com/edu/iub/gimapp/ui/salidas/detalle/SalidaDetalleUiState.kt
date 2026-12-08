package com.edu.iub.gimapp.ui.salidas.detalle

import com.edu.iub.gimapp.domain.model.DetalleSalida

data class SalidaDetalleUiState(
    val detalle: DetalleSalida? = null,
    val nombreBodega: String? = null,
    val cargando: Boolean = true,
    val anulando: Boolean = false,
    val cambioPendiente: Boolean = false,
    val error: String? = null,
)
