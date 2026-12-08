package com.edu.iub.gimapp.ui.catalogos

import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.TipoCatalogo

data class EdicionCatalogo(
    val id: Int? = null,
    val nombre: String = "",
    val detalle: String = "",
    val activo: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
)

data class CatalogosUiState(
    val tipo: TipoCatalogo = TipoCatalogo.CATEGORIA,
    val registros: List<RegistroCatalogo> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val edicion: EdicionCatalogo? = null,
)
