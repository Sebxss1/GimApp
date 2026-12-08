package com.edu.iub.gimapp.ui.movimientos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import java.time.LocalDate

fun String.rotuloMovimiento(): String = replace('_', ' ').replaceFirstChar { it.uppercase() }
fun String.fechaMovimiento(): String = replace('T', ' ').take(16)

fun FiltrosMovimientos.validarFechas(): String? {
    val inicio = runCatching { LocalDate.parse(desde) }.getOrNull()
    val fin = runCatching { LocalDate.parse(hasta) }.getOrNull()
    return when {
        (desde.isNotBlank() && inicio == null) || (hasta.isNotBlank() && fin == null) ->
            "Usa fechas válidas con formato AAAA-MM-DD."

        inicio != null && fin != null && inicio.isAfter(fin) -> "La fecha inicial debe ser anterior o igual a la final."
        else -> null
    }
}

@Composable
fun FechasMovimiento(filtros: FiltrosMovimientos, cambiar: (FiltrosMovimientos) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            filtros.desde,
            { cambiar(filtros.copy(desde = it.trim())) },
            Modifier.fillMaxWidth(),
            label = { Text("Desde (AAAA-MM-DD)") },
            singleLine = true
        )
        OutlinedTextField(
            filtros.hasta,
            { cambiar(filtros.copy(hasta = it.trim())) },
            Modifier.fillMaxWidth(),
            label = { Text("Hasta (AAAA-MM-DD)") },
            singleLine = true
        )
    }
}
