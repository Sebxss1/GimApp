package com.edu.iub.gimapp.ui.productos.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.Ambar
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun ProductoDetalleScreen(
    estado: ProductoDetalleUiState,
    reintentar: () -> Unit,
    editar: (() -> Unit)?,
    kardex: () -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        estado.detalle?.let { detalle ->
            val producto = detalle.producto
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(producto.nombre, style = MaterialTheme.typography.headlineSmall)
                            Text(producto.sku, color = Pizarra)
                        }
                        Text(
                            producto.stockTotal.cantidad(),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    if (!producto.activo) Text("Inactivo", color = Pizarra)
                    if (producto.activo && producto.stockTotal <= producto.stockMinimo) {
                        Text("En o bajo el mínimo", color = Ambar)
                    }
                    producto.descripcion?.takeIf { it.isNotBlank() }?.let { Text(it) }
                    Text("Stock mínimo · ${producto.stockMinimo.cantidad()}")
                    Text("Costo promedio · ${producto.costoPromedio.pesos(4)}")
                    Text("Precio de venta · ${producto.precioVenta.pesos()}")
                    OutlinedButton(
                        onClick = kardex,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ver kardex") }
                    if (editar != null) {
                        OutlinedButton(onClick = editar, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Editar producto"
                            )
                        }
                    }
                }
            }
            item { Text("Existencias por bodega", style = MaterialTheme.typography.titleLarge) }
            if (detalle.existencias.isEmpty()) item { Text("Este producto no tiene existencias registradas.") }
            items(detalle.existencias, key = { it.bodegaId }) { existencia ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(existencia.bodegaNombre, modifier = Modifier.weight(1f))
                        Text(existencia.cantidad.cantidad())
                    }
                }
            }
        }
    }
}
