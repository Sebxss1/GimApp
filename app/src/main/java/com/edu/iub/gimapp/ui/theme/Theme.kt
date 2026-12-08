package com.edu.iub.gimapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.edu.iub.gimapp.ui.components.Contorno
import com.edu.iub.gimapp.ui.components.Fondo
import com.edu.iub.gimapp.ui.components.Papel
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.Tinta

private val EsquemaGim = lightColorScheme(
    primary = Tinta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCDDF2),
    onPrimaryContainer = Tinta,
    secondary = Color(0xFF39689D),
    secondaryContainer = Color(0xFFCFDFF1),
    onSecondaryContainer = Tinta,
    background = Fondo,
    onBackground = Tinta,
    surface = Papel,
    onSurface = Tinta,
    onSurfaceVariant = Pizarra,
    outline = Color(0xFF7187A3),
    outlineVariant = Contorno,
)

@Composable
fun GimAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaGim, typography = Typography, content = content)
}
