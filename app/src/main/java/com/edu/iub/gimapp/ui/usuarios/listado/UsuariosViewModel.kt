package com.edu.iub.gimapp.ui.usuarios.listado

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.CuentaUsuario
import com.edu.iub.gimapp.domain.model.DatosCuenta
import com.edu.iub.gimapp.domain.model.RolUsuario
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.UsuarioRepository
import com.edu.iub.gimapp.ui.usuarios.claveValida
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class UsuariosViewModel @Inject constructor(private val usuarios: UsuarioRepository) : ViewModel() {
    var estado by mutableStateOf(UsuariosUiState())
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun mas() {
        if (estado.hayMas) cargar(anexar = true)
    }

    fun reintentar() = cargar(anexar = estado.cuentas.isNotEmpty())

    fun abrirEdicion(cuenta: CuentaUsuario?) {
        if (estado.cargando || estado.edicion != null) return
        estado = estado.copy(
            mensaje = null, edicion = if (cuenta == null) {
                EdicionUsuario(rol = RolUsuario.CONSULTA)
            } else {
                EdicionUsuario(
                    cuenta.id,
                    cuenta.nombre,
                    cuenta.correo,
                    RolUsuario.deCodigo(cuenta.rol),
                    cuenta.activo
                )
            }
        )
    }

    fun cambiar(edicion: EdicionUsuario) {
        if (estado.edicion?.guardando == false) estado =
            estado.copy(edicion = edicion.copy(error = null))
    }

    fun cancelar() {
        if (estado.edicion?.guardando == false) estado = estado.copy(edicion = null)
    }

    fun guardar() {
        val edicion = estado.edicion ?: return
        if (edicion.guardando) return
        val nombre = edicion.nombre.trim()
        val correo = edicion.correo.trim()
        val rol = edicion.rol
        val error = when {
            nombre.length !in 2..120 -> "El nombre debe tener entre 2 y 120 caracteres."
            correo.length > 160 || !Patterns.EMAIL_ADDRESS.matcher(correo)
                .matches() -> "Ingresa un correo válido."

            rol == null -> "Selecciona el rol del usuario."
            edicion.id == null && !edicion.clave.claveValida() -> "La contraseña debe tener al menos 8 caracteres y hasta 72 bytes."
            else -> null
        }
        if (error != null || rol == null) {
            estado = estado.copy(edicion = edicion.copy(error = error))
            return
        }
        estado = estado.copy(edicion = edicion.copy(guardando = true, error = null))
        viewModelScope.launch {
            try {
                val id = edicion.id
                val datos = DatosCuenta(nombre, correo, rol, edicion.activo)
                val cuenta = if (id == null) usuarios.crear(
                    datos,
                    edicion.clave
                ) else usuarios.actualizar(id, datos)
                val actuales = estado.cuentas
                val listado = when {
                    id != null -> actuales.map { if (it.id == cuenta.id) cuenta else it }
                    estado.hayMas || estado.error != null -> actuales
                    else -> actuales + cuenta
                }
                estado = estado.copy(
                    edicion = null, cuentas = listado,
                    mensaje = if (id == null) "Usuario creado." else "Usuario actualizado.",
                )
            } catch (errorApi: ErrorGim) {
                estado = estado.copy(edicion = edicion.copy(error = errorApi.message))
            }
        }
    }

    private fun cargar(anexar: Boolean = false) {
        if (carga?.isActive == true || estado.edicion != null) return
        val anteriores = if (anexar) estado.cuentas else emptyList()
        estado = estado.copy(cargando = true, error = null, hayMas = false)
        carga = viewModelScope.launch {
            try {
                val pagina = usuarios.listar(anteriores.size)
                estado = estado.copy(
                    cuentas = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == UsuarioRepository.PAGINA,
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }
}
