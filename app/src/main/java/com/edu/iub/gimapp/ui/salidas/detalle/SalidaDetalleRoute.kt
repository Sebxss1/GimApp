package com.edu.iub.gimapp.ui.salidas.detalle

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun SalidaDetalleRoute(
    puedeAnular: Boolean, abrirProducto: (Int) -> Unit, alCambiar: () -> Unit,
    viewModel: SalidaDetalleViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.anulando) {}
    LaunchedEffect(estado.cambioPendiente) {
        if (estado.cambioPendiente) {
            viewModel.consumirCambio()
            alCambiar()
        }
    }
    SalidaDetalleScreen(estado, puedeAnular, abrirProducto, viewModel::anular, viewModel::cargar)
}
