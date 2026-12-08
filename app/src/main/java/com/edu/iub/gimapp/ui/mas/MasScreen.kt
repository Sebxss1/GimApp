package com.edu.iub.gimapp.ui.mas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.R
import com.edu.iub.gimapp.ui.components.Pizarra
import com.edu.iub.gimapp.ui.components.TarjetaGim

@Composable
fun MasScreen(
    catalogos: () -> Unit, proveedores: () -> Unit, movimientos: () -> Unit,
    usuarios: (() -> Unit)?, cambiarClave: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OpcionMas("Catálogos", "Categorías, unidades y bodegas", catalogos)
        OpcionMas(
            "Proveedores",
            "Contactos, productos asociados e historial de compras",
            proveedores
        )
        OpcionMas("Movimientos", "Historial, traslados y conteos físicos", movimientos)
        if (usuarios != null) OpcionMas("Usuarios", "Cuentas, roles y acceso", usuarios)
        OpcionMas("Cambiar contraseña", "Actualiza la contraseña de tu cuenta", cambiarClave)
    }
}

@Composable
private fun OpcionMas(titulo: String, detalle: String, abrir: () -> Unit) {
    TarjetaGim(Modifier
        .fillMaxWidth()
        .clickable(onClick = abrir)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(detalle, color = Pizarra)
            }
            Icon(painterResource(R.drawable.gim_siguiente), contentDescription = null)
        }
    }
}
