package com.edu.iub.gimapp.ui.salidas.formulario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.iub.gimapp.domain.model.DatosLineaSalida
import com.edu.iub.gimapp.domain.model.DatosSalida
import com.edu.iub.gimapp.domain.model.MotivoSalida
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.domain.repository.SalidaRepository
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
class SalidaFormularioViewModel @Inject constructor(
    private val salidas: SalidaRepository, private val catalogos: CatalogoRepository,
    private val inventario: InventarioRepository,
) : ViewModel() {
    var estado by mutableStateOf(SalidaFormularioUiState())
        private set
    private var carga: Job? = null
    private var cargaExistencias: Job? = null
    private var busqueda: Job? = null

    init {
        cargarBodegas()
    }

    fun cargarBodegas() {
        if (carga?.isActive == true) return
        estado = estado.copy(cargando = true, error = null)
        carga = viewModelScope.launch {
            try {
                val bodegas = catalogos.listar(TipoCatalogo.BODEGA).filter { it.activo }
                estado = estado.copy(bodegas = bodegas, cargando = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(cargando = false, error = error.message)
            }
        }
    }

    fun bodega(id: Int?) {
        if (id == null || id == estado.bodegaId || estado.guardando) return
        cerrarSelector()
        estado = estado.copy(bodegaId = id, error = null)
        cargarExistencias()
    }

    fun cargarExistencias() {
        val id = estado.bodegaId ?: return
        cargaExistencias?.cancel()
        estado =
            estado.copy(existencias = null, cargandoExistencias = true, errorExistencias = null)
        cargaExistencias = viewModelScope.launch {
            try {
                val stock = catalogos.existencias(id).associate { it.productoId to it.cantidad }
                estado = estado.copy(existencias = stock, cargandoExistencias = false)
            } catch (error: ErrorGim) {
                estado = estado.copy(errorExistencias = error.message, cargandoExistencias = false)
            }
        }
    }

    fun motivo(valor: MotivoSalida?) {
        estado = estado.copy(motivo = valor, error = null)
    }

    fun documento(valor: String) {
        estado = estado.copy(documento = valor, error = null)
    }

    fun editarLinea(linea: LineaFormularioSalida) {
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
                estado.copy(lineas = estado.lineas + LineaFormularioSalida(producto), error = null)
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

    fun confirmar() {
        if (estado.guardando || estado.salidaGuardada != null) return
        val datos = try {
            validar()
        } catch (error: ErrorGim) {
            estado = estado.copy(error = error.message)
            return
        }
        estado = estado.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val salida = salidas.crear(datos)
                estado = estado.copy(salidaGuardada = salida.salida.id)
            } catch (error: ErrorGim) {
                estado = estado.copy(error = error.message)
                cargarExistencias()
            } finally {
                estado = estado.copy(guardando = false)
            }
        }
    }

    private fun validar(): DatosSalida {
        val bodega = estado.bodegaId ?: throw ErrorGim("Selecciona una bodega.")
        val motivo = estado.motivo ?: throw ErrorGim("Selecciona el motivo de la salida.")
        val existencias = estado.existencias
            ?: throw ErrorGim("Consulta el stock de la bodega antes de continuar.")
        val documento = estado.documento.trim()
        if (documento.length > 60) throw ErrorGim("El documento admite hasta 60 caracteres.")
        if (estado.lineas.isEmpty()) throw ErrorGim("Agrega al menos un producto.")
        val lineas = estado.lineas.map { linea ->
            val cantidad = linea.cantidad.decimalEntrada(3)?.takeIf { it > BigDecimal.ZERO }
                ?: throw ErrorGim("Ingresa una cantidad positiva con hasta 3 decimales para ${linea.producto.nombre}.")
            val disponible = existencias[linea.producto.id] ?: BigDecimal.ZERO
            if (cantidad > disponible) {
                throw ErrorGim("${linea.producto.nombre}: hay ${disponible.cantidad()} disponibles en esta bodega.")
            }
            DatosLineaSalida(linea.producto.id, cantidad)
        }
        return DatosSalida(bodega, motivo, documento.ifBlank { null }, lineas)
    }
}
