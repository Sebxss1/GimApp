package com.edu.iub.gimapp.ui.entradas.formulario

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun EntradaFormularioRoute(
    guardada: (Int) -> Unit,
    cancelar: () -> Unit,
    viewModel: EntradaFormularioViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando || estado.entradaGuardada != null) {}
    LaunchedEffect(estado.entradaGuardada) { estado.entradaGuardada?.let(guardada) }
    EntradaFormularioScreen(
        estado,
        viewModel::proveedor,
        viewModel::bodega,
        viewModel::documento,
        viewModel::abrirSelector,
        viewModel::editarLinea,
        viewModel::quitar,
        viewModel::guardar,
        cancelar,
        viewModel::cargar,
    )
    estado.selector?.let {
        SelectorProductosEntrada(
            it,
            estado.lineas.map { linea -> linea.producto.id }.toSet(),
            viewModel::buscar,
            viewModel::agregar,
            viewModel::mas,
            viewModel::reintentarProductos,
            viewModel::cerrarSelector,
        )
    }
}
