package com.edu.iub.gimapp.ui.proveedores.listado

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class ProveedoresViewModel @Inject constructor(private val proveedores: ProveedorRepository) :
    ViewModel() {
    var estado by mutableStateOf(ProveedoresUiState())
        private set
    private var revisionCargada: Int? = null
    private var carga: Job? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
    }

    fun buscar(texto: String) {
        estado = estado.copy(buscar = texto)
        cargar(espera = 300)
    }

    fun mas() {
        if (estado.hayMas && !estado.cargando) cargar(anexar = true)
    }

    fun reintentar() = cargar(anexar = estado.registros.isNotEmpty())

    private fun cargar(anexar: Boolean = false, espera: Long = 0) {
        carga?.cancel()
        val anteriores = if (anexar) estado.registros else emptyList()
        val buscar = estado.buscar.trim()
        estado = estado.copy(registros = anteriores, cargando = true, hayMas = false, error = null)
        carga = viewModelScope.launch {
            delay(espera)
            try {
                val pagina = proveedores.listar(buscar, anteriores.size)
                estado = estado.copy(
                    registros = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == ProveedorRepository.TAMANO_PAGINA,
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
