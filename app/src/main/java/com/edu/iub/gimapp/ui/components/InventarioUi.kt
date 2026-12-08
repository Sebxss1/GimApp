package com.edu.iub.gimapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

val Tinta = Color(0xFF193658)
val Pizarra = Color(0xFF465D78)
val Contorno = Color(0xFFC2D2E5)
val Papel = Color(0xFFF4F7FC)
val Fondo = Color(0xFFE2EAF5)
val Ambar = Color(0xFF895200)

private val colombia = Locale.forLanguageTag("es-CO")

fun BigDecimal.cantidad(): String = NumberFormat.getNumberInstance(colombia).apply {
    maximumFractionDigits = 3
}.format(this)

fun BigDecimal.pesos(decimales: Int = 2): String =
    NumberFormat.getCurrencyInstance(colombia).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = decimales
    }.format(this)

@Composable
fun TarjetaGim(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Papel, contentColor = Tinta),
        border = BorderStroke(1.dp, Contorno),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun IndicadorCarga() {
    Row(Modifier
        .fillMaxWidth()
        .padding(24.dp), horizontalArrangement = Arrangement.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorCarga(mensaje: String, reintentar: () -> Unit) {
    TarjetaGim(Modifier.fillMaxWidth()) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = reintentar,
            modifier = Modifier.align(Alignment.End)
        ) { Text("Reintentar") }
    }
}
