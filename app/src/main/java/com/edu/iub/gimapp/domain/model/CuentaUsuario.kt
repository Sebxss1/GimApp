package com.edu.iub.gimapp.domain.model

enum class RolUsuario(val codigo: String, val etiqueta: String) {
    ADMINISTRADOR("administrador", "Administrador"),
    BODEGUERO("bodeguero", "Bodeguero"),
    CONSULTA("consulta", "Consulta");

    companion object {
        fun deCodigo(codigo: String): RolUsuario? = entries.firstOrNull { it.codigo == codigo }
    }
}

data class CuentaUsuario(
    val id: Int, val nombre: String, val correo: String, val rol: String, val activo: Boolean,
)

data class DatosCuenta(
    val nombre: String,
    val correo: String,
    val rol: RolUsuario,
    val activo: Boolean
)
