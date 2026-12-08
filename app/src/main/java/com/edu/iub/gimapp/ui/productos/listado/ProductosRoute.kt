package com.edu.iub.gimapp.ui.productos.listado

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProductosRoute(
    abrirProducto: (Int) -> Unit,
    crearProducto: (() -> Unit)?,
    revision: Int,
    viewModel: ProductosViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    ProductosScreen(
        viewModel.estado, viewModel::buscar, viewModel::filtrar, abrirProducto,
        viewModel::mas, viewModel::reintentar, crearProducto,
    )
}
