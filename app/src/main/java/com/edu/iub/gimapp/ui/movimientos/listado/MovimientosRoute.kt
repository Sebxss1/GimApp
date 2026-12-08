package com.edu.iub.gimapp.ui.movimientos.listado

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun MovimientosRoute(
    administra: Boolean, puedeRegistrar: Boolean, revision: Int,
    abrirConteo: (Int) -> Unit, abrirKardex: (Int) -> Unit, nuevo: (Boolean) -> Unit,
    viewModel: MovimientosViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    MovimientosScreen(
        viewModel.estado,
        administra,
        puedeRegistrar,
        viewModel::seccion,
        abrirConteo,
        abrirKardex,
        nuevo,
        viewModel::cambiar,
        viewModel::aplicar,
        viewModel::limpiar,
        viewModel::mas,
        viewModel::reintentar,
        viewModel::cargarBodegas,
    )
}
