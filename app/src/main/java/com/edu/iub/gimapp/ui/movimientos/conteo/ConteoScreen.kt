package com.edu.iub.gimapp.ui.movimientos.conteo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.movimientos.fechaMovimiento
import com.edu.iub.gimapp.ui.movimientos.rotuloMovimiento

@Composable
fun ConteoScreen(
    estado: ConteoUiState, administra: Boolean, kardex: (Int) -> Unit,
    operar: (Boolean, String) -> Unit, reintentar: () -> Unit,
) {
    var anular by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var motivo by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (estado.cargando || estado.operando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        estado.conteo?.let { conteo ->
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text("Conteo #${conteo.id}", style = MaterialTheme.typography.headlineSmall)
                    val bodega = estado.bodega ?: "Bodega #${conteo.bodegaId}"
                    Text("$bodega · ${conteo.estado.rotuloMovimiento()}")
                    Text(conteo.fecha.fechaMovimiento(), color = Pizarra)
                    conteo.motivoAjuste?.let { Text("Motivo de aprobación · $it") }
                }
            }
            items(conteo.lineas.orEmpty(), key = { it.id }) { linea ->
                TarjetaGim(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !estado.operando) { kardex(linea.productoId) }) {
                    Text(linea.productoNombre, style = MaterialTheme.typography.titleMedium)
                    Text("Sistema al registrar: ${linea.cantidadSistema.cantidad()} · Contado: ${linea.cantidadContada.cantidad()}")
                    Text("Diferencia · ${linea.diferencia.cantidad()}", color = Pizarra)
                }
            }
            if (administra && conteo.estado in listOf("pendiente", "aprobado")) item {
                val aprobado = conteo.estado == "aprobado"
                OutlinedButton(
                    onClick = { anular = aprobado; motivo = "" }, enabled = !estado.operando,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (aprobado) "Anular ajuste" else "Aprobar ajuste") }
            }
        }
    }
    anular?.let { reversar ->
        AlertDialog(
            onDismissRequest = { anular = null },
            title = { Text(if (reversar) "Anular ajuste" else "Aprobar ajuste") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (reversar) "El sistema revertirá el ajuste si el stock resultante lo permite."
                        else "Las existencias de la bodega se ajustarán a las cantidades contadas."
                    )
                    OutlinedTextField(
                        motivo,
                        { motivo = it },
                        label = { Text("Motivo") },
                        minLines = 2,
                        supportingText = { Text("Entre 5 y 255 caracteres.") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { anular = null; operar(reversar, motivo) },
                    enabled = motivo.trim().length in 5..255
                ) {
                    Text(if (reversar) "Anular" else "Aprobar")
                }
            },
            dismissButton = { TextButton(onClick = { anular = null }) { Text("Cancelar") } },
        )
    }
}
