package com.edu.iub.gimapp.ui.entradas.listado

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.FiltrosEntrada
import com.edu.iub.gimapp.domain.repository.EntradaRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class EntradasViewModel @Inject constructor(private val entradas: EntradaRepository) : ViewModel() {
    var estado by mutableStateOf(EntradasUiState())
        private set
    private var aplicados = FiltrosEntrada()
    private var revisionCargada: Int? = null
    private var carga: Job? = null
    private var cargaReferencias: Job? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
        cargarReferencias()
    }

    fun cargarReferencias() {
        if (cargaReferencias?.isActive == true) return
        cargaReferencias = viewModelScope.launch {
            estado = estado.copy(errorReferencias = null)
            try {
                val referencias = entradas.referencias()
                estado = estado.copy(referencias = referencias)
            } catch (error: ErrorGim) {
                estado = estado.copy(errorReferencias = error.message)
            }
        }
    }

    fun cambiar(filtros: FiltrosEntrada) {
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
            filtros.desde.isNotEmpty() && desde == null || filtros.hasta.isNotEmpty() && hasta == null ->
                "Usa fechas válidas con formato AAAA-MM-DD."

            desde != null && hasta != null && desde.isAfter(hasta) -> "La fecha inicial debe ser anterior o igual a la final."
            else -> null
        }
        if (error != null) {
            estado = estado.copy(errorFiltros = error)
            return
        }
        aplicados = filtros
        cargar()
    }

    fun limpiar() {
        cambiar(FiltrosEntrada()); aplicar()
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
        val filtros = aplicados
        estado = estado.copy(registros = anteriores, cargando = true, hayMas = false, error = null)
        carga = viewModelScope.launch {
            try {
                val pagina = entradas.listar(filtros, anteriores.size)
                estado = estado.copy(
                    registros = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == EntradaRepository.TAMANO_PAGINA
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
