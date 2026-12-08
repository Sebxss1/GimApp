package com.edu.iub.gimapp.ui.catalogos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogosScreen(
    estado: CatalogosUiState,
    puedeAdministrar: Boolean,
    elegirTipo: (TipoCatalogo) -> Unit,
    abrirBodega: (Int, String) -> Unit,
    editar: (RegistroCatalogo?) -> Unit,
    cambiar: (EdicionCatalogo) -> Unit,
    cancelar: () -> Unit,
    guardar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoCatalogo.entries.forEach { tipo ->
                FilterChip(
                    selected = tipo == estado.tipo,
                    onClick = { elegirTipo(tipo) },
                    label = { Text(tipo.titulo) },
                )
            }
        }
        if (puedeAdministrar) {
            Button(
                onClick = { editar(null) }, enabled = !estado.cargando && estado.error == null,
                modifier = Modifier.align(Alignment.End),
            ) { Text("Agregar ${estado.tipo.nombreRegistro()}") }
        }
        if (estado.cargando) IndicadorCarga()
        estado.error?.let { ErrorCarga(it) { elegirTipo(estado.tipo) } }
        if (!estado.cargando && estado.error == null && estado.registros.isEmpty()) {
            Text("No hay registros en este catálogo.")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(estado.registros, key = { it.id }) { registro ->
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            registro.nombre,
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(if (registro.activo) "Activo" else "Inactivo", color = Pizarra)
                    }
                    (registro.abreviatura ?: registro.ubicacion)?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Pizarra)
                    }
                    if (estado.tipo == TipoCatalogo.BODEGA || puedeAdministrar) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (estado.tipo == TipoCatalogo.BODEGA) {
                                TextButton(onClick = {
                                    abrirBodega(
                                        registro.id,
                                        registro.nombre
                                    )
                                }) { Text("Ver existencias") }
                            }
                            if (puedeAdministrar) {
                                TextButton(onClick = { editar(registro) }) { Text("Editar") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (puedeAdministrar) estado.edicion?.let {
        EditorCatalogo(estado.tipo, it, cambiar, cancelar, guardar)
    }
}

@Composable
private fun EditorCatalogo(
    tipo: TipoCatalogo,
    edicion: EdicionCatalogo,
    cambiar: (EdicionCatalogo) -> Unit,
    cancelar: () -> Unit,
    guardar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text("${if (edicion.id == null) "Agregar" else "Editar"} ${tipo.nombreRegistro()}") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    edicion.nombre, { cambiar(edicion.copy(nombre = it)) }, Modifier.fillMaxWidth(),
                    label = { Text("Nombre") }, singleLine = true, enabled = !edicion.guardando,
                )
                if (tipo != TipoCatalogo.CATEGORIA) {
                    OutlinedTextField(
                        edicion.detalle,
                        { cambiar(edicion.copy(detalle = it)) },
                        Modifier.fillMaxWidth(),
                        label = { Text(if (tipo == TipoCatalogo.UNIDAD) "Abreviatura" else "Ubicación (opcional)") },
                        singleLine = true,
                        enabled = !edicion.guardando,
                    )
                }
                if (edicion.id != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (edicion.activo) "Activo" else "Inactivo", Modifier.weight(1f))
                        Switch(
                            edicion.activo,
                            { cambiar(edicion.copy(activo = it)) },
                            enabled = !edicion.guardando
                        )
                    }
                }
                edicion.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = guardar, enabled = !edicion.guardando) {
                Text(if (edicion.guardando) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = cancelar,
                enabled = !edicion.guardando
            ) { Text("Cancelar") }
        },
    )
}

private fun TipoCatalogo.nombreRegistro() = when (this) {
    TipoCatalogo.CATEGORIA -> "categoría"
    TipoCatalogo.UNIDAD -> "unidad"
    TipoCatalogo.BODEGA -> "bodega"
}
