package com.edu.iub.gimapp.ui.movimientos.kardex

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import com.edu.iub.gimapp.ui.movimientos.validarFechas
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class KardexViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repo: MovimientosRepository,
    private val catalogos: CatalogoRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("productoId"))
    var estado by mutableStateOf(KardexUiState())
        private set
    private var aplicados = FiltrosMovimientos()
    private var carga: Job? = null
    private var cargaBodegas: Job? = null

    init {
        cargar(); cargarBodegas()
    }

    fun cambiar(filtros: FiltrosMovimientos) {
        estado = estado.copy(filtros = filtros, errorFiltros = null)
    }

    fun limpiar() {
        cambiar(FiltrosMovimientos()); aplicar()
    }

    fun aplicar() {
        val error = estado.filtros.validarFechas()
        if (error != null) {
            estado = estado.copy(errorFiltros = error)
            return
        }
        aplicados = estado.filtros
        cargar()
    }

    fun cargar() {
        carga?.cancel()
        val filtros = aplicados
        estado = estado.copy(kardex = null, cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val kardex = repo.kardex(id, filtros)
                estado = estado.copy(kardex = kardex, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message, cargando = false)
            }
        }
    }

    fun cargarBodegas() {
        if (cargaBodegas?.isActive == true) return
        estado = estado.copy(errorBodegas = null)
        cargaBodegas = viewModelScope.launch {
            try {
                val bodegas = catalogos.listar(TipoCatalogo.BODEGA).filter { it.activo }
                estado = estado.copy(bodegas = bodegas)
            } catch (error: ErrorGim) {
                estado = estado.copy(errorBodegas = error.message)
            }
        }
    }
}
