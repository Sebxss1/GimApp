package com.edu.iub.gimapp.ui.panel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.edu.iub.gimapp.domain.model.Usuario

@Composable
fun PanelRoute(
    usuario: Usuario,
    abrirProducto: (Int) -> Unit,
    abrirReportes: () -> Unit,
    abrirAlertas: () -> Unit,
    viewModel: PanelViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel) { viewModel.cargar() }
    PanelScreen(
        usuario,
        viewModel.estado,
        abrirProducto,
        abrirReportes,
        abrirAlertas,
        viewModel::cargar
    )
}
