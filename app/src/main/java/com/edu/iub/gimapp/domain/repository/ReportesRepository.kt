package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.AgrupacionExistencias
import com.edu.iub.gimapp.domain.model.Alerta
import com.edu.iub.gimapp.domain.model.PeriodoReporte
import com.edu.iub.gimapp.domain.model.ReporteExistencias
import com.edu.iub.gimapp.domain.model.ReporteMovimientos
import com.edu.iub.gimapp.domain.model.ReporteRotacion

interface ReportesRepository {
    suspend fun existencias(agrupacion: AgrupacionExistencias): ReporteExistencias
    suspend fun movimientos(periodo: PeriodoReporte): ReporteMovimientos
    suspend fun rotacion(periodo: PeriodoReporte): ReporteRotacion
    suspend fun alertas(desplazamiento: Int): List<Alerta>

    companion object {
        const val PAGINA = 25
    }
}
