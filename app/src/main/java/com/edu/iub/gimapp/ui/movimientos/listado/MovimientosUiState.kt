package com.edu.iub.gimapp.ui.movimientos.listado

import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.RegistroCatalogo

enum class SeccionMovimientos(val titulo: String) {
    HISTORIAL("Historial"), TRASLADOS("Traslados"), CONTEOS("Conteos"), AUDITORIA("Auditoría"),
}

data class FilaMovimiento(
    val id: Int, val titulo: String, val fecha: String, val descripcion: String,
    val detalle: String? = null, val productoId: Int? = null,
)

data class MovimientosUiState(
    val seccion: SeccionMovimientos = SeccionMovimientos.HISTORIAL,
    val filtros: FiltrosMovimientos = FiltrosMovimientos(),
    val bodegas: List<RegistroCatalogo> = emptyList(),
    val filas: List<FilaMovimiento> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
    val errorFiltros: String? = null,
    val errorBodegas: String? = null,
)
