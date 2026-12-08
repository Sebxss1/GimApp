package com.edu.iub.gimapp.ui.movimientos.formulario

import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.ui.entradas.formulario.SelectorProductoUiState
import java.math.BigDecimal

data class LineaFisica(val producto: Producto, val cantidad: String)
data class MovimientoFormularioUiState(
    val esConteo: Boolean, val bodegas: List<RegistroCatalogo>? = null,
    val origen: Int? = null, val destino: Int? = null, val observacion: String = "",
    val lineas: List<LineaFisica> = emptyList(), val existencias: Map<Int, BigDecimal>? = null,
    val selector: SelectorProductoUiState? = null, val cargando: Boolean = true,
    val cargandoStock: Boolean = false, val guardando: Boolean = false, val guardado: Int? = null,
    val error: String? = null, val errorStock: String? = null,
)
