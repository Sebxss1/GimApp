package com.edu.iub.gimapp.ui.usuarios.clave

data class UsuarioClaveUiState(
    val actual: String = "", val nueva: String = "", val repetir: String = "",
    val guardando: Boolean = false, val guardado: Boolean = false, val error: String? = null,
)
