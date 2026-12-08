package com.edu.iub.gimapp.ui.catalogos

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun CatalogosRoute(
    puedeAdministrar: Boolean,
    abrirBodega: (Int, String) -> Unit,
    viewModel: CatalogosViewModel = hiltViewModel(),
) {
    CatalogosScreen(
        viewModel.estado,
        puedeAdministrar,
        viewModel::cargar,
        abrirBodega,
        viewModel::abrirEdicion,
        viewModel::cambiarEdicion,
        viewModel::cancelarEdicion,
        viewModel::guardar,
    )
}
