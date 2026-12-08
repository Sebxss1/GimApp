package com.edu.iub.gimapp.ui.reportes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import com.edu.iub.gimapp.domain.model.AgrupacionExistencias
import com.edu.iub.gimapp.domain.model.ItemRotacion
import com.edu.iub.gimapp.domain.model.PeriodoReporte
import com.edu.iub.gimapp.ui.components.Ambar
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos
import java.math.BigDecimal
import java.math.MathContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportesScreen(
    estado: ReportesUiState, abrirProducto: (Int) -> Unit, seccion: (SeccionReportes) -> Unit,
    agrupar: (AgrupacionExistencias) -> Unit, cambiarPeriodo: (PeriodoReporte) -> Unit,
    aplicar: () -> Unit, limpiar: () -> Unit, mas: () -> Unit, reintentar: () -> Unit,
) {
    var expandido by rememberSaveable(estado.agrupacion) { mutableStateOf<Int?>(null) }
    val periodo = estado.periodo
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SeccionReportes.entries.forEach {
                    FilterChip(it == estado.seccion, { seccion(it) }, label = { Text(it.etiqueta) })
                }
            }
        }
        if (estado.seccion == SeccionReportes.EXISTENCIAS) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AgrupacionExistencias.entries.forEach {
                        FilterChip(
                            it == estado.agrupacion,
                            { agrupar(it) },
                            label = { Text(it.etiqueta) })
                    }
                }
            }
        }
        if (estado.seccion == SeccionReportes.MOVIMIENTOS || estado.seccion == SeccionReportes.ROTACION) {
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text("Período", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        periodo.desde,
                        { cambiarPeriodo(periodo.copy(desde = it.trim())) },
                        Modifier.fillMaxWidth(),
                        label = { Text("Desde (AAAA-MM-DD)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        periodo.hasta,
                        { cambiarPeriodo(periodo.copy(hasta = it.trim())) },
                        Modifier.fillMaxWidth(),
                        label = { Text("Hasta (AAAA-MM-DD)") },
                        singleLine = true
                    )
                    estado.errorPeriodo?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = aplicar) { Text("Aplicar") }
                        TextButton(onClick = limpiar) { Text("Limpiar") }
                    }
                    val aplicado = estado.periodoAplicado
                    Text(
                        when {
                            aplicado.desde.isNotEmpty() && aplicado.hasta.isNotEmpty() -> "Período aplicado: ${aplicado.desde} a ${aplicado.hasta}"
                            aplicado.desde.isNotEmpty() -> "Período aplicado desde ${aplicado.desde}"
                            aplicado.hasta.isNotEmpty() -> "Período aplicado hasta ${aplicado.hasta}"
                            else -> "Todo el historial"
                        },
                        color = Pizarra,
                    )
                }
            }
        }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        estado.existencias?.let { reporte ->
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text("Valor del inventario", color = Pizarra)
                    Text(
                        reporte.totalGeneral.pesos(),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
            if (reporte.grupos.isEmpty()) item { Text("No hay existencias registradas.") }
            reporte.grupos.forEach { grupo ->
                item(key = "grupo-${grupo.id}") {
                    TarjetaGim(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandido = if (expandido == grupo.id) null else grupo.id
                            }) {
                        FilaValor(grupo.nombre, grupo.valor.pesos())
                        Barra(grupo.valor, reporte.totalGeneral)
                        Text(
                            if (expandido == grupo.id) "Ocultar productos" else "Ver productos (${grupo.productos.size})",
                            color = Pizarra
                        )
                    }
                }
                if (expandido == grupo.id) items(
                    grupo.productos,
                    key = { "existencia-${grupo.id}-${it.productoId}" }) { producto ->
                    TarjetaGim(
                        Modifier
                            .fillMaxWidth()
                            .clickable { abrirProducto(producto.productoId) }) {
                        FilaValor(producto.nombre, producto.valor.pesos())
                        Text(
                            "${producto.sku} · Cantidad: ${producto.cantidad.cantidad()}",
                            color = Pizarra
                        )
                        Text("Costo promedio · ${producto.costoPromedio.pesos(4)}", color = Pizarra)
                    }
                }
            }
        }
        estado.movimientos?.let { reporte ->
            val totales = listOf(
                "Entradas" to reporte.entradas,
                "Salidas" to reporte.salidas,
                "Traslados" to reporte.traslados,
                "Ajustes y anulaciones de ajuste" to reporte.ajustes
            )
            items(totales, key = { it.first }) { (titulo, total) ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    FilaValor(titulo, total.valorTotal.pesos())
                    Text(
                        "Movimientos: ${total.movimientos} · Cantidad registrada: ${total.cantidadTotal.cantidad()}",
                        color = Pizarra
                    )
                }
            }
        }
        estado.rotacion?.let { reporte ->
            ranking("Mayor rotación", "mayor", reporte.mayorRotacion, abrirProducto)
            ranking("Menor rotación", "menor", reporte.menorRotacion, abrirProducto)
        }
        if (estado.seccion == SeccionReportes.ALERTAS) {
            if (estado.alertas.isEmpty() && !estado.cargando && estado.error == null) {
                item { Text("No hay productos en o por debajo del stock mínimo.") }
            }
            items(estado.alertas, key = { it.productoId }) { alerta ->
                TarjetaGim(Modifier
                    .fillMaxWidth()
                    .clickable { abrirProducto(alerta.productoId) }) {
                    FilaValor(
                        alerta.nombre,
                        if (alerta.stockTotal.signum() == 0) "Agotado" else "Reponer"
                    )
                    Text(
                        "Stock ${alerta.stockTotal.cantidad()} · mínimo ${alerta.stockMinimo.cantidad()}",
                        color = Ambar
                    )
                    if (alerta.stockMinimo.signum() > 0) Barra(
                        alerta.stockTotal,
                        alerta.stockMinimo
                    )
                }
            }
            if (estado.hayMasAlertas) item { TextButton(onClick = mas) { Text("Cargar más alertas") } }
        }
    }
}

private fun LazyListScope.ranking(
    titulo: String,
    prefijo: String,
    filas: List<ItemRotacion>,
    abrir: (Int) -> Unit
) {
    item(key = prefijo) { Text(titulo, style = MaterialTheme.typography.titleLarge) }
    if (filas.isEmpty()) item { Text("No hay productos activos para el reporte.") }
    val maximo = filas.maxOfOrNull { it.cantidadDespachada } ?: BigDecimal.ZERO
    items(filas, key = { "$prefijo-${it.productoId}" }) { fila ->
        TarjetaGim(Modifier
            .fillMaxWidth()
            .clickable { abrir(fila.productoId) }) {
            FilaValor(fila.nombre, fila.cantidadDespachada.cantidad())
            Text("${fila.sku} · Cantidad despachada", color = Pizarra)
            if (maximo.signum() > 0) Barra(fila.cantidadDespachada, maximo)
        }
    }
}

@Composable
private fun FilaValor(titulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Barra(valor: BigDecimal, maximo: BigDecimal) {
    val proporcion = if (maximo.signum() > 0) valor.divide(maximo, MathContext.DECIMAL64).toFloat()
        .coerceIn(0f, 1f) else 0f
    LinearProgressIndicator(progress = { proporcion }, modifier = Modifier.fillMaxWidth())
}
