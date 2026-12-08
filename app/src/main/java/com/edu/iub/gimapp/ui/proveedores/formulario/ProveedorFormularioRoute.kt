package com.edu.iub.gimapp.ui.proveedores.formulario

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProveedorFormularioRoute(
    alGuardar: () -> Unit,
    cancelar: () -> Unit,
    viewModel: ProveedorFormularioViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando || estado.guardado) {}
    LaunchedEffect(estado.guardado) { if (estado.guardado) alGuardar() }
    ProveedorFormularioScreen(
        estado,
        viewModel::cambiar,
        viewModel::guardar,
        cancelar,
        viewModel::cargar
    )
}
