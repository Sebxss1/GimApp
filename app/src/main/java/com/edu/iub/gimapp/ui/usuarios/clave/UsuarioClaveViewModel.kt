package com.edu.iub.gimapp.ui.usuarios.clave

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.RolUsuario
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.SesionRepository
import com.edu.iub.gimapp.domain.repository.UsuarioRepository
import com.edu.iub.gimapp.ui.usuarios.claveValida
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class UsuarioClaveViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val sesion: SesionRepository,
    private val usuarios: UsuarioRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("usuarioId"))
    val esPropia: Boolean get() = sesion.usuario.value?.id == id
    val permitido: Boolean get() = esPropia || sesion.usuario.value?.rol == RolUsuario.ADMINISTRADOR.codigo

    var estado by mutableStateOf(UsuarioClaveUiState())
        private set

    fun cambiar(campos: UsuarioClaveUiState) {
        if (!estado.guardando && !estado.guardado) estado = campos.copy(error = null)
    }

    fun guardar() {
        val campos = estado
        if (campos.guardando || campos.guardado || !permitido) return
        val propia = esPropia
        val error = when {
            propia && campos.actual.isEmpty() -> "Ingresa tu contraseña actual."
            propia && campos.actual.encodeToByteArray().size > 72 -> "La contraseña actual supera los 72 bytes."
            !campos.nueva.claveValida() -> "La contraseña nueva debe tener al menos 8 caracteres y hasta 72 bytes."
            propia && campos.nueva == campos.actual -> "La contraseña nueva debe ser distinta de la actual."
            campos.nueva != campos.repetir -> "Las contraseñas no coinciden."
            else -> null
        }
        if (error != null) {
            estado = campos.copy(error = error)
            return
        }
        estado = campos.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                usuarios.cambiarClave(id, campos.actual.takeIf { propia }, campos.nueva)
                estado = UsuarioClaveUiState(guardado = true)
            } catch (errorApi: ErrorGim) {
                estado = campos.copy(error = errorApi.message)
            }
        }
    }
}
