package com.edu.iub.gimapp.ui.usuarios.clave

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.usuarios.ClaveCampo

@Composable
fun UsuarioClaveScreen(
    estado: UsuarioClaveUiState, nombre: String, propia: Boolean, permitido: Boolean,
    cambiar: (UsuarioClaveUiState) -> Unit, guardar: () -> Unit, volver: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            !permitido -> Text(
                "No tienes permiso para modificar esta contraseña.",
                color = MaterialTheme.colorScheme.error
            )

            estado.guardado -> {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text(
                        if (propia) "Contraseña actualizada" else "Contraseña restablecida",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!propia) Text("La cuenta puede iniciar sesión con su nueva contraseña.")
                }
                Button(onClick = volver, modifier = Modifier.fillMaxWidth()) { Text("Listo") }
            }

            else -> {
                if (!propia) Text(nombre, style = MaterialTheme.typography.titleLarge)
                val editable = !estado.guardando
                if (propia) ClaveCampo("Contraseña actual", estado.actual, editable) {
                    cambiar(
                        estado.copy(actual = it)
                    )
                }
                ClaveCampo(
                    "Contraseña nueva",
                    estado.nueva,
                    editable
                ) { cambiar(estado.copy(nueva = it)) }
                ClaveCampo("Confirma la contraseña nueva", estado.repetir, editable) {
                    cambiar(
                        estado.copy(repetir = it)
                    )
                }
                Text("Mínimo 8 caracteres.", color = Pizarra)
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(onClick = guardar, enabled = editable, modifier = Modifier.fillMaxWidth()) {
                    Text(if (estado.guardando) "Guardando…" else if (propia) "Cambiar contraseña" else "Restablecer contraseña")
                }
            }
        }
    }
}
