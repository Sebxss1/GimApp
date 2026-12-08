package com.edu.iub.gimapp.ui.salidas.formulario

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
import com.edu.iub.gimapp.domain.model.MotivoSalida
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.cantidad
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.entradas.decimalEntrada
import java.math.BigDecimal

@Composable
fun SalidaFormularioScreen(
    estado: SalidaFormularioUiState, bodega: (Int?) -> Unit, motivo: (MotivoSalida?) -> Unit,
    documento: (String) -> Unit, agregar: () -> Unit, editar: (LineaFormularioSalida) -> Unit,
    quitar: (Int) -> Unit, guardar: () -> Unit, cancelar: () -> Unit,
    reintentar: () -> Unit, reintentarExistencias: () -> Unit,
) {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val editable = !estado.guardando && estado.salidaGuardada == null
    val bodegas = estado.bodegas
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                        "Bodega",
                        estado.bodegaId,
                        bodegas.map { it.id to it.nombre },
                        bodega,
                        habilitado = editable
                    )
                    if (bodegas.isEmpty()) Text("Se requiere una bodega activa.", color = Pizarra)
                    SelectorGim(
                        "Motivo",
                        estado.motivo,
                        MotivoSalida.entries.map { it to it.titulo },
                        motivo,
                        habilitado = editable
                    )
                    OutlinedTextField(
                        estado.documento,
                        documento,
                        Modifier.fillMaxWidth(),
                        label = { Text("Documento (opcional)") },
                        enabled = editable,
                        singleLine = true
                    )
                }
            }
            item { Text("Productos", style = MaterialTheme.typography.titleLarge) }
            if (estado.bodegaId == null) item {
                Text(
                    "Selecciona una bodega para consultar su stock.",
                    color = Pizarra
                )
            }
            if (estado.cargandoExistencias) item { IndicadorCarga() }
            estado.errorExistencias?.let { mensaje ->
                item {
                    ErrorCarga(
                        mensaje,
                        reintentarExistencias
                    )
                }
            }
            items(estado.lineas, key = { it.producto.id }) { linea ->
                val disponible =
                    estado.existencias?.let { it[linea.producto.id] ?: BigDecimal.ZERO }
                val excede = disponible != null && (linea.cantidad.decimalEntrada(3)
                    ?: BigDecimal.ZERO) > disponible
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(linea.producto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${linea.producto.sku} · Disponible: ${disponible?.cantidad() ?: "—"}",
                        color = Pizarra
                    )
                    OutlinedTextField(
                        linea.cantidad,
                        { editar(linea.copy(cantidad = it)) },
                        Modifier.fillMaxWidth(),
                        label = { Text("Cantidad") },
                        singleLine = true,
                        enabled = editable,
                        isError = excede,
                        supportingText = { if (excede) Text("Supera el stock de esta bodega.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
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
                    Text("+ Agregar producto")
                }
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
                    onClick = { confirmar = true },
                    enabled = editable && estado.existencias != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (estado.guardando) "Guardando…" else "Confirmar salida")
                }
            }
        }
        item { TextButton(onClick = cancelar, enabled = editable) { Text("Cancelar") } }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text("Confirmar salida") },
        text = { Text("Las cantidades se descontarán del stock de la bodega seleccionada.") },
        confirmButton = {
            TextButton(onClick = {
                confirmar = false; guardar()
            }) { Text("Confirmar") }
        },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Volver") } },
    )
}
