package com.edu.iub.gimapp.ui.movimientos.formulario

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.edu.iub.gimapp.ui.entradas.formulario.SelectorProductosEntrada

@Composable
fun MovimientoFormularioRoute(
    guardado: (Boolean, Int) -> Unit, cancelar: () -> Unit,
    viewModel: MovimientoFormularioViewModel = hiltViewModel(),
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando || estado.guardado != null) {}
    LaunchedEffect(estado.guardado) { estado.guardado?.let { guardado(estado.esConteo, it) } }
    MovimientoFormularioScreen(
        estado,
        viewModel::origen,
        viewModel::destino,
        viewModel::observacion,
        viewModel::abrirSelector,
        viewModel::editar,
        viewModel::quitar,
        viewModel::guardar,
        cancelar,
        viewModel::cargar,
        viewModel::cargarStock,
    )
    estado.selector?.let {
        SelectorProductosEntrada(
            it,
            estado.lineas.map { linea -> linea.producto.id }.toSet(),
            viewModel::buscar,
            viewModel::elegir,
            viewModel::mas,
            viewModel::reintentarProductos,
            viewModel::cerrarSelector,
            existencias = if (estado.esConteo) null else estado.existencias,
        )
    }
}
