package com.edu.iub.gimapp.ui.panel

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
import kotlinx.coroutines.launch

@HiltViewModel
class PanelViewModel @Inject constructor(private val inventario: InventarioRepository) :
    ViewModel() {
    var estado by mutableStateOf(PanelUiState())
        private set
    private var carga: Job? = null

    fun cargar() {
        if (carga?.isActive == true) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            estado = try {
                PanelUiState(cargando = false, panel = inventario.panel())
            } catch (error: ErrorGim) {
                estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
