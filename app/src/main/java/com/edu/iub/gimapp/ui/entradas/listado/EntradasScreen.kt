package com.edu.iub.gimapp.ui.entradas.listado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.FiltrosEntrada
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.pesos
import com.edu.iub.gimapp.ui.components.SelectorGim

@Composable
fun EntradasScreen(
    estado: EntradasUiState, abrir: (Int) -> Unit, crear: (() -> Unit)?,
    cambiar: (FiltrosEntrada) -> Unit, aplicar: () -> Unit, limpiar: () -> Unit,
    mas: () -> Unit, reintentar: () -> Unit, reintentarReferencias: () -> Unit,
) {
    var verFiltros by rememberSaveable { mutableStateOf(false) }
    val filtros = estado.filtros
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = {
                    verFiltros = !verFiltros
                }) { Text(if (verFiltros) "Ocultar filtros" else "Filtros") }
                if (crear != null) Button(onClick = crear) { Text("+ Nueva entrada") }
            }
        }
        if (verFiltros) item {
            TarjetaGim(Modifier.fillMaxWidth()) {
                SelectorGim(
                    "Estado", filtros.estado, listOf(
                    "borrador" to "Borrador",
                    "confirmada" to "Confirmada",
                    "anulada" to "Anulada",
                ), { cambiar(filtros.copy(estado = it)) }, permitirVacio = true
                )
                SelectorGim(
                    "Proveedor",
                    filtros.proveedorId,
                    estado.referencias.proveedores.map { it.id to it.nombre },
                    { cambiar(filtros.copy(proveedorId = it)) },
                    permitirVacio = true
                )
                SelectorGim(
                    "Bodega",
                    filtros.bodegaId,
                    estado.referencias.bodegas.map { it.id to it.nombre },
                    { cambiar(filtros.copy(bodegaId = it)) },
                    permitirVacio = true
                )
                estado.errorReferencias?.let { mensaje ->
                    ErrorCarga(
                        mensaje,
                        reintentarReferencias
                    )
                }
                OutlinedTextField(
                    filtros.desde,
                    { cambiar(filtros.copy(desde = it)) },
                    Modifier.fillMaxWidth(),
                    label = { Text("Desde (AAAA-MM-DD)") },
                    singleLine = true
                )
                OutlinedTextField(
                    filtros.hasta,
                    { cambiar(filtros.copy(hasta = it)) },
                    Modifier.fillMaxWidth(),
                    label = { Text("Hasta (AAAA-MM-DD)") },
                    singleLine = true
                )
                estado.errorFiltros?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = aplicar) { Text("Aplicar") }
                    TextButton(onClick = limpiar) { Text("Limpiar") }
                }
            }
        }
        items(estado.registros, key = { it.id }) { entrada ->
            TarjetaGim(Modifier
                .fillMaxWidth()
                .clickable { abrir(entrada.id) }) {
                Text(entrada.titulo, style = MaterialTheme.typography.titleMedium)
                val proveedor =
                    estado.referencias.proveedores.firstOrNull { it.id == entrada.proveedorId }?.nombre
                val bodega =
                    estado.referencias.bodegas.firstOrNull { it.id == entrada.bodegaId }?.nombre
                Text(
                    "${entrada.fecha.take(10)} · ${entrada.estado.replaceFirstChar { it.uppercase() }}",
                    color = Pizarra
                )
                val etiquetas = listOfNotNull(proveedor, bodega).joinToString(" · ")
                if (etiquetas.isNotEmpty()) Text(etiquetas, color = Pizarra)
                Text(entrada.total.pesos())
            }
        }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        if (!estado.cargando && estado.error == null && estado.registros.isEmpty()) item { Text("No se encontraron entradas.") }
        if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
    }
}
