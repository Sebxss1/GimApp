package com.edu.iub.gimapp.ui.productos.formulario

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProductoFormularioRoute(
    alGuardar: () -> Unit,
    cancelar: () -> Unit,
    viewModel: ProductoFormularioViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando || estado.guardado) {}
    LaunchedEffect(estado.guardado) { if (estado.guardado) alGuardar() }
    ProductoFormularioScreen(
        estado,
        viewModel::cambiar,
        viewModel::guardar,
        cancelar,
        viewModel::cargar
    )
}
