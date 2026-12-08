package com.edu.iub.gimapp.ui.catalogos.existencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ExistenciasViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogos: CatalogoRepository,
) : ViewModel() {
    private val id = checkNotNull(savedStateHandle.get<Int>("bodegaId"))
    var estado by mutableStateOf(ExistenciasUiState())
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true) return
        estado = ExistenciasUiState()
        carga = viewModelScope.launch {
            estado = try {
                ExistenciasUiState(cargando = false, registros = catalogos.existencias(id))
            } catch (error: ErrorGim) {
                ExistenciasUiState(cargando = false, error = error.message)
            }
        }
    }
}
