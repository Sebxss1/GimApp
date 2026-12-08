package com.edu.iub.gimapp.ui.panel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.Usuario
import com.edu.iub.gimapp.ui.components.Ambar
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun PanelScreen(
    usuario: Usuario, estado: PanelUiState, abrirProducto: (Int) -> Unit,
    abrirReportes: () -> Unit, abrirAlertas: () -> Unit, recargar: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Hola, ${usuario.nombre}", style = MaterialTheme.typography.headlineMedium)
            Text(usuario.rol.replaceFirstChar { it.uppercase() }, color = Pizarra)
        }
        item { OutlinedButton(onClick = abrirReportes) { Text("Ver reportes") } }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, recargar) } }
        estado.panel?.let { panel ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Indicador(
                        "Productos activos",
                        panel.productosActivos.toString(),
                        Modifier.weight(1f)
                    )
                    Indicador(
                        "Valor del inventario",
                        panel.valorInventario.pesos(0),
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Indicador(
                        "En o bajo el mínimo",
                        panel.productosBajoMinimo.toString(),
                        Modifier.weight(1f)
                    )
                    Indicador(
                        "Movimientos hoy",
                        panel.movimientosHoy.toString(),
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Alertas de stock",
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = abrirAlertas) { Text("Ver todas") }
                }
            }
            if (panel.alertas.isEmpty()) item { Text("No hay alertas de stock.") }
            items(panel.alertas, key = { "alerta-${it.productoId}" }) { alerta ->
                TarjetaGim(
                    Modifier
                        .fillMaxWidth()
                        .clickable { abrirProducto(alerta.productoId) }) {
                    Text(alerta.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Stock ${alerta.stockTotal.cantidad()} · mínimo ${alerta.stockMinimo.cantidad()}",
                        color = Ambar
                    )
                }
            }
            item { Text("Últimos movimientos", style = MaterialTheme.typography.titleLarge) }
            if (panel.ultimosMovimientos.isEmpty()) item { Text("Aún no hay movimientos.") }
            items(panel.ultimosMovimientos, key = { "movimiento-${it.id}" }) { movimiento ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(
                        movimiento.tipo.replace('_', ' ').replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "${movimiento.cantidad.cantidad()} · ${
                            movimiento.fecha.replace('T', ' ').take(16)
                        }", color = Pizarra
                    )
                }
            }
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, modifier: Modifier) {
    TarjetaGim(modifier) {
        Text(titulo, color = Pizarra, style = MaterialTheme.typography.labelMedium)
        Text(valor, style = MaterialTheme.typography.titleLarge)
    }
}
