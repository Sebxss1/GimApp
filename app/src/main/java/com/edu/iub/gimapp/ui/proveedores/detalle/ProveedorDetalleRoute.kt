package com.edu.iub.gimapp.ui.proveedores.detalle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ProveedorDetalleRoute(
    editar: (() -> Unit)?, abrirProducto: (Int) -> Unit, abrirEntrada: (Int) -> Unit,
    revision: Int, revisionCompras: Int,
    viewModel: ProveedorDetalleViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel, revision) { viewModel.cargarRevision(revision) }
    LaunchedEffect(viewModel, revisionCompras) { viewModel.cargarRevisionCompras(revisionCompras) }
    ProveedorDetalleScreen(
        estado = viewModel.estado, editar = editar, abrirProducto = abrirProducto,
        abrirEntrada = abrirEntrada,
        abrirAsociacion = if (editar == null) null else viewModel::abrirAsociacion,
        recargarDetalle = viewModel::recargarDetalle, cargarCompras = viewModel::cargarCompras,
    )
    viewModel.estado.asociacion?.let {
        AsociacionDialog(
            it,
            viewModel::buscarProducto,
            viewModel::masProductos,
            viewModel::reintentarProductos,
            viewModel::seleccionarProducto,
            viewModel::cambiarCosto,
            viewModel::cerrarAsociacion,
            viewModel::guardarAsociacion,
        )
    }
}
