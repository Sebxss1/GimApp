package com.edu.iub.gimapp.ui.productos.detalle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ProductoDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val inventario: InventarioRepository,
) : ViewModel() {
    private val id = checkNotNull(savedStateHandle.get<Int>("productoId"))
    var estado by mutableStateOf(ProductoDetalleUiState())
        private set
    private var carga: Job? = null
    private var revisionCargada: Int? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true) return
        estado = ProductoDetalleUiState()
        carga = viewModelScope.launch {
            estado = try {
                ProductoDetalleUiState(cargando = false, detalle = inventario.producto(id))
            } catch (error: ErrorGim) {
                ProductoDetalleUiState(cargando = false, error = error.message)
            }
        }
    }
}
