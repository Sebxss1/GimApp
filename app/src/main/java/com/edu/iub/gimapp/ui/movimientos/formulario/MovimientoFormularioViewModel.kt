package com.edu.iub.gimapp.ui.movimientos.formulario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosConteo
import com.edu.iub.gimapp.domain.model.DatosLineaConteo
import com.edu.iub.gimapp.domain.model.DatosTraslado
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.entradas.decimalEntrada
import com.edu.iub.gimapp.ui.entradas.formulario.SelectorProductoUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class MovimientoFormularioViewModel @Inject constructor(
    handle: SavedStateHandle, private val repo: MovimientosRepository,
    private val catalogos: CatalogoRepository, private val inventario: InventarioRepository,
) : ViewModel() {
    var estado by mutableStateOf(MovimientoFormularioUiState(handle.get<Boolean>("esConteo") == true))
        private set
    private var carga: Job? = null
    private var cargaStock: Job? = null
    private var busqueda: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val bodegas = catalogos.listar(TipoCatalogo.BODEGA).filter { it.activo }
                estado = estado.copy(bodegas = bodegas, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message, cargando = false)
            }
        }
    }

    fun origen(id: Int?) {
        if (id == null || estado.origen == id || estado.guardando) return
        cerrarSelector()
        estado =
            estado.copy(origen = id, destino = estado.destino.takeUnless { it == id }, error = null)
        cargarStock()
    }

    fun destino(id: Int?) {
        estado = estado.copy(destino = id, error = null)
    }

    fun observacion(valor: String) {
        estado = estado.copy(observacion = valor, error = null)
    }

    fun cargarStock() {
        val id = estado.origen ?: return
        cargaStock?.cancel()
        estado = estado.copy(existencias = null, cargandoStock = true, errorStock = null)
        cargaStock = viewModelScope.launch {
            try {
                val stock = catalogos.existencias(id).associate { it.productoId to it.cantidad }
                estado = estado.copy(existencias = stock, cargandoStock = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(errorStock = error.message, cargandoStock = false)
            }
        }
    }

    fun editar(linea: LineaFisica) {
        estado = estado.copy(
            lineas = estado.lineas.map { if (it.producto.id == linea.producto.id) linea else it },
            error = null
        )
    }

    fun quitar(id: Int) {
        estado =
            estado.copy(lineas = estado.lineas.filterNot { it.producto.id == id }, error = null)
    }

    fun abrirSelector() {
        if (estado.existencias == null) return
        estado = estado.copy(selector = SelectorProductoUiState())
        cargarProductos()
    }

    fun cerrarSelector() {
        busqueda?.cancel()
        estado = estado.copy(selector = null)
    }

    fun elegir(producto: Producto) {
        cerrarSelector()
        if (estado.lineas.any { it.producto.id == producto.id }) return
        val linea = LineaFisica(producto, if (estado.esConteo) "" else "1")
        estado = estado.copy(
            lineas = if (estado.esConteo) estado.lineas + linea else listOf(linea),
            error = null
        )
    }

    fun buscar(texto: String) {
        val selector = estado.selector ?: return
        estado = estado.copy(selector = selector.copy(buscar = texto))
        cargarProductos(espera = 250)
    }

    fun mas() {
        if (estado.selector?.hayMas == true && estado.selector?.cargando == false) cargarProductos(
            anexar = true
        )
    }

    fun reintentarProductos() =
        cargarProductos(anexar = estado.selector?.productos?.isNotEmpty() == true)

    private fun cargarProductos(anexar: Boolean = false, espera: Long = 0) {
        val selector = estado.selector ?: return
        busqueda?.cancel()
        val anteriores = if (anexar) selector.productos else emptyList()
        estado = estado.copy(
            selector = selector.copy(
                productos = anteriores,
                cargando = true,
                hayMas = false,
                error = null
            )
        )
        busqueda = viewModelScope.launch {
            delay(espera)
            try {
                val pagina =
                    inventario.productos(selector.buscar.trim(), true, false, anteriores.size)
                estado = estado.copy(
                    selector = estado.selector?.copy(
                        productos = anteriores + pagina, cargando = false,
                        hayMas = pagina.size == InventarioRepository.TAMANO_PAGINA
                    )
                )
            } catch (error: ErrorGim) {
                estado = estado.copy(
                    selector = estado.selector?.copy(
                        cargando = false,
                        error = error.message
                    )
                )
            }
        }
    }

    fun guardar() {
        val actual = estado
        if (actual.guardando || actual.guardado != null) return
        val accion = try {
            preparar(actual)
        } catch (error: ErrorGim) {
            estado = estado.copy(error = error.message)
            return
        }
        estado = estado.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val id = accion()
                estado = estado.copy(guardado = id)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
                cargarStock()
            } finally {
                estado = estado.copy(guardando = false)
            }
        }
    }

    private fun preparar(actual: MovimientoFormularioUiState): suspend () -> Int {
        val origen = actual.origen ?: throw ErrorGim("Selecciona una bodega.")
        val stock = actual.existencias ?: throw ErrorGim("Consulta las existencias de la bodega.")
        if (actual.esConteo) {
            if (actual.lineas.isEmpty()) throw ErrorGim("Agrega al menos un producto al conteo.")
            val lineas = actual.lineas.map { linea ->
                val cantidad = linea.cantidad.decimalEntrada(3)
                    ?: throw ErrorGim("Ingresa una cantidad contada válida para ${linea.producto.nombre}.")
                DatosLineaConteo(linea.producto.id, cantidad)
            }
            return { repo.crearConteo(DatosConteo(origen, lineas)).id }
        }
        val destino = actual.destino?.takeIf { it != origen }
            ?: throw ErrorGim("Selecciona una bodega de destino distinta.")
        val linea = actual.lineas.singleOrNull()
            ?: throw ErrorGim("Selecciona el producto que vas a trasladar.")
        val cantidad = linea.cantidad.decimalEntrada(3)?.takeIf { it > BigDecimal.ZERO }
            ?: throw ErrorGim("Ingresa una cantidad positiva con hasta 3 decimales.")
        val disponible = stock[linea.producto.id] ?: BigDecimal.ZERO
        if (cantidad > disponible) throw ErrorGim("Hay ${disponible.cantidad()} disponibles en la bodega de origen.")
        val observacion = actual.observacion.trim()
        if (observacion.length > 255) throw ErrorGim("La observación admite hasta 255 caracteres.")
        return {
            repo.traslado(
                DatosTraslado(
                    linea.producto.id,
                    origen,
                    destino,
                    cantidad,
                    observacion.ifBlank { null })
            ).id
        }
    }
}
