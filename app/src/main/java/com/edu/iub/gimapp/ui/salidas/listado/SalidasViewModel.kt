package com.edu.iub.gimapp.ui.salidas.listado

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.FiltrosSalida
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.SalidaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class SalidasViewModel @Inject constructor(
    private val salidas: SalidaRepository, private val catalogos: CatalogoRepository,
) : ViewModel() {
    var estado by mutableStateOf(SalidasUiState())
        private set
    private var filtrosAplicados = FiltrosSalida()
    private var revisionCargada: Int? = null
    private var carga: Job? = null
    private var cargaBodegas: Job? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
        cargarBodegas()
    }

    fun cargarBodegas() {
        if (cargaBodegas?.isActive == true) return
        estado = estado.copy(errorBodegas = null)
        cargaBodegas = viewModelScope.launch {
            try {
                val bodegas = catalogos.listar(TipoCatalogo.BODEGA)
                estado = estado.copy(bodegas = bodegas)
            } catch (error: ErrorGim) {
                estado = estado.copy(errorBodegas = error.message)
            }
        }
    }

    fun cambiar(filtros: FiltrosSalida) {
        estado = estado.copy(filtros = filtros, errorFiltros = null)
    }

    fun aplicar() {
        val filtros = estado.filtros.copy(
            desde = estado.filtros.desde.trim(),
            hasta = estado.filtros.hasta.trim()
        )
        val desde = fecha(filtros.desde)
        val hasta = fecha(filtros.hasta)
        val error = when {
            (filtros.desde.isNotEmpty() && desde == null) || (filtros.hasta.isNotEmpty() && hasta == null) ->
                "Usa fechas válidas con formato AAAA-MM-DD."

            desde != null && hasta != null && desde.isAfter(hasta) -> "La fecha inicial debe ser anterior o igual a la final."
            else -> null
        }
        if (error != null) {
            estado = estado.copy(errorFiltros = error)
            return
        }
        filtrosAplicados = filtros
        cargar()
    }

    fun limpiar() {
        cambiar(FiltrosSalida()); aplicar()
    }

    fun mas() {
        if (estado.hayMas && !estado.cargando) cargar(anexar = true)
    }

    fun reintentar() = cargar(anexar = estado.registros.isNotEmpty())

    private fun fecha(texto: String): LocalDate? =
        runCatching { LocalDate.parse(texto) }.getOrNull()

    private fun cargar(anexar: Boolean = false) {
        carga?.cancel()
        val anteriores = if (anexar) estado.registros else emptyList()
        val filtros = filtrosAplicados
        estado = estado.copy(registros = anteriores, cargando = true, hayMas = false, error = null)
        carga = viewModelScope.launch {
            try {
                val pagina = salidas.listar(filtros, anteriores.size)
                estado = estado.copy(
                    registros = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == SalidaRepository.TAMANO_PAGINA
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
