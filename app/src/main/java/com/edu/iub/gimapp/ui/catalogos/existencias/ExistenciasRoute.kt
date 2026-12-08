package com.edu.iub.gimapp.ui.catalogos.existencias

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ExistenciasRoute(
    nombre: String,
    abrirProducto: (Int) -> Unit,
    viewModel: ExistenciasViewModel = hiltViewModel(),
) {
    ExistenciasScreen(nombre, viewModel.estado, abrirProducto, viewModel::cargar)
}
