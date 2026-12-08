package com.edu.iub.gimapp.ui.productos.formulario

import com.edu.iub.gimapp.domain.model.CatalogosProducto
import java.math.BigDecimal

data class CamposProducto(
    val sku: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val categoriaId: Int? = null,
    val unidadId: Int? = null,
    val precioVenta: String = "0",
    val stockMinimo: String = "0",
    val activo: Boolean = true,
)

data class ProductoFormularioUiState(
    val editando: Boolean,
    val campos: CamposProducto = CamposProducto(),
    val catalogos: CatalogosProducto? = null,
    val costoPromedio: BigDecimal? = null,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null,
)
