package com.edu.iub.gimapp.ui.panel

import com.edu.iub.gimapp.domain.model.Panel

data class PanelUiState(
    val cargando: Boolean = true,
    val panel: Panel? = null,
    val error: String? = null
)
