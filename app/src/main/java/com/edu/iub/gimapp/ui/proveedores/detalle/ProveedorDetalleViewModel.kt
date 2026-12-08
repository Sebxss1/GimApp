package com.edu.iub.gimapp.ui.proveedores.detalle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.ProductoProveedor
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class ProveedorDetalleViewModel @Inject constructor(
    handle: SavedStateHandle, private val proveedores: ProveedorRepository,
    private val inventario: InventarioRepository,
) : ViewModel() {
    private val id = checkNotNull(handle.get<Int>("proveedorId"))
    var estado by mutableStateOf(ProveedorDetalleUiState())
        private set
    private var revisionCargada: Int? = null
    private var revisionComprasCargada: Int? = null
    private var cargaDetalle: Job? = null
    private var cargaCompras: Job? = null
    private var busquedaProductos: Job? = null

    fun cargarRevision(revision: Int) {
        if (revisionCargada == revision) return
        revisionCargada = revision
        recargarDetalle()
    }

    fun cargarRevisionCompras(revision: Int) {
        if (revisionComprasCargada == revision) return
        revisionComprasCargada = revision
        cargaCompras?.cancel()
        cargaCompras = null
        estado = estado.copy(compras = emptyList())
        cargarCompras()
    }

    fun recargarDetalle() {
        cargaDetalle?.cancel()
        estado = estado.copy(cargando = true, error = null)
        cargaDetalle = viewModelScope.launch {
            try {
                val detalle = proveedores.detalle(id)
                estado = estado.copy(detalle = detalle, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message, cargando = false)
            }
        }
    }

    fun cargarCompras() {
        if (cargaCompras?.isActive == true) return
        val anteriores = estado.compras
        estado = estado.copy(cargandoCompras = true, errorCompras = null, hayMasCompras = false)
        cargaCompras = viewModelScope.launch {
            try {
                val pagina = proveedores.compras(id, anteriores.size)
                estado = estado.copy(
                    compras = anteriores + pagina, cargandoCompras = false,
                    hayMasCompras = pagina.size == ProveedorRepository.TAMANO_PAGINA,
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(errorCompras = error.message, cargandoCompras = false)
            }
        }
    }

    fun abrirAsociacion(producto: ProductoProveedor?) {
        if (estado.asociacion != null) return
        estado = estado.copy(
            asociacion = AsociacionUiState(
                productoId = producto?.productoId,
                productoNombre = producto?.productoNombre.orEmpty(),
                costo = producto?.costoReferencia?.stripTrailingZeros()?.toPlainString() ?: "0",
            )
        )
        if (producto == null) buscarProducto("")
    }

    fun buscarProducto(texto: String) {
        val asociacion = estado.asociacion ?: return
        if (asociacion.guardando || asociacion.productoId != null) return
        estado = estado.copy(asociacion = asociacion.copy(buscar = texto))
        cargarProductos(anexar = false, espera = 250)
    }

    fun masProductos() {
        val asociacion = estado.asociacion ?: return
        if (!asociacion.cargando && asociacion.hayMas) cargarProductos(anexar = true)
    }

    fun reintentarProductos() {
        val asociacion = estado.asociacion ?: return
        cargarProductos(anexar = asociacion.opciones.isNotEmpty())
    }

    private fun cargarProductos(anexar: Boolean, espera: Long = 0) {
        val actual = estado.asociacion ?: return
        busquedaProductos?.cancel()
        val anteriores = if (anexar) actual.opciones else emptyList()
        estado = estado.copy(
            asociacion = actual.copy(
                opciones = anteriores, cargando = true, hayMas = false, errorBusqueda = null,
            )
        )
        busquedaProductos = viewModelScope.launch {
            delay(espera)
            val pagina = try {
                inventario.productos(actual.buscar.trim(), true, false, anteriores.size)
            } catch (error: ErrorGim) {
                estado = estado.copy(
                    asociacion = estado.asociacion?.copy(
                        cargando = false,
                        errorBusqueda = error.message
                    )
                )
                return@launch
            }
            estado = estado.copy(
                asociacion = estado.asociacion?.copy(
                    opciones = anteriores + pagina, cargando = false,
                    hayMas = pagina.size == InventarioRepository.TAMANO_PAGINA,
                )
            )
        }
    }

    fun seleccionarProducto(producto: Producto) {
        val actual = estado.asociacion ?: return
        if (actual.guardando) return
        busquedaProductos?.cancel()
        estado = estado.copy(
            asociacion = actual.copy(
                productoId = producto.id,
                productoNombre = producto.nombre,
                cargando = false,
                error = null,
            )
        )
    }

    fun cambiarCosto(texto: String) {
        val actual = estado.asociacion ?: return
        if (!actual.guardando) estado =
            estado.copy(asociacion = actual.copy(costo = texto, error = null))
    }

    fun cerrarAsociacion() {
        if (estado.asociacion?.guardando != false) return
        busquedaProductos?.cancel()
        estado = estado.copy(asociacion = null)
    }

    fun guardarAsociacion() {
        val actual = estado.asociacion ?: return
        val productoId = actual.productoId ?: return
        if (actual.guardando) return
        val costo = actual.costo.trim().replace(',', '.')
        if (!Regex("[0-9]{1,10}(\\.[0-9]{1,4})?").matches(costo)) {
            estado =
                estado.copy(asociacion = actual.copy(error = "Ingresa un costo válido con hasta 4 decimales, sin separador de miles."))
            return
        }
        estado = estado.copy(asociacion = actual.copy(guardando = true, error = null))
        viewModelScope.launch {
            try {
                proveedores.asociar(id, productoId, costo.toBigDecimal())
                estado = estado.copy(asociacion = null)
                recargarDetalle()
            } catch (error: ErrorGim) {
                estado = estado.copy(asociacion = actual.copy(error = error.message))
            }
        }
    }
}
