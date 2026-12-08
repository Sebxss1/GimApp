package com.edu.iub.gimapp.ui.salidas.detalle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.SalidaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class SalidaDetalleViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val salidas: SalidaRepository,
    private val catalogos: CatalogoRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("salidaId"))
    var estado by mutableStateOf(SalidaDetalleUiState())
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true || estado.anulando) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            val detalle = try {
                salidas.detalle(id)
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
                return@launch
            }
            estado = estado.copy(detalle = detalle, cargando = false)
            try {
                val nombre = catalogos.listar(TipoCatalogo.BODEGA)
                    .firstOrNull { it.id == detalle.salida.bodegaId }?.nombre
                estado = estado.copy(nombreBodega = nombre)
            } catch (_: ErrorGim) {
                // El identificador de la bodega sigue disponible en el detalle.
            }
        }
    }

    fun anular(motivo: String) {
        if (estado.anulando || estado.cargando || estado.detalle?.salida?.estado != "confirmada") return
        val texto = motivo.trim()
        if (texto.length !in 5..255) {
            estado = estado.copy(error = "El motivo debe tener entre 5 y 255 caracteres.")
            return
        }
        estado = estado.copy(anulando = true, error = null)
        viewModelScope.launch {
            try {
                val detalle = salidas.anular(id, texto)
                estado = estado.copy(detalle = detalle, cambioPendiente = true)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(anulando = false)
            }
        }
    }

    fun consumirCambio() {
        estado = estado.copy(cambioPendiente = false)
    }
}
