package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.PanelApi
import com.edu.iub.gimapp.data.remote.ReporteApi
import com.edu.iub.gimapp.domain.model.AgrupacionExistencias
import com.edu.iub.gimapp.domain.model.PeriodoReporte
import com.edu.iub.gimapp.domain.repository.ReportesRepository
import javax.inject.Inject

class ReportesRepositoryImpl @Inject constructor(
    private val api: ReporteApi,
    private val panelApi: PanelApi,
    private val solicitudes: Solicitudes,
) : ReportesRepository {
    override suspend fun existencias(agrupacion: AgrupacionExistencias) =
        solicitudes.ejecutar { api.existencias(agrupacion.codigo) }

    override suspend fun movimientos(periodo: PeriodoReporte) = solicitudes.ejecutar {
        api.movimientos(periodo.desde.ifBlank { null }, periodo.hasta.ifBlank { null })
    }

    override suspend fun rotacion(periodo: PeriodoReporte) = solicitudes.ejecutar {
        api.rotacion(periodo.desde.ifBlank { null }, periodo.hasta.ifBlank { null }, limite = 10)
    }

    override suspend fun alertas(desplazamiento: Int) = solicitudes.ejecutar {
        panelApi.alertas(ReportesRepository.PAGINA, desplazamiento).map { it.modelo() }
    }
}
