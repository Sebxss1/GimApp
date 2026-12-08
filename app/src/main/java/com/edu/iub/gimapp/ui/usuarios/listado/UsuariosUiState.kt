package com.edu.iub.gimapp.ui.usuarios.listado

import com.edu.iub.gimapp.domain.model.CuentaUsuario
import com.edu.iub.gimapp.domain.model.RolUsuario

data class EdicionUsuario(
    val id: Int? = null,
    val nombre: String = "",
    val correo: String = "",
    val rol: RolUsuario? = null,
    val activo: Boolean = true,
    val clave: String = "",
    val guardando: Boolean = false,
    val error: String? = null,
)

data class UsuariosUiState(
    val cuentas: List<CuentaUsuario> = emptyList(),
    val cargando: Boolean = true,
    val hayMas: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val edicion: EdicionUsuario? = null,
)
