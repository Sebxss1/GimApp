package com.edu.iub.gimapp.ui.productos.formulario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosProducto
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class ProductoFormularioViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val inventario: InventarioRepository,
) : ViewModel() {
    private val id = savedStateHandle.get<Int>("productoId")
    var estado by mutableStateOf(ProductoFormularioUiState(editando = id != null))
        private set
    private var carga: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true || estado.guardando) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val catalogos = inventario.catalogosProducto()
                val producto = id?.let { inventario.producto(it).producto }
                val campos = producto?.let {
                    CamposProducto(
                        it.sku, it.nombre, it.descripcion.orEmpty(), it.categoriaId, it.unidadId,
                        it.precioVenta.stripTrailingZeros().toPlainString(),
                        it.stockMinimo.stripTrailingZeros().toPlainString(), it.activo,
                    )
                } ?: CamposProducto()
                estado = estado.copy(
                    campos = campos, catalogos = catalogos, costoPromedio = producto?.costoPromedio,
                    cargando = false,
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    fun cambiar(campos: CamposProducto) {
        if (!estado.guardando && !estado.guardado) estado =
            estado.copy(campos = campos, error = null)
    }

    fun guardar() {
        if (estado.cargando || estado.guardando || estado.guardado || estado.catalogos == null) return
        val datos = try {
            datosValidados(estado.campos)
        } catch (error: ErrorGim) {
            estado = estado.copy(error = error.message)
            return
        }
        estado = estado.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                inventario.guardarProducto(id, datos)
                estado = estado.copy(guardado = true)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(guardando = false)
            }
        }
    }

    private fun datosValidados(campos: CamposProducto): DatosProducto {
        val sku = campos.sku.trim()
        val nombre = campos.nombre.trim()
        val descripcion = campos.descripcion.trim()
        if (sku.length !in 1..40) throw ErrorGim("El SKU debe tener entre 1 y 40 caracteres.")
        if (nombre.length !in 2..120) throw ErrorGim("El nombre debe tener entre 2 y 120 caracteres.")
        if (descripcion.length > 255) throw ErrorGim("La descripción admite hasta 255 caracteres.")
        return DatosProducto(
            sku = sku,
            nombre = nombre,
            descripcion = descripcion,
            categoriaId = campos.categoriaId ?: throw ErrorGim("Selecciona una categoría."),
            unidadId = campos.unidadId ?: throw ErrorGim("Selecciona una unidad."),
            precioVenta = decimal(campos.precioVenta, 2, "El precio de venta"),
            stockMinimo = decimal(campos.stockMinimo, 3, "El stock mínimo"),
            activo = if (id != null) campos.activo else null,
        )
    }

    private fun decimal(texto: String, decimales: Int, etiqueta: String): BigDecimal {
        val entrada = texto.trim().replace(',', '.')
        val patron = Regex("[0-9]{1,${14 - decimales}}(\\.[0-9]{1,$decimales})?")
        if (!patron.matches(entrada)) {
            throw ErrorGim("$etiqueta debe ser un número mayor o igual a cero con hasta $decimales decimales, sin separador de miles.")
        }
        return entrada.toBigDecimal()
    }
}
