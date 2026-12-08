package com.edu.iub.gimapp.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(private val sesion: SesionRepository) : ViewModel() {
    var estado by mutableStateOf(LoginUiState())
        private set

    fun correo(valor: String) {
        estado = estado.copy(correo = valor, error = null)
    }

    fun clave(valor: String) {
        estado = estado.copy(clave = valor, error = null)
    }

    fun notificarPermisoRedLocal() {
        estado =
            estado.copy(error = "Permite el acceso a la red local para conectar con GIM. Puedes habilitarlo en Ajustes de Android.")
    }

    fun entrar() {
        if (estado.cargando) return
        val correo = estado.correo.trim()
        val clave = estado.clave
        if (correo.isBlank() || clave.isBlank()) {
            estado = estado.copy(error = "Ingresa tu correo y contraseña.")
            return
        }
        estado = estado.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                sesion.entrar(correo, clave)
                estado = LoginUiState()
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(cargando = false)
            }
        }
    }
}
