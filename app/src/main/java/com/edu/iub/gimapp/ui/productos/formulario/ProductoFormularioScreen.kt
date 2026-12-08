package com.edu.iub.gimapp.ui.productos.formulario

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
import com.edu.iub.gimapp.domain.model.OpcionCatalogo
import com.edu.iub.gimapp.ui.components.ErrorCarga
import com.edu.iub.gimapp.ui.components.IndicadorCarga
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.SelectorGim
import com.edu.iub.gimapp.ui.components.TarjetaGim
import com.edu.iub.gimapp.ui.components.pesos

@Composable
fun ProductoFormularioScreen(
    estado: ProductoFormularioUiState,
    cambiar: (CamposProducto) -> Unit,
    guardar: () -> Unit,
    cancelar: () -> Unit,
    reintentar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val catalogos = estado.catalogos
        if (estado.cargando) {
            IndicadorCarga()
        } else if (catalogos == null) {
            ErrorCarga(estado.error ?: "No se pudieron cargar los catálogos.", reintentar)
        } else {
            val campos = estado.campos
            val editable = !estado.guardando && !estado.guardado
            OutlinedTextField(
                campos.sku, { cambiar(campos.copy(sku = it)) }, Modifier.fillMaxWidth(),
                label = { Text("SKU") }, singleLine = true, enabled = editable,
            )
            OutlinedTextField(
                campos.nombre, { cambiar(campos.copy(nombre = it)) }, Modifier.fillMaxWidth(),
                label = { Text("Nombre") }, singleLine = true, enabled = editable,
            )
            SelectorCatalogo("Categoría", campos.categoriaId, catalogos.categorias, editable) {
                cambiar(campos.copy(categoriaId = it))
            }
            SelectorCatalogo("Unidad", campos.unidadId, catalogos.unidades, editable) {
                cambiar(campos.copy(unidadId = it))
            }
            OutlinedTextField(
                campos.descripcion,
                { cambiar(campos.copy(descripcion = it)) },
                Modifier.fillMaxWidth(),
                label = { Text("Descripción (opcional)") },
                minLines = 2,
                maxLines = 4,
                enabled = editable,
            )
            OutlinedTextField(
                campos.precioVenta,
                { cambiar(campos.copy(precioVenta = it)) },
                Modifier.fillMaxWidth(),
                label = { Text("Precio de venta") },
                singleLine = true,
                enabled = editable,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                campos.stockMinimo,
                { cambiar(campos.copy(stockMinimo = it)) },
                Modifier.fillMaxWidth(),
                label = { Text("Stock mínimo") },
                singleLine = true,
                enabled = editable,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            estado.costoPromedio?.let {
                TarjetaGim(Modifier.fillMaxWidth()) {
                    Text("Costo promedio · ${it.pesos(4)}")
                    Text("Se calcula al confirmar entradas.", color = Pizarra)
                }
            }
            if (estado.editando) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (campos.activo) "Producto activo" else "Producto inactivo",
                        Modifier.weight(1f)
                    )
                    Switch(campos.activo, { cambiar(campos.copy(activo = it)) }, enabled = editable)
                }
            }
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = guardar, enabled = editable, modifier = Modifier.fillMaxWidth()) {
                Text(if (estado.guardando) "Guardando…" else "Guardar producto")
            }
        }
        OutlinedButton(
            onClick = cancelar,
            enabled = !estado.guardando && !estado.guardado,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Cancelar") }
    }
}

@Composable
private fun SelectorCatalogo(
    titulo: String,
    seleccionado: Int?,
    opciones: List<OpcionCatalogo>,
    editable: Boolean,
    elegir: (Int) -> Unit,
) {
    val disponibles = opciones.filter { it.activo || it.id == seleccionado }
    SelectorGim(
        titulo, seleccionado, disponibles.map { it.id to it.etiqueta() },
        alElegir = { id -> id?.let(elegir) }, habilitado = editable
    )
}

private fun OpcionCatalogo.etiqueta() = if (activo) nombre else "$nombre (inactivo)"

