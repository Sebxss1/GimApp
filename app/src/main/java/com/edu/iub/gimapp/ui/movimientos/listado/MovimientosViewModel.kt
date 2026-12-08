package com.edu.iub.gimapp.ui.movimientos.listado

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.movimientos.rotuloMovimiento
import com.edu.iub.gimapp.ui.movimientos.validarFechas
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class MovimientosViewModel @Inject constructor(
    private val repo: MovimientosRepository, private val catalogos: CatalogoRepository,
) : ViewModel() {
    var estado by mutableStateOf(MovimientosUiState())
        private set
    private var filtrosAplicados = FiltrosMovimientos()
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

    fun seccion(valor: SeccionMovimientos) {
        if (estado.seccion == valor) return
        estado = estado.copy(seccion = valor)
        cargar()
    }

    fun cambiar(filtros: FiltrosMovimientos) {
        estado = estado.copy(filtros = filtros, errorFiltros = null)
    }

    fun aplicar() {
        val error = estado.filtros.validarFechas()
        if (error != null) {
            estado = estado.copy(errorFiltros = error)
            return
        }
        filtrosAplicados = estado.filtros
        cargar()
    }

    fun limpiar() {
        cambiar(FiltrosMovimientos()); aplicar()
    }

    fun mas() {
        if (estado.hayMas && !estado.cargando) cargar(anexar = true)
    }

    fun reintentar() = cargar(anexar = estado.filas.isNotEmpty())

    private fun cargar(anexar: Boolean = false) {
        carga?.cancel()
        val anteriores = if (anexar) estado.filas else emptyList()
        val seccion = estado.seccion
        estado = estado.copy(filas = anteriores, cargando = true, hayMas = false, error = null)
        carga = viewModelScope.launch {
            try {
                val pagina = filas(seccion, anteriores.size)
                estado = estado.copy(
                    filas = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == MovimientosRepository.PAGINA
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    private suspend fun filas(seccion: SeccionMovimientos, offset: Int): List<FilaMovimiento> =
        when (seccion) {
            SeccionMovimientos.HISTORIAL -> repo.movimientos(filtrosAplicados, offset).map {
                FilaMovimiento(
                    it.id, it.tipo.rotuloMovimiento(), it.fecha,
                    "Producto #${it.productoId} · Bodega #${it.bodegaId} · ${it.cantidad.cantidad()}",
                    listOfNotNull(
                        it.documentoTipo?.let { tipo -> "${tipo.rotuloMovimiento()} #${it.documentoId}" },
                        it.observacion
                    ).joinToString(" · "), it.productoId
                )
            }

            SeccionMovimientos.TRASLADOS -> repo.traslados(offset).map {
                FilaMovimiento(
                    it.id,
                    "Traslado #${it.id}",
                    it.fecha,
                    "${it.cantidad.cantidad()} · Bodega #${it.bodegaOrigenId} → #${it.bodegaDestinoId}",
                    it.observacion,
                    it.productoId
                )
            }

            SeccionMovimientos.CONTEOS -> repo.conteos(offset).map {
                FilaMovimiento(
                    it.id, "Conteo #${it.id}", it.fecha,
                    "Bodega #${it.bodegaId} · ${it.estado.rotuloMovimiento()}", it.motivoAjuste
                )
            }

            SeccionMovimientos.AUDITORIA -> repo.auditoria(offset).map {
                FilaMovimiento(
                    it.id, it.accion.rotuloMovimiento(), it.fecha,
                    it.usuarioId?.let { usuario -> "Usuario #$usuario" } ?: "Sistema", it.detalle)
            }
        }
}
