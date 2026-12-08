package com.edu.iub.gimapp.ui.salidas.detalle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.MotivoSalida
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun SalidaDetalleScreen(
    estado: SalidaDetalleUiState, puedeAnular: Boolean, abrirProducto: (Int) -> Unit,
    anular: (String) -> Unit, recargar: () -> Unit,
) {
    var dialogo by rememberSaveable { mutableStateOf(false) }
    var motivo by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (estado.cargando || estado.anulando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, recargar) } }
        estado.detalle?.let { detalle ->
            val salida = detalle.salida
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(salida.titulo, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${
                            salida.fecha.replace('T', ' ').take(16)
                        } · ${salida.estado.replaceFirstChar { it.uppercase() }}"
                    )
                    val bodega = estado.nombreBodega ?: "#${salida.bodegaId}"
                    Text("Bodega · $bodega", color = Pizarra)
                    Text("Motivo · ${MotivoSalida.titulo(salida.motivo)}", color = Pizarra)
                    Text(
                        "Costo total · ${salida.total.pesos()}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    salida.motivoAnulacion?.let { Text("Motivo de anulación · $it") }
                }
            }
            item { Text("Productos", style = MaterialTheme.typography.titleLarge) }
            items(detalle.lineas, key = { it.id }) { linea ->
                TarjetaGim(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !estado.anulando) { abrirProducto(linea.productoId) }) {
                    Text(linea.productoNombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${linea.cantidad.cantidad()} × ${linea.costoUnitario.pesos(4)}",
                        color = Pizarra
                    )
                    Text((linea.cantidad * linea.costoUnitario).pesos())
                }
            }
            if (puedeAnular && salida.estado == "confirmada") item {
                OutlinedButton(
                    onClick = { dialogo = true },
                    enabled = !estado.anulando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Anular salida")
                }
            }
        }
    }
    if (dialogo) AlertDialog(
        onDismissRequest = { dialogo = false },
        title = { Text("Anular salida") },
        text = {
            OutlinedTextField(
                motivo,
                { motivo = it },
                label = { Text("Motivo de anulación") },
                minLines = 2,
                supportingText = { Text("Entre 5 y 255 caracteres. El stock se devolverá a la bodega.") })
        },
        confirmButton = {
            TextButton(
                onClick = { dialogo = false; anular(motivo) },
                enabled = motivo.trim().length in 5..255
            ) { Text("Anular") }
        },
        dismissButton = { TextButton(onClick = { dialogo = false }) { Text("Cancelar") } },
    )
}
