package com.edu.iub.gimapp.ui.salidas.formulario

import com.edu.iub.gimapp.domain.model.MotivoSalida
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.ui.entradas.formulario.SelectorProductoUiState
import java.math.BigDecimal

data class LineaFormularioSalida(val producto: Producto, val cantidad: String = "1")

data class SalidaFormularioUiState(
    val bodegas: List<RegistroCatalogo>? = null,
    val bodegaId: Int? = null,
    val motivo: MotivoSalida? = null,
    val documento: String = "",
    val lineas: List<LineaFormularioSalida> = emptyList(),
    val existencias: Map<Int, BigDecimal>? = null,
    val selector: SelectorProductoUiState? = null,
    val cargando: Boolean = true,
    val cargandoExistencias: Boolean = false,
    val guardando: Boolean = false,
    val salidaGuardada: Int? = null,
    val errorExistencias: String? = null,
    val error: String? = null,
)
