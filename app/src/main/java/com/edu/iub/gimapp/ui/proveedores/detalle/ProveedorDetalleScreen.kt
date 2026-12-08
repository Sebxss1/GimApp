package com.edu.iub.gimapp.ui.proveedores.detalle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.ProductoProveedor
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun ProveedorDetalleScreen(
    estado: ProveedorDetalleUiState,
    editar: (() -> Unit)?,
    abrirProducto: (Int) -> Unit,
    abrirEntrada: (Int) -> Unit,
    abrirAsociacion: ((ProductoProveedor?) -> Unit)?,
    recargarDetalle: () -> Unit,
    cargarCompras: () -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, recargarDetalle) } }
        estado.detalle?.let { detalle ->
            val proveedor = detalle.proveedor
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(proveedor.nombre, style = MaterialTheme.typography.headlineSmall)
                    Text("NIT ${proveedor.nit}", color = Pizarra)
                    Text(if (proveedor.activo) "Activo" else "Inactivo", color = Pizarra)
                    proveedor.contacto?.takeIf { it.isNotBlank() }?.let { Text("Contacto · $it") }
                    proveedor.telefono?.takeIf { it.isNotBlank() }?.let { Text("Teléfono · $it") }
                    proveedor.correo?.takeIf { it.isNotBlank() }?.let { Text("Correo · $it") }
                    if (editar != null) OutlinedButton(onClick = editar) { Text("Editar proveedor") }
                }
            }
            item {
                Text("Productos asociados", style = MaterialTheme.typography.titleLarge)
                if (abrirAsociacion != null) {
                    TextButton(onClick = { abrirAsociacion(null) }) { Text("Asociar producto") }
                }
            }
            if (detalle.productos.isEmpty()) item { Text("Este proveedor no tiene productos asociados.") }
            items(detalle.productos, key = { "producto-${it.productoId}" }) { producto ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(
                        producto.productoNombre, style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable { abrirProducto(producto.productoId) })
                    Text(producto.productoSku, color = Pizarra)
                    Text("Costo de referencia · ${producto.costoReferencia.pesos(4)}")
                    if (abrirAsociacion != null) {
                        TextButton(onClick = { abrirAsociacion(producto) }) { Text("Editar costo") }
                    }
                }
            }
            item { Text("Historial de compras", style = MaterialTheme.typography.titleLarge) }
            if (estado.compras.isEmpty() && !estado.cargandoCompras && estado.errorCompras == null) {
                item { Text("No hay compras registradas.") }
            }
            items(estado.compras, key = { "compra-${it.id}" }) { compra ->
                TarjetaGim(Modifier
                    .fillMaxWidth()
                    .clickable { abrirEntrada(compra.id) }) {
                    Text(compra.documento?.takeIf { it.isNotBlank() } ?: "Entrada #${compra.id}",
                        style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${compra.fecha.take(10)} · ${compra.estado.replaceFirstChar { it.uppercase() }}",
                        color = Pizarra
                    )
                    Text(compra.total.pesos())
                }
            }
            if (estado.cargandoCompras) item { IndicadorCarga() }
            estado.errorCompras?.let { mensaje -> item { ErrorCarga(mensaje, cargarCompras) } }
            if (estado.hayMasCompras) item { TextButton(onClick = cargarCompras) { Text("Cargar más compras") } }
        }
    }
}

@Composable
fun AsociacionDialog(
    estado: AsociacionUiState,
    buscar: (String) -> Unit,
    mas: () -> Unit,
    reintentar: () -> Unit,
    seleccionar: (Producto) -> Unit,
    cambiarCosto: (String) -> Unit,
    cancelar: () -> Unit,
    guardar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text("Producto del proveedor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (estado.productoId == null) {
                    OutlinedTextField(
                        estado.buscar, buscar, Modifier.fillMaxWidth(),
                        label = { Text("Buscar por nombre o SKU") }, singleLine = true
                    )
                    LazyColumn(Modifier.heightIn(max = 200.dp)) {
                        items(estado.opciones, key = { it.id }) { producto ->
                            TextButton(onClick = { seleccionar(producto) }) { Text("${producto.nombre} · ${producto.sku}") }
                        }
                        if (estado.cargando) item { IndicadorCarga() }
                        estado.errorBusqueda?.let { mensaje ->
                            item {
                                ErrorCarga(
                                    mensaje,
                                    reintentar
                                )
                            }
                        }
                        if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
                        if (!estado.cargando && estado.errorBusqueda == null && estado.opciones.isEmpty()) {
                            item { Text("No se encontraron productos activos.") }
                        }
                    }
                } else {
                    Text(estado.productoNombre, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        estado.costo,
                        cambiarCosto,
                        Modifier.fillMaxWidth(),
                        label = { Text("Costo de referencia") },
                        singleLine = true,
                        enabled = !estado.guardando,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = guardar,
                enabled = estado.productoId != null && !estado.guardando
            ) {
                Text(if (estado.guardando) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = cancelar,
                enabled = !estado.guardando
            ) { Text("Cancelar") }
        },
    )
}
