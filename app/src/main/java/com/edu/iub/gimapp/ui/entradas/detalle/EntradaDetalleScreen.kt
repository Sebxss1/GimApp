package com.edu.iub.gimapp.ui.entradas.detalle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun EntradaDetalleScreen(
    estado: EntradaDetalleUiState, puedeConfirmar: Boolean, puedeAnular: Boolean,
    abrirProducto: (Int) -> Unit, confirmar: () -> Unit, anular: (String) -> Unit,
    recargar: () -> Unit,
) {
    var dialogo by rememberSaveable { mutableStateOf<String?>(null) }
    var motivo by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (estado.cargando || estado.operando) item { IndicadorCarga() }
        val detalle = estado.detalle
        estado.error?.let { mensaje ->
            item { ErrorCarga(mensaje, recargar) }
        }
        if (detalle != null) {
            val entrada = detalle.entrada
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(entrada.titulo, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${
                            entrada.fecha.replace('T', ' ').take(16)
                        } · ${entrada.estado.replaceFirstChar { it.uppercase() }}"
                    )
                    val proveedor =
                        estado.referencias.proveedores.firstOrNull { it.id == entrada.proveedorId }?.nombre
                    val bodega =
                        estado.referencias.bodegas.firstOrNull { it.id == entrada.bodegaId }?.nombre
                    Text("Proveedor · ${proveedor ?: "#${entrada.proveedorId}"}", color = Pizarra)
                    Text("Bodega · ${bodega ?: "#${entrada.bodegaId}"}", color = Pizarra)
                    Text(
                        "Total · ${entrada.total.pesos()}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    entrada.motivoAnulacion?.let { Text("Motivo de anulación · $it") }
                }
            }
            item { Text("Productos", style = MaterialTheme.typography.titleLarge) }
            items(detalle.lineas, key = { it.id }) { linea ->
                TarjetaGim(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !estado.operando) { abrirProducto(linea.productoId) }) {
                    Text(linea.productoNombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${linea.cantidad.cantidad()} × ${linea.costoUnitario.pesos(4)}",
                        color = Pizarra
                    )
                    Text((linea.cantidad * linea.costoUnitario).pesos())
                }
            }
            if (puedeConfirmar && entrada.estado == "borrador") item {
                Button(
                    onClick = { dialogo = "confirmar" },
                    enabled = !estado.operando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirmar borrador")
                }
            }
            if (puedeAnular && entrada.estado == "confirmada") item {
                OutlinedButton(
                    onClick = { dialogo = "anular" },
                    enabled = !estado.operando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Anular entrada")
                }
            }
        }
    }
    dialogo?.let { accion ->
        val anulando = accion == "anular"
        AlertDialog(
            onDismissRequest = { dialogo = null },
            title = { Text(if (anulando) "Anular entrada" else "Confirmar borrador") },
            text = {
                if (anulando) OutlinedTextField(
                    motivo,
                    { motivo = it },
                    label = { Text("Motivo de anulación") },
                    minLines = 2
                )
                else Text("Los productos se sumarán al stock de la bodega.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialogo = null
                        if (anulando) anular(motivo) else confirmar()
                    },
                    enabled = !anulando || motivo.trim().length in 5..255,
                ) { Text(if (anulando) "Anular" else "Confirmar") }
            },
            dismissButton = { TextButton(onClick = { dialogo = null }) { Text("Cancelar") } },
        )
    }
}
