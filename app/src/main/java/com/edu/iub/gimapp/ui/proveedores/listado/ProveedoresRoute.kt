package com.edu.iub.gimapp.ui.proveedores.listado

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProveedoresRoute(
    abrir: (Int) -> Unit, crear: (() -> Unit)?, revision: Int,
    viewModel: ProveedoresViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    ProveedoresScreen(
        viewModel.estado,
        viewModel::buscar,
        abrir,
        crear,
        viewModel::mas,
        viewModel::reintentar
    )
}
