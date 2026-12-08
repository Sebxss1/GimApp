package com.edu.iub.gimapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectorGim(
    etiqueta: String, seleccionado: T?, opciones: List<Pair<T, String>>,
    alElegir: (T?) -> Unit, permitirVacio: Boolean = false, habilitado: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var abierto by remember { mutableStateOf(false) }
    val disponible = habilitado && opciones.isNotEmpty()
    val nombre = opciones.firstOrNull { it.first == seleccionado }?.second
    val expandido = abierto && disponible
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        EtiquetaCampo(etiqueta)
        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { if (disponible) abierto = it },
        ) {
            OutlinedTextField(
                value = nombre.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = disponible,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = disponible
                    )
                    .semantics { contentDescription = etiqueta },
                placeholder = { Text(if (permitirVacio) "Todos" else if (opciones.isEmpty()) "Sin opciones" else "Seleccionar") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                shape = formaCampo,
                colors = coloresCampo(),
            )
            ExposedDropdownMenu(expanded = expandido, onDismissRequest = { abierto = false }) {
                if (permitirVacio) DropdownMenuItem(
                    text = { Text("Todos") },
                    onClick = { alElegir(null); abierto = false },
                )
                opciones.forEach { (id, titulo) ->
                    DropdownMenuItem(
                        text = { Text(titulo) },
                        onClick = { alElegir(id); abierto = false },
                    )
                }
            }
        }
    }
}

@Composable
fun CampoGim(
    etiqueta: String, valor: String, cambiar: (String) -> Unit,
    modifier: Modifier = Modifier, habilitado: Boolean = true, sugerencia: String? = null,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        EtiquetaCampo(etiqueta)
        OutlinedTextField(
            value = valor, onValueChange = cambiar, enabled = habilitado, singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = etiqueta },
            placeholder = { sugerencia?.let { Text(it) } },
            shape = formaCampo, colors = coloresCampo(),
        )
    }
}

private val formaCampo = RoundedCornerShape(14.dp)

@Composable
private fun EtiquetaCampo(etiqueta: String) {
    Text(etiqueta, color = Pizarra, style = MaterialTheme.typography.labelMedium)
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Papel,
    unfocusedContainerColor = Papel,
    disabledContainerColor = Papel,
    unfocusedBorderColor = Contorno,
    focusedBorderColor = MaterialTheme.colorScheme.secondary,
    disabledBorderColor = Contorno,
)
