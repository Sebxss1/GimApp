package com.edu.iub.gimapp.ui.usuarios.listado

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.edu.iub.gimapp.domain.model.Usuario

@Composable
fun UsuariosRoute(
    actual: Usuario,
    abrirClave: (Int, String) -> Unit,
    viewModel: UsuariosViewModel = hiltViewModel()
) {
    UsuariosScreen(
        viewModel.estado, actual, abrirClave, viewModel::abrirEdicion, viewModel::cambiar,
        viewModel::cancelar, viewModel::guardar, viewModel::mas, viewModel::reintentar,
    )
}
