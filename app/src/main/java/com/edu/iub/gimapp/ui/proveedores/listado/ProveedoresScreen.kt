package com.edu.iub.gimapp.ui.proveedores.listado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim

@Composable
fun ProveedoresScreen(
    estado: ProveedoresUiState, buscar: (String) -> Unit, abrir: (Int) -> Unit,
    crear: (() -> Unit)?, mas: () -> Unit, reintentar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (crear != null) {
            Button(
                onClick = crear,
                modifier = Modifier.align(Alignment.End)
            ) { Text("+ Nuevo proveedor") }
        }
        OutlinedTextField(
            estado.buscar,
            buscar,
            Modifier.fillMaxWidth(),
            label = { Text("Buscar por nombre o NIT") },
            singleLine = true,
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(estado.registros, key = { it.id }) { proveedor ->
                TarjetaGim(Modifier
                    .fillMaxWidth()
                    .clickable { abrir(proveedor.id) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            proveedor.nombre,
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!proveedor.activo) Text("Inactivo", color = Pizarra)
                    }
                    Text("NIT ${proveedor.nit}", color = Pizarra)
                }
            }
            if (estado.cargando) item { IndicadorCarga() }
            estado.error?.let { mensaje -> item { ErrorCarga(mensaje, reintentar) } }
            if (!estado.cargando && estado.error == null && estado.registros.isEmpty()) {
                item { Text("No se encontraron proveedores.") }
            }
            if (estado.hayMas) item { TextButton(onClick = mas) { Text("Cargar más") } }
        }
    }
}
