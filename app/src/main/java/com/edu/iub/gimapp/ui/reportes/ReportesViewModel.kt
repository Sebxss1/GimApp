package com.edu.iub.gimapp.ui.reportes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.AgrupacionExistencias
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.PeriodoReporte
import com.edu.iub.gimapp.domain.model.ReporteExistencias
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.ReportesRepository
import com.edu.iub.gimapp.ui.movimientos.validarFechas
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ReportesViewModel @Inject constructor(
    handle: SavedStateHandle, private val reportes: ReportesRepository,
) : ViewModel() {
    private val inicial =
        if (handle.get<Boolean>("alertas") == true) SeccionReportes.ALERTAS else SeccionReportes.EXISTENCIAS
    var estado by mutableStateOf(ReportesUiState(seccion = inicial))
        private set
    private var carga: Job? = null
    private var revisionCargada: Int? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
    }

    fun seccion(valor: SeccionReportes) {
        if (estado.seccion == valor) return
        estado = estado.copy(seccion = valor)
        cargar()
    }

    fun agrupar(valor: AgrupacionExistencias) {
        if (estado.agrupacion == valor) return
        estado = estado.copy(agrupacion = valor)
        cargar()
    }

    fun cambiarPeriodo(valor: PeriodoReporte) {
        estado = estado.copy(periodo = valor, errorPeriodo = null)
    }

    fun aplicar() {
        val periodo = estado.periodo
        val error = FiltrosMovimientos(desde = periodo.desde, hasta = periodo.hasta).validarFechas()
        if (error != null) {
            estado = estado.copy(errorPeriodo = error)
            return
        }
        estado = estado.copy(periodoAplicado = periodo, errorPeriodo = null)
        cargar()
    }

    fun limpiar() {
        cambiarPeriodo(PeriodoReporte()); aplicar()
    }

    fun masAlertas() {
        if (estado.hayMasAlertas && !estado.cargando) cargar(anexar = true)
    }

    fun reintentar() =
        cargar(anexar = estado.seccion == SeccionReportes.ALERTAS && estado.alertas.isNotEmpty())

    private fun cargar(anexar: Boolean = false) {
        carga?.cancel()
        val anteriores = if (anexar) estado.alertas else emptyList()
        val seccion = estado.seccion
        val agrupacion = estado.agrupacion
        val periodo = estado.periodoAplicado
        estado = estado.copy(
            existencias = null, movimientos = null, rotacion = null, alertas = anteriores,
            hayMasAlertas = false, cargando = true, error = null
        )
        carga = viewModelScope.launch {
            try {
                when (seccion) {
                    SeccionReportes.EXISTENCIAS -> {
                        val respuesta = reportes.existencias(agrupacion)
                        estado =
                            estado.copy(existencias = agruparProductos(respuesta), cargando = false)
                    }

                    SeccionReportes.MOVIMIENTOS -> {
                        val respuesta = reportes.movimientos(periodo)
                        estado = estado.copy(movimientos = respuesta, cargando = false)
                    }

                    SeccionReportes.ROTACION -> {
                        val respuesta = reportes.rotacion(periodo)
                        estado = estado.copy(rotacion = respuesta, cargando = false)
                    }

                    SeccionReportes.ALERTAS -> {
                        val pagina = reportes.alertas(anteriores.size)
                        estado = estado.copy(
                            alertas = anteriores + pagina, cargando = false,
                            hayMasAlertas = pagina.size == ReportesRepository.PAGINA
                        )
                    }
                }
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    private fun agruparProductos(reporte: ReporteExistencias) = reporte.copy(
        grupos = reporte.grupos.map { grupo ->
            grupo.copy(productos = grupo.productos.groupBy { it.productoId }.values.map { filas ->
                filas.first()
                    .copy(cantidad = filas.sumOf { it.cantidad }, valor = filas.sumOf { it.valor })
            })
        }.sortedByDescending { it.valor },
    )
}
