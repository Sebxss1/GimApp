package com.edu.iub.gimapp.ui.movimientos.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.entradas.decimalEntrada
import java.math.BigDecimal

@Composable
fun MovimientoFormularioScreen(
    estado: MovimientoFormularioUiState,
    origen: (Int?) -> Unit,
    destino: (Int?) -> Unit,
    observacion: (String) -> Unit,
    agregar: () -> Unit,
    editar: (LineaFisica) -> Unit,
    quitar: (Int) -> Unit,
    guardar: () -> Unit,
    cancelar: () -> Unit,
    reintentar: () -> Unit,
    reintentarStock: () -> Unit,
) {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val editable = !estado.guardando && estado.guardado == null
    val bodegas = estado.bodegas
    val conteo = estado.esConteo
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (estado.cargando) item { IndicadorCarga() }
        else if (bodegas == null) item {
            ErrorCarga(
                estado.error ?: "No se pudieron cargar las bodegas.", reintentar
            )
        }
        else {
            item {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    SelectorGim(
                        if (conteo) "Bodega" else "Bodega de origen", estado.origen,
                        bodegas.map { it.id to it.nombre }, origen, habilitado = editable
                    )
                    if (!conteo) SelectorGim(
                        "Bodega de destino",
                        estado.destino,
                        bodegas.filter { it.id != estado.origen }.map { it.id to it.nombre },
                        destino,
                        habilitado = editable
                    )
                    if (bodegas.size < (if (conteo) 1 else 2)) Text(
                        if (conteo) "Se requiere una bodega activa." else "Se requieren dos bodegas activas.",
                        color = Pizarra
                    )
                }
            }
            if (estado.cargandoStock) item { IndicadorCarga() }
            estado.errorStock?.let { mensaje -> item { ErrorCarga(mensaje, reintentarStock) } }
            items(estado.lineas, key = { it.producto.id }) { linea ->
                val disponible =
                    estado.existencias?.let { it[linea.producto.id] ?: BigDecimal.ZERO }
                val cantidad = linea.cantidad.decimalEntrada(3)
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(linea.producto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (conteo) "Sistema: ${disponible?.cantidad() ?: "—"}" else "Disponible en origen: ${disponible?.cantidad() ?: "—"}",
                        color = Pizarra
                    )
                    OutlinedTextField(
                        linea.cantidad,
                        { editar(linea.copy(cantidad = it)) },
                        Modifier.fillMaxWidth(),
                        label = { Text(if (conteo) "Cantidad contada" else "Cantidad a trasladar") },
                        singleLine = true,
                        enabled = editable,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    if (conteo && disponible != null && cantidad != null) Text("Diferencia · ${(cantidad - disponible).cantidad()}")
                    TextButton(
                        onClick = { quitar(linea.producto.id) },
                        enabled = editable
                    ) { Text("Quitar producto") }
                }
            }
            item {
                OutlinedButton(
                    onClick = agregar,
                    enabled = editable && estado.existencias != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (conteo) "+ Agregar producto" else "Seleccionar producto")
                }
            }
            if (!conteo) item {
                OutlinedTextField(
                    estado.observacion, observacion, Modifier.fillMaxWidth(),
                    label = { Text("Observación (opcional)") }, enabled = editable
                )
            }
            estado.error?.let { mensaje ->
                item {
                    Text(
                        mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            item {
                Button(
                    onClick = { if (conteo) guardar() else confirmar = true },
                    enabled = editable && estado.existencias != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (estado.guardando) "Guardando…" else if (conteo) "Guardar conteo" else "Trasladar")
                }
            }
        }
        item { TextButton(onClick = cancelar, enabled = editable) { Text("Cancelar") } }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false }, title = { Text("Confirmar traslado") },
        text = { Text("El stock saldrá de la bodega de origen y se sumará a la de destino.") },
        confirmButton = {
            TextButton(onClick = {
                confirmar = false; guardar()
            }) { Text("Confirmar") }
        },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Volver") } },
    )
}
