package com.edu.iub.gimapp.ui.proveedores.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga

@Composable
fun ProveedorFormularioScreen(
    estado: ProveedorFormularioUiState, cambiar: (CamposProveedor) -> Unit,
    guardar: () -> Unit, cancelar: () -> Unit, reintentar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val editable = !estado.guardando && !estado.guardado
        if (estado.cargando) IndicadorCarga()
        else if (!estado.listo) ErrorCarga(
            estado.error ?: "No se pudo cargar el proveedor.",
            reintentar
        )
        else {
            val p = estado.campos
            Campo("Nombre", p.nombre, editable) { cambiar(p.copy(nombre = it)) }
            Campo("NIT", p.nit, editable) { cambiar(p.copy(nit = it)) }
            Campo("Contacto (opcional)", p.contacto, editable) { cambiar(p.copy(contacto = it)) }
            Campo("Teléfono (opcional)", p.telefono, editable, KeyboardType.Phone) {
                cambiar(
                    p.copy(
                        telefono = it
                    )
                )
            }
            Campo("Correo (opcional)", p.correo, editable, KeyboardType.Email) {
                cambiar(
                    p.copy(
                        correo = it
                    )
                )
            }
            if (estado.editando) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (p.activo) "Proveedor activo" else "Proveedor inactivo",
                        Modifier.weight(1f)
                    )
                    Switch(p.activo, { cambiar(p.copy(activo = it)) }, enabled = editable)
                }
            }
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = guardar, enabled = editable, modifier = Modifier.fillMaxWidth()) {
                Text(if (estado.guardando) "Guardando…" else "Guardar proveedor")
            }
        }
        OutlinedButton(
            onClick = cancelar,
            enabled = editable,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cancelar") }
    }
}

@Composable
private fun Campo(
    etiqueta: String, valor: String, editable: Boolean, teclado: KeyboardType = KeyboardType.Text,
    cambiar: (String) -> Unit,
) {
    OutlinedTextField(
        valor, cambiar, Modifier.fillMaxWidth(), label = { Text(etiqueta) }, enabled = editable,
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = teclado),
    )
}
