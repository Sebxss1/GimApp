package com.edu.iub.gimapp.ui.proveedores.formulario

data class CamposProveedor(
    val nombre: String = "",
    val nit: String = "",
    val contacto: String = "",
    val telefono: String = "",
    val correo: String = "",
    val activo: Boolean = true,
)

data class ProveedorFormularioUiState(
    val editando: Boolean,
    val campos: CamposProveedor = CamposProveedor(),
    val cargando: Boolean = editando,
    val listo: Boolean = !editando,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null,
)
