package com.edu.iub.gimapp.ui.entradas.formulario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosEntrada
import com.edu.iub.gimapp.domain.model.DatosLineaEntrada
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.repository.EntradaRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.ui.entradas.decimalEntrada
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class EntradaFormularioViewModel @Inject constructor(
    private val entradas: EntradaRepository, private val inventario: InventarioRepository,
) : ViewModel() {
    var estado by mutableStateOf(EntradaFormularioUiState())
        private set
    private var carga: Job? = null
    private var busqueda: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        if (carga?.isActive == true) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val ref = entradas.referencias()
                estado = estado.copy(referencias = ref, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    fun proveedor(id: Int?) {
        estado = estado.copy(proveedorId = id, error = null)
    }

    fun bodega(id: Int?) {
        estado = estado.copy(bodegaId = id, error = null)
    }

    fun documento(valor: String) {
        estado = estado.copy(documento = valor, error = null)
    }

    fun editarLinea(linea: LineaFormularioEntrada) {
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
        estado = estado.copy(selector = SelectorProductoUiState())
        cargarProductos()
    }

    fun cerrarSelector() {
        busqueda?.cancel()
        estado = estado.copy(selector = null)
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

    fun agregar(producto: Producto) {
        cerrarSelector()
        if (estado.lineas.none { it.producto.id == producto.id }) {
            estado =
                estado.copy(lineas = estado.lineas + LineaFormularioEntrada(producto), error = null)
        }
    }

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

    fun guardar(confirmar: Boolean) {
        if (estado.guardando || estado.entradaGuardada != null || estado.referencias == null) return
        val datos = try {
            validar(confirmar)
        } catch (error: ErrorGim) {
            estado = estado.copy(error = error.message)
            return
        }
        estado = estado.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val detalle = entradas.crear(datos)
                estado = estado.copy(entradaGuardada = detalle.entrada.id)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
            } finally {
                estado = estado.copy(guardando = false)
            }
        }
    }

    private fun validar(confirmar: Boolean): DatosEntrada {
        val proveedor = estado.proveedorId ?: throw ErrorGim("Selecciona un proveedor.")
        val bodega = estado.bodegaId ?: throw ErrorGim("Selecciona una bodega.")
        val documento = estado.documento.trim()
        if (documento.length > 60) throw ErrorGim("El documento admite hasta 60 caracteres.")
        if (estado.lineas.isEmpty()) throw ErrorGim("Agrega al menos un producto.")
        val lineas = estado.lineas.map { linea ->
            val cantidad = linea.cantidad.decimalEntrada(3)?.takeIf { it > BigDecimal.ZERO }
                ?: throw ErrorGim("Ingresa una cantidad positiva con hasta 3 decimales para ${linea.producto.nombre}.")
            val costo = linea.costo.decimalEntrada(4)
                ?: throw ErrorGim("Ingresa un costo válido con hasta 4 decimales para ${linea.producto.nombre}.")
            DatosLineaEntrada(linea.producto.id, cantidad, costo)
        }
        val total = lineas.sumOf { it.cantidad * it.costoUnitario }
        if (total.setScale(2, java.math.RoundingMode.HALF_UP).precision() > 14) {
            throw ErrorGim("El total de la entrada supera el valor permitido.")
        }
        return DatosEntrada(proveedor, bodega, documento.ifBlank { null }, lineas, confirmar)
    }
}
