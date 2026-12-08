package com.edu.iub.gimapp.ui.reportes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ReportesRoute(
    abrirProducto: (Int) -> Unit,
    revision: Int,
    viewModel: ReportesViewModel = hiltViewModel()
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    ReportesScreen(
        viewModel.estado,
        abrirProducto,
        viewModel::seccion,
        viewModel::agrupar,
        viewModel::cambiarPeriodo,
        viewModel::aplicar,
        viewModel::limpiar,
        viewModel::masAlertas,
        viewModel::reintentar,
    )
}
