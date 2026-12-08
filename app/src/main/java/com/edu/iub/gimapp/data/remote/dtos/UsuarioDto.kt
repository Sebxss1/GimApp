package com.edu.iub.gimapp.data.remote.dtos

import com.edu.iub.gimapp.domain.model.CuentaUsuario

data class CuentaUsuarioDto(
    val id: Int, val nombre: String, val correo: String, val rol: String, val activo: Boolean,
) {
    fun modelo() = CuentaUsuario(id, nombre, correo, rol, activo)
}
