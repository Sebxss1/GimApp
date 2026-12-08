package com.edu.iub.gimapp.ui.entradas.detalle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DetalleEntrada
import com.edu.iub.gimapp.domain.repository.EntradaRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class EntradaDetalleViewModel @Inject constructor(
    handle: SavedStateHandle, private val entradas: EntradaRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("entradaId"))
    var estado by mutableStateOf(EntradaDetalleUiState())
        private set
    private var carga: Job? = null

    init {
        cargar()
        viewModelScope.launch {
            try {
                val referencias = entradas.referencias()
                estado = estado.copy(referencias = referencias)
            } catch (_: ErrorGim) {
                // El detalle conserva los identificadores si los catálogos no están disponibles.
            }
        }
    }

    fun cargar() {
        if (carga?.isActive == true || estado.operando) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val detalle = entradas.detalle(id)
                estado = estado.copy(detalle = detalle, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    fun confirmar() {
        if (estado.detalle?.entrada?.estado == "borrador") operar { entradas.confirmar(id) }
    }

    fun anular(motivo: String) {
        if (estado.operando || estado.detalle?.entrada?.estado != "confirmada") return
        val texto = motivo.trim()
        if (texto.length !in 5..255) {
            estado = estado.copy(error = "El motivo debe tener entre 5 y 255 caracteres.")
            return
        }
        operar { entradas.anular(id, texto) }
    }

    fun consumirCambio() {
        estado = estado.copy(cambioPendiente = false)
    }

    private fun operar(accion: suspend () -> DetalleEntrada) {
        if (estado.operando || estado.cargando) return
        estado = estado.copy(operando = true, error = null)
        viewModelScope.launch {
            try {
                val detalle = accion()
                estado = estado.copy(detalle = detalle, cambioPendiente = true)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(operando = false)
            }
        }
    }
}
