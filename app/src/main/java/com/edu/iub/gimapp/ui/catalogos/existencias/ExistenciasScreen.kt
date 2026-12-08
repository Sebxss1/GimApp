package com.edu.iub.gimapp.ui.catalogos.existencias

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad

@Composable
fun ExistenciasScreen(
    nombre: String,
    estado: ExistenciasUiState,
    abrirProducto: (Int) -> Unit,
    reintentar: () -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text(nombre, style = MaterialTheme.typography.headlineSmall) }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        if (!estado.cargando && estado.error == null && estado.registros.isEmpty()) {
            item { Text("Esta bodega no tiene existencias registradas.") }
        }
        items(estado.registros, key = { it.productoId }) { fila ->
            TarjetaGim(
                Modifier
                    .fillMaxWidth()
                    .clickable { abrirProducto(fila.productoId) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(fila.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(fila.sku, color = Pizarra)
                    }
                    Text(fila.cantidad.cantidad(), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
