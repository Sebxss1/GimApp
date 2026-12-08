package com.edu.iub.gimapp.ui.productos.detalle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProductoDetalleRoute(
    editar: (() -> Unit)?,
    kardex: () -> Unit,
    revision: Int,
    viewModel: ProductoDetalleViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    ProductoDetalleScreen(viewModel.estado, viewModel::cargar, editar, kardex)
}
