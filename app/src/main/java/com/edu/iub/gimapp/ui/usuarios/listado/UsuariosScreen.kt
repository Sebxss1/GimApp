package com.edu.iub.gimapp.ui.usuarios.listado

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.CuentaUsuario
import com.edu.iub.gimapp.domain.model.RolUsuario
import com.edu.iub.gimapp.domain.model.Usuario
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.usuarios.ClaveCampo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsuariosScreen(
    estado: UsuariosUiState, actual: Usuario, abrirClave: (Int, String) -> Unit,
    editar: (CuentaUsuario?) -> Unit, cambiar: (EdicionUsuario) -> Unit,
    cancelar: () -> Unit, guardar: () -> Unit, mas: () -> Unit, reintentar: () -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Button(
                onClick = { editar(null) },
                enabled = !estado.cargando
            ) { Text("+ Nuevo usuario") }
        }
        estado.mensaje?.let { mensaje ->
            item {
                Text(
                    mensaje,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        items(estado.cuentas, key = { it.id }) { usuario ->
            TarjetaGim(Modifier.fillMaxWidth()) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(usuario.correo, color = Pizarra)
                val rol = RolUsuario.deCodigo(usuario.rol)?.etiqueta ?: usuario.rol
                val estadoCuenta = if (usuario.activo) "Activo" else "Inactivo"
                Text("$rol · $estadoCuenta")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { editar(usuario) },
                        enabled = !estado.cargando
                    ) { Text("Editar") }
                    TextButton(onClick = { abrirClave(usuario.id, usuario.nombre) }) {
                        Text(if (usuario.id == actual.id) "Cambiar contraseña" else "Restablecer contraseña")
                    }
                }
            }
        }
        if (estado.cargando) item { IndicadorCarga() }
        estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
        if (!estado.cargando && estado.error == null && estado.cuentas.isEmpty()) item { Text("No hay usuarios registrados.") }
        if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
    }
    estado.edicion?.let { EditorUsuario(it, actual, cambiar, cancelar, guardar) }
}

@Composable
private fun EditorUsuario(
    edicion: EdicionUsuario, actual: Usuario, cambiar: (EdicionUsuario) -> Unit,
    cancelar: () -> Unit, guardar: () -> Unit,
) {
    val editable = !edicion.guardando
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(if (edicion.id == null) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    edicion.nombre, { cambiar(edicion.copy(nombre = it)) }, Modifier.fillMaxWidth(),
                    label = { Text("Nombre") }, enabled = editable, singleLine = true,
                )
                OutlinedTextField(
                    edicion.correo, { cambiar(edicion.copy(correo = it)) }, Modifier.fillMaxWidth(),
                    label = { Text("Correo") }, enabled = editable, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                SelectorGim(
                    "Rol", edicion.rol, RolUsuario.entries.map { it to it.etiqueta },
                    { cambiar(edicion.copy(rol = it)) }, habilitado = editable
                )
                if (edicion.id == null) {
                    ClaveCampo(
                        "Contraseña inicial",
                        edicion.clave,
                        editable
                    ) { cambiar(edicion.copy(clave = it)) }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (edicion.activo) "Cuenta activa" else "Cuenta inactiva",
                            Modifier.weight(1f)
                        )
                        Switch(
                            edicion.activo,
                            { cambiar(edicion.copy(activo = it)) },
                            enabled = editable
                        )
                    }
                    if (edicion.id == actual.id && (!edicion.activo || edicion.rol?.codigo != actual.rol)) {
                        Text(
                            "Si se aplica el cambio a tu cuenta, se cerrará tu sesión.",
                            color = Pizarra
                        )
                    }
                }
                edicion.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = guardar,
                enabled = editable
            ) { Text(if (edicion.guardando) "Guardando…" else "Guardar") }
        },
        dismissButton = { TextButton(onClick = cancelar, enabled = editable) { Text("Cancelar") } },
    )
}
