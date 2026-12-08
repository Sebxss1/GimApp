package com.edu.iub.gimapp.ui.movimientos.kardex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.movimientos.FechasMovimiento
import com.edu.iub.gimapp.ui.movimientos.fechaMovimiento
import com.edu.iub.gimapp.ui.movimientos.rotuloMovimiento

@Composable
fun KardexScreen(
    estado: KardexUiState,
    cambiar: (FiltrosMovimientos) -> Unit,
    aplicar: () -> Unit,
    limpiar: () -> Unit,
    reintentar: () -> Unit,
    reintentarBodegas: () -> Unit,
) {
    var verFiltros by rememberSaveable { mutableStateOf(false) }
    val kardex = estado.kardex
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (kardex != null) item {
            TarjetaGim(Modifier.fillMaxWidth()) {
                Text(kardex.nombre, style = MaterialTheme.typography.headlineSmall)
                Text(kardex.sku, color = Pizarra)
                val bodega = estado.bodegas.firstOrNull { it.id == kardex.bodegaId }?.nombre
                Text(
                    bodega
                        ?: if (kardex.bodegaId == null) "Todas las bodegas" else "Bodega #${kardex.bodegaId}"
                )
                Text(
                    "Stock actual · ${kardex.saldoFinal.cantidad()}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        item {
            TextButton(onClick = {
                verFiltros = !verFiltros
            }) { Text(if (verFiltros) "Ocultar filtros" else "Filtros") }
        }
        if (verFiltros) item {
            TarjetaGim(Modifier.fillMaxWidth()) {
                SelectorGim(
                    "Bodega",
                    estado.filtros.bodegaId,
                    estado.bodegas.map { it.id to it.nombre },
                    { cambiar(estado.filtros.copy(bodegaId = it)) },
                    permitirVacio = true
                )
                estado.errorBodegas?.let { ErrorCarga(it, reintentarBodegas) }
                FechasMovimiento(estado.filtros, cambiar)
                estado.errorFiltros?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = aplicar) { Text("Aplicar") }
                    TextButton(onClick = limpiar) { Text("Limpiar") }
                }
            }
        }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        if (kardex != null) {
            if (kardex.movimientos.isEmpty()) item { Text("No hay movimientos en este período.") }
            items(kardex.movimientos, key = { it.id }) { fila ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(fila.tipo.rotuloMovimiento(), style = MaterialTheme.typography.titleMedium)
                    Text(fila.fecha.fechaMovimiento(), color = Pizarra)
                    val saldo = if (kardex.bodegaId == null) fila.saldoTotal else fila.saldoBodega
                    val signo = if (fila.cantidad.signum() > 0) "+" else ""
                    Text("$signo${fila.cantidad.cantidad()} · Saldo tras el movimiento: ${saldo.cantidad()}")
                    fila.observacion?.takeIf { it.isNotBlank() }?.let { Text(it, color = Pizarra) }
                }
            }
        }
    }
}
