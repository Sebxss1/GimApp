package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.domain.model.Usuario
import com.edu.iub.gimapp.domain.model.CuentaUsuario
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SesionActual @Inject constructor() {
    @Volatile
    var token: String? = null
        private set

    private val actual = MutableStateFlow<Usuario?>(null)
    val usuario = actual.asStateFlow()

    @Synchronized
    fun iniciar(token: String, usuario: Usuario) {
        this.token = token
        actual.value = usuario
    }

    @Synchronized
    fun sincronizarCuenta(tokenEsperado: String?, cuenta: CuentaUsuario) {
        val usuario = actual.value ?: return
        if (tokenEsperado != token || usuario.id != cuenta.id) return
        if (!cuenta.activo || usuario.rol != cuenta.rol) {
            cerrar(tokenEsperado)
        } else {
            actual.value = usuario.copy(nombre = cuenta.nombre, correo = cuenta.correo)
        }
    }

    @Synchronized
    fun cerrar(tokenEsperado: String? = token) {
        if (tokenEsperado == token) {
            token = null
            actual.value = null
        }
    }
}
