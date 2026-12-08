package com.edu.iub.gimapp.ui.productos.listado

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class ProductosViewModel @Inject constructor(private val inventario: InventarioRepository) :
    ViewModel() {
    var estado by mutableStateOf(ProductosUiState())
        private set
    private var carga: Job? = null
    private var revisionCargada: Int? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
    }

    fun buscar(texto: String) {
        estado = estado.copy(buscar = texto)
        cargar(espera = 300)
    }

    fun filtrar(filtro: FiltroProductos) {
        estado = estado.copy(filtro = filtro)
        cargar()
    }

    fun mas() {
        if (estado.hayMas && !estado.cargando) cargar(anexar = true)
    }

    fun reintentar() = cargar(anexar = estado.productos.isNotEmpty())

    private fun cargar(anexar: Boolean = false, espera: Long = 0) {
        carga?.cancel()
        val productosAnteriores = if (anexar) estado.productos else emptyList()
        val desplazamiento = productosAnteriores.size
        val filtro = estado.filtro
        val texto = estado.buscar.trim()
        estado = estado.copy(
            productos = productosAnteriores,
            cargando = true,
            hayMas = false,
            error = null
        )
        carga = viewModelScope.launch {
            delay(espera)
            try {
                val pagina =
                    inventario.productos(texto, filtro.activo, filtro.bajoMinimo, desplazamiento)
                estado = estado.copy(
                    productos = productosAnteriores + pagina, cargando = false,
                    hayMas = pagina.size == InventarioRepository.TAMANO_PAGINA
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
