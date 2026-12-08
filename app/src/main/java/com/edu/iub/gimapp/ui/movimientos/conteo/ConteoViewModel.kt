package com.edu.iub.gimapp.ui.movimientos.conteo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ConteoViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repo: MovimientosRepository,
    private val catalogos: CatalogoRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("conteoId"))
    var estado by mutableStateOf(ConteoUiState())
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true || estado.operando) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            val conteo = try {
                repo.conteo(id)
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
                return@launch
            }
            estado = estado.copy(conteo = conteo, cargando = false)
            try {
                val bodega = catalogos.listar(TipoCatalogo.BODEGA)
                    .firstOrNull { it.id == conteo.bodegaId }?.nombre
                estado = estado.copy(bodega = bodega)
            } catch (_: ErrorGim) {
                // Se conserva el identificador si el catálogo no responde.
            }
        }
    }

    fun operar(anular: Boolean, motivo: String) {
        val esperado = if (anular) "aprobado" else "pendiente"
        if (estado.operando || estado.cargando || estado.conteo?.estado != esperado) return
        val texto = motivo.trim()
        if (texto.length !in 5..255) {
            estado = estado.copy(error = "El motivo debe tener entre 5 y 255 caracteres.")
            return
        }
        estado = estado.copy(operando = true, error = null)
        viewModelScope.launch {
            try {
                val conteo = if (anular) repo.anular(id, texto) else repo.aprobar(id, texto)
                estado = estado.copy(conteo = conteo, cambio = true)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(operando = false)
            }
        }
    }

    fun consumirCambio() {
        estado = estado.copy(cambio = false)
    }
}
