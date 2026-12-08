package com.edu.iub.gimapp.ui.movimientos.listado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.movimientos.FechasMovimiento
import com.edu.iub.gimapp.ui.movimientos.fechaMovimiento
import com.edu.iub.gimapp.ui.movimientos.rotuloMovimiento

private val tipos = listOf(
    "entrada", "salida", "traslado_entrada", "traslado_salida", "ajuste",
    "anulacion_entrada", "anulacion_salida", "anulacion_ajuste"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovimientosScreen(
    estado: MovimientosUiState,
    administra: Boolean,
    puedeRegistrar: Boolean,
    seccion: (SeccionMovimientos) -> Unit,
    abrirConteo: (Int) -> Unit,
    abrirKardex: (Int) -> Unit,
    nuevo: (Boolean) -> Unit,
    cambiar: (FiltrosMovimientos) -> Unit,
    aplicar: () -> Unit,
    limpiar: () -> Unit,
    mas: () -> Unit,
    reintentar: () -> Unit,
    reintentarBodegas: () -> Unit,
) {
    var verFiltros by rememberSaveable { mutableStateOf(false) }
    val seleccion = estado.seccion
    val filtros = estado.filtros
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SeccionMovimientos.entries.filter { administra || it != SeccionMovimientos.AUDITORIA }
                    .forEach {
                        FilterChip(it == seleccion, { seccion(it) }, label = { Text(it.titulo) })
                    }
            }
        }
        if (seleccion == SeccionMovimientos.HISTORIAL) {
            item {
                TextButton(onClick = {
                    verFiltros = !verFiltros
                }) { Text(if (verFiltros) "Ocultar filtros" else "Filtros") }
            }
            if (verFiltros) item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    SelectorGim(
                        "Tipo", filtros.tipo, tipos.map { it to it.rotuloMovimiento() },
                        { cambiar(filtros.copy(tipo = it)) }, permitirVacio = true
                    )
                    SelectorGim(
                        "Bodega",
                        filtros.bodegaId,
                        estado.bodegas.map { it.id to it.nombre },
                        { cambiar(filtros.copy(bodegaId = it)) },
                        permitirVacio = true
                    )
                    estado.errorBodegas?.let { ErrorCarga(it, reintentarBodegas) }
                    FechasMovimiento(filtros, cambiar)
                    estado.errorFiltros?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = aplicar) { Text("Aplicar") }
                        TextButton(onClick = limpiar) { Text("Limpiar") }
                    }
                }
            }
        }
        if (puedeRegistrar && seleccion in listOf(
                SeccionMovimientos.TRASLADOS,
                SeccionMovimientos.CONTEOS
            )
        ) {
            val esConteo = seleccion == SeccionMovimientos.CONTEOS
            item { Button(onClick = { nuevo(esConteo) }) { Text(if (esConteo) "+ Nuevo conteo" else "+ Nuevo traslado") } }
        }
        items(estado.filas, key = { "${seleccion.name}-${it.id}" }) { fila ->
            val producto = fila.productoId
            val accion = when {
                seleccion == SeccionMovimientos.CONTEOS -> {
                    { abrirConteo(fila.id) }
                }

                producto != null -> {
                    { abrirKardex(producto) }
                }

                else -> null
            }
            val modificador = Modifier.fillMaxWidth()
            TarjetaGim(if (accion != null) modificador.clickable(onClick = accion) else modificador) {
                Text(fila.titulo, style = MaterialTheme.typography.titleMedium)
                Text(fila.fecha.fechaMovimiento(), color = Pizarra)
                Text(fila.descripcion)
                fila.detalle?.takeIf { it.isNotBlank() }?.let { Text(it, color = Pizarra) }
                if (producto != null) Text(
                    "Consultar kardex",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        if (!estado.cargando && estado.error == null && estado.filas.isEmpty()) item { Text("No hay registros.") }
        if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
    }
}
