package com.edu.iub.gimapp.ui.usuarios.clave

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun UsuarioClaveRoute(
    nombre: String,
    volver: () -> Unit,
    viewModel: UsuarioClaveViewModel = hiltViewModel()
) {
    val estado = viewModel.estado
    BackHandler(enabled = estado.guardando) {}
    UsuarioClaveScreen(
        estado, nombre, viewModel.esPropia, viewModel.permitido,
        viewModel::cambiar, viewModel::guardar, volver,
    )
}
