package com.edu.iub.gimapp.ui.entradas.listado

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun EntradasRoute(
    abrir: (Int) -> Unit,
    crear: (() -> Unit)?,
    revision: Int,
    viewModel: EntradasViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    EntradasScreen(
        viewModel.estado, abrir, crear, viewModel::cambiar, viewModel::aplicar,
        viewModel::limpiar, viewModel::mas, viewModel::reintentar, viewModel::cargarReferencias,
    )
}
