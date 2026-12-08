package com.edu.iub.gimapp.ui.movimientos.conteo

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ConteoRoute(
    administra: Boolean, kardex: (Int) -> Unit, cambio: () -> Unit,
    viewModel: ConteoViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.operando) {}
    LaunchedEffect(estado.cambio) {
        if (estado.cambio) {
            viewModel.consumirCambio()
            cambio()
        }
    }
    ConteoScreen(estado, administra, kardex, viewModel::operar, viewModel::cargar)
}
