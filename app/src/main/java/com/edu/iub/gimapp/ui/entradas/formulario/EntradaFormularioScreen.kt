package com.edu.iub.gimapp.ui.entradas.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.CampoGim
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos
import com.edu.iub.gimapp.ui.components.SelectorGim
import java.math.BigDecimal

@Composable
fun EntradaFormularioScreen(
    estado: EntradaFormularioUiState, proveedor: (Int?) -> Unit, bodega: (Int?) -> Unit,
    documento: (String) -> Unit, agregar: () -> Unit, editar: (LineaFormularioEntrada) -> Unit,
    quitar: (Int) -> Unit, guardar: (Boolean) -> Unit, cancelar: () -> Unit, reintentar: () -> Unit,
) {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val editable = !estado.guardando && estado.entradaGuardada == null
    val ref = estado.referencias
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (estado.cargando) item { IndicadorCarga() }
        else if (ref == null) item {
            ErrorCarga(
                estado.error ?: "No se pudieron cargar las opciones.", reintentar
            )
        }
        else {
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    val proveedores =
                        ref.proveedores.filter { it.activo }.map { it.id to it.nombre }
                    val bodegas = ref.bodegas.filter { it.activo }.map { it.id to it.nombre }
                    SelectorGim(
                        "Proveedor",
                        estado.proveedorId,
                        proveedores,
                        proveedor,
                        habilitado = editable
                    )
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth >= 284.dp && LocalDensity.current.fontScale <= 1.3f) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                SelectorGim(
                                    "Bodega", estado.bodegaId, bodegas, bodega,
                                    habilitado = editable, modifier = Modifier.weight(1f)
                                )
                                CampoGim(
                                    "Documento", estado.documento, documento, Modifier.weight(1f),
                                    habilitado = editable, sugerencia = "Opcional"
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectorGim(
                                    "Bodega",
                                    estado.bodegaId,
                                    bodegas,
                                    bodega,
                                    habilitado = editable
                                )
                                CampoGim(
                                    "Documento", estado.documento, documento,
                                    habilitado = editable, sugerencia = "Opcional"
                                )
                            }
                        }
                    }
                    if (proveedores.isEmpty() || bodegas.isEmpty()) {
                        Text(
                            "Se requiere un proveedor activo y una bodega activa.",
                            color = Pizarra
                        )
                    }
                }
            }
            item { Text("Productos", style = MaterialTheme.typography.titleLarge) }
            items(estado.lineas, key = { it.producto.id }) { linea ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(linea.producto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(linea.producto.sku, color = Pizarra)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            linea.cantidad,
                            { editar(linea.copy(cantidad = it)) },
                            Modifier.weight(1f),
                            label = { Text("Cantidad") },
                            singleLine = true,
                            enabled = editable,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            linea.costo,
                            { editar(linea.copy(costo = it)) },
                            Modifier.weight(1f),
                            label = { Text("Costo unitario") },
                            singleLine = true,
                            enabled = editable,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    TextButton(
                        onClick = { quitar(linea.producto.id) },
                        enabled = editable
                    ) { Text("Quitar producto") }
                }
            }
            item {
                OutlinedButton(
                    onClick = agregar,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("+ Agregar producto") }
            }
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(
                        "Total · ${estado.total.pesos()}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                estado.error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { guardar(false) },
                        enabled = editable,
                        modifier = Modifier.weight(1f)
                    ) { Text("Guardar borrador") }
                    Button(
                        onClick = { confirmar = true },
                        enabled = editable,
                        modifier = Modifier.weight(1f)
                    ) { Text("Confirmar entrada") }
                }
                if (estado.guardando) IndicadorCarga()
            }
        }
        item { TextButton(onClick = cancelar, enabled = editable) { Text("Cancelar") } }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text("Confirmar entrada") },
        text = { Text("Los productos se sumarán al stock de la bodega seleccionada.") },
        confirmButton = {
            TextButton(onClick = {
                confirmar = false; guardar(true)
            }) { Text("Confirmar") }
        },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Volver") } },
    )
}

@Composable
fun SelectorProductosEntrada(
    estado: SelectorProductoUiState,
    agregados: Set<Int>,
    buscar: (String) -> Unit,
    elegir: (Producto) -> Unit,
    mas: () -> Unit,
    reintentar: () -> Unit,
    cerrar: () -> Unit,
    existencias: Map<Int, BigDecimal>? = null,
) {
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("Agregar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    estado.buscar, buscar, Modifier.fillMaxWidth(),
                    label = { Text("Nombre o SKU") }, singleLine = true
                )
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    items(estado.productos, key = { it.id }) { producto ->
                        val agregado = producto.id in agregados
                        val disponible = existencias?.let { it[producto.id] ?: BigDecimal.ZERO }
                        val etiqueta = when {
                            agregado -> "${producto.nombre} · agregado"
                            disponible != null -> "${producto.nombre} · ${producto.sku} · ${disponible.cantidad()} disponibles"
                            else -> "${producto.nombre} · ${producto.sku}"
                        }
                        TextButton(
                            onClick = { elegir(producto) },
                            enabled = !agregado && (disponible == null || disponible > BigDecimal.ZERO)
                        ) {
                            Text(etiqueta)
                        }
                    }
                    if (estado.cargando) item { IndicadorCarga() }
                    estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
                    if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
                    if (!estado.cargando && estado.error == null && estado.productos.isEmpty()) item {
                        Text(
                            "No se encontraron productos activos."
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = cerrar) { Text("Cerrar") } },
    )
}
