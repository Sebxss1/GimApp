package com.edu.iub.gimapp.ui.proveedores.formulario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosProveedor
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ProveedorFormularioViewModel @Inject constructor(
    handle: SavedStateHandle, private val proveedores: ProveedorRepository,
) : ViewModel() {
    private val id = handle.get<Int>("proveedorId")
    var estado by mutableStateOf(ProveedorFormularioUiState(editando = id != null))
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        val proveedorId = id ?: return
        if (carga?.isActive == true) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            estado = try {
                val p = proveedores.detalle(proveedorId).proveedor
                estado.copy(
                    campos = CamposProveedor(
                        p.nombre,
                        p.nit,
                        p.contacto.orEmpty(),
                        p.telefono.orEmpty(),
                        p.correo.orEmpty(),
                        p.activo
                    ),
                    cargando = false, listo = true,
                )
            } catch (error: ErrorGim) {
                estado.copy(cargando = false, error = error.message)
            }
        }
    }

    fun cambiar(campos: CamposProveedor) {
        if (!estado.guardando && !estado.guardado) estado =
            estado.copy(campos = campos, error = null)
    }

    fun guardar() {
        if (!estado.listo || estado.guardando || estado.guardado) return
        val campos = estado.campos
        val datos = DatosProveedor(
            campos.nombre.trim(), campos.nit.trim(), campos.contacto.trim(), campos.telefono.trim(),
            campos.correo.trim(), campos.activo.takeIf { id != null },
        )
        val error = when {
            datos.nombre.length !in 2..120 -> "El nombre debe tener entre 2 y 120 caracteres."
            datos.nit.length !in 3..30 -> "El NIT debe tener entre 3 y 30 caracteres."
            datos.contacto.length > 120 -> "El contacto admite hasta 120 caracteres."
            datos.telefono.length > 30 -> "El teléfono admite hasta 30 caracteres."
            datos.correo.length > 160 -> "El correo admite hasta 160 caracteres."
            else -> null
        }
        if (error != null) {
            estado = estado.copy(error = error)
            return
        }
        estado = estado.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                proveedores.guardar(id, datos)
                estado = estado.copy(guardado = true)
            } catch (errorApi: ErrorGim) {
                estado = estado.copy(error = errorApi.message)
            } finally {
                estado = estado.copy(guardando = false)
            }
        }
    }
}
