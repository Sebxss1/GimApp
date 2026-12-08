package com.edu.iub.gimapp.ui.salidas.formulario

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.edu.iub.gimapp.ui.entradas.formulario.SelectorProductosEntrada

@Composable
fun SalidaFormularioRoute(
    guardada: (Int) -> Unit,
    cancelar: () -> Unit,
    viewModel: SalidaFormularioViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando || estado.salidaGuardada != null) {}
    LaunchedEffect(estado.salidaGuardada) { estado.salidaGuardada?.let(guardada) }
    SalidaFormularioScreen(
        estado,
        viewModel::bodega,
        viewModel::motivo,
        viewModel::documento,
        viewModel::abrirSelector,
        viewModel::editarLinea,
        viewModel::quitar,
        viewModel::confirmar,
        cancelar,
        viewModel::cargarBodegas,
        viewModel::cargarExistencias,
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
            existencias = estado.existencias,
        )
    }
}
