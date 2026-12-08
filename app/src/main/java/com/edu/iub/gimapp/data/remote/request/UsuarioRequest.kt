package com.edu.iub.gimapp.data.remote.request

data class UsuarioCrearRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String
)

data class UsuarioActualizarRequest(
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean
)

data class ClaveRequest(val claveActual: String?, val claveNueva: String)
