package com.edu.iub.gimapp.ui.entradas.detalle

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun EntradaDetalleRoute(
    puedeConfirmar: Boolean, puedeAnular: Boolean, abrirProducto: (Int) -> Unit,
    alCambiar: () -> Unit, viewModel: EntradaDetalleViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.operando) {}
    LaunchedEffect(estado.cambioPendiente) {
        if (estado.cambioPendiente) {
            viewModel.consumirCambio()
            alCambiar()
        }
    }
    EntradaDetalleScreen(
        estado, puedeConfirmar, puedeAnular, abrirProducto, viewModel::confirmar, viewModel::anular,
        viewModel::cargar,
    )
}
