package com.edu.iub.gimapp.ui.salidas.listado

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun SalidasRoute(
    abrir: (Int) -> Unit,
    crear: (() -> Unit)?,
    revision: Int,
    viewModel: SalidasViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    SalidasScreen(
        viewModel.estado, abrir, crear, viewModel::cambiar, viewModel::aplicar,
        viewModel::limpiar, viewModel::mas, viewModel::reintentar, viewModel::cargarBodegas,
    )
}
