package com.edu.iub.gimapp.ui.catalogos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosCatalogo
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class CatalogosViewModel @Inject constructor(private val catalogos: CatalogoRepository) :
    ViewModel() {
    var estado by mutableStateOf(CatalogosUiState())
        private set
    private var carga: Job? = null

    init {
        cargar(estado.tipo)
    }

    fun cargar(tipo: TipoCatalogo) {
        if (estado.edicion != null) return
        carga?.cancel()
        estado = CatalogosUiState(tipo = tipo)
        carga = viewModelScope.launch {
            estado = try {
                CatalogosUiState(tipo, catalogos.listar(tipo), cargando = false)
            } catch (error: ErrorGim) {
                CatalogosUiState(tipo, cargando = false, error = error.message)
            }
        }
    }

    fun abrirEdicion(registro: RegistroCatalogo?) {
        if (estado.cargando || estado.edicion != null) return
        estado = estado.copy(
            edicion = EdicionCatalogo(
                id = registro?.id,
                nombre = registro?.nombre.orEmpty(),
                detalle = (registro?.abreviatura ?: registro?.ubicacion).orEmpty(),
                activo = registro?.activo ?: true,
            )
        )
    }

    fun cambiarEdicion(edicion: EdicionCatalogo) {
        if (estado.edicion?.guardando == false) estado =
            estado.copy(edicion = edicion.copy(error = null))
    }

    fun cancelarEdicion() {
        if (estado.edicion?.guardando == false) estado = estado.copy(edicion = null)
    }

    fun guardar() {
        val edicion = estado.edicion ?: return
        if (edicion.guardando) return
        val tipo = estado.tipo
        val nombre = edicion.nombre.trim()
        val detalle = edicion.detalle.trim()
        val error = when {
            nombre.length !in 2..80 -> "El nombre debe tener entre 2 y 80 caracteres."
            tipo == TipoCatalogo.UNIDAD && detalle.length !in 1..10 ->
                "La abreviatura debe tener entre 1 y 10 caracteres."

            tipo == TipoCatalogo.BODEGA && detalle.length > 160 ->
                "La ubicación admite hasta 160 caracteres."

            else -> null
        }
        if (error != null) {
            estado = estado.copy(edicion = edicion.copy(error = error))
            return
        }
        estado = estado.copy(edicion = edicion.copy(guardando = true, error = null))
        viewModelScope.launch {
            try {
                catalogos.guardar(
                    tipo, edicion.id,
                    DatosCatalogo(
                        nombre = nombre,
                        activo = edicion.activo.takeIf { edicion.id != null },
                        abreviatura = detalle.takeIf { tipo == TipoCatalogo.UNIDAD },
                        ubicacion = detalle.takeIf { tipo == TipoCatalogo.BODEGA },
                    ),
                )
                estado = estado.copy(edicion = null)
                cargar(tipo)
            } catch (errorApi: ErrorGim) {
                estado = estado.copy(edicion = edicion.copy(error = errorApi.message))
            }
        }
    }
}
