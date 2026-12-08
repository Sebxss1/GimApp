package com.edu.iub.gimapp.ui.movimientos.kardex

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun KardexRoute(viewModel: KardexViewModel = hiltViewModel()) {
    KardexScreen(
        viewModel.estado, viewModel::cambiar, viewModel::aplicar, viewModel::limpiar,
        viewModel::cargar, viewModel::cargarBodegas,
    )
}
