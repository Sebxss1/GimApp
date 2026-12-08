package com.edu.iub.gimapp.ui.reportes

import com.edu.iub.gimapp.domain.model.AgrupacionExistencias
import com.edu.iub.gimapp.domain.model.Alerta
import com.edu.iub.gimapp.domain.model.PeriodoReporte
import com.edu.iub.gimapp.domain.model.ReporteExistencias
import com.edu.iub.gimapp.domain.model.ReporteMovimientos
import com.edu.iub.gimapp.domain.model.ReporteRotacion

enum class SeccionReportes(val etiqueta: String) {
    EXISTENCIAS("Existencias"), MOVIMIENTOS("Movimientos"), ROTACION("Rotación"), ALERTAS("Alertas"),
}

data class ReportesUiState(
    val seccion: SeccionReportes = SeccionReportes.EXISTENCIAS,
    val agrupacion: AgrupacionExistencias = AgrupacionExistencias.CATEGORIA,
    val periodo: PeriodoReporte = PeriodoReporte(),
    val periodoAplicado: PeriodoReporte = PeriodoReporte(),
    val existencias: ReporteExistencias? = null,
    val movimientos: ReporteMovimientos? = null,
    val rotacion: ReporteRotacion? = null,
    val alertas: List<Alerta> = emptyList(),
    val hayMasAlertas: Boolean = false,
    val cargando: Boolean = true,
    val error: String? = null,
    val errorPeriodo: String? = null,
)
