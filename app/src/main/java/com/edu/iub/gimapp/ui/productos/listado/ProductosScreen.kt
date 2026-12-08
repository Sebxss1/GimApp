package com.edu.iub.gimapp.ui.productos.listado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.Ambar
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.Tinta
import com.edu.iub.gimapp.ui.components.cantidad

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductosScreen(
    estado: ProductosUiState, buscar: (String) -> Unit, filtrar: (FiltroProductos) -> Unit,
    abrirProducto: (Int) -> Unit, mas: () -> Unit, reintentar: () -> Unit,
    crearProducto: (() -> Unit)?,
) {
    Column(Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp)) {
        if (crearProducto != null) {
            Button(
                onClick = crearProducto,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(bottom = 8.dp)
            ) {
                Text("+ Nuevo producto")
            }
        }
        OutlinedTextField(
            estado.buscar, buscar, modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Buscar por nombre o SKU") },
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroProductos.entries.forEach { filtro ->
                FilterChip(
                    estado.filtro == filtro,
                    { filtrar(filtro) },
                    label = { Text(filtro.etiqueta) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(estado.productos, key = { it.id }) { producto ->
                val bajoMinimo = producto.activo && producto.stockTotal <= producto.stockMinimo
                TarjetaGim(Modifier
                    .fillMaxWidth()
                    .clickable { abrirProducto(producto.id) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(
                                producto.sku,
                                color = Pizarra,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (!producto.activo) Text(
                                "Inactivo",
                                color = Pizarra,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            producto.stockTotal.cantidad(),
                            color = if (bajoMinimo) Ambar else Tinta,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
            if (estado.cargando) item { IndicadorCarga() }
            estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
            if (!estado.cargando && estado.error == null && estado.productos.isEmpty()) {
                item {
                    Text(
                        "No se encontraron productos.",
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }
            if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
        }
    }
}
