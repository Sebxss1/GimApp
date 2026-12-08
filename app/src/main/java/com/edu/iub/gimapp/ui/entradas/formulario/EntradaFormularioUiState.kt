package com.edu.iub.gimapp.ui.entradas.formulario

import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.ReferenciasEntrada
import com.edu.iub.gimapp.ui.entradas.decimalEntrada

data class LineaFormularioEntrada(
    val producto: Producto,
    val cantidad: String = "1",
    val costo: String = ""
)

data class SelectorProductoUiState(
    val buscar: String = "", val productos: List<Producto> = emptyList(),
    val cargando: Boolean = false, val hayMas: Boolean = false, val error: String? = null,
)

data class EntradaFormularioUiState(
    val referencias: ReferenciasEntrada? = null,
    val proveedorId: Int? = null,
    val bodegaId: Int? = null,
    val documento: String = "",
    val lineas: List<LineaFormularioEntrada> = emptyList(),
    val selector: SelectorProductoUiState? = null,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val entradaGuardada: Int? = null,
    val error: String? = null,
) {
    val total
        get() = lineas.sumOf {
            (it.cantidad.decimalEntrada(3) ?: java.math.BigDecimal.ZERO) *
                    (it.costo.decimalEntrada(4) ?: java.math.BigDecimal.ZERO)
        }
}
